import { ref, onUnmounted } from 'vue'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'

export function useChatSocket({ onAck, onMessage, onPresence }) {
  const client = ref(null)
  const connected = ref(false)
  let heartbeatTimer = null

  const sendHeartbeat = () => {
    if (!client.value?.connected) return
    client.value.publish({
      destination: '/app/heartbeat',
      body: JSON.stringify({
        deviceName: 'web-client',
        agentVersion: '1.2.2',
        timestamp: Date.now()
      })
    })
  }

  const connect = () => {
    if (client.value) return
    const token = localStorage.getItem('token')
    const headers = token ? { Authorization: `Bearer ${token}`, token } : {}

    const stomp = new Client({
      webSocketFactory: () => new SockJS('/ws-chat'),
      connectHeaders: headers,
      reconnectDelay: 5000,
      heartbeatIncoming: 30000,
      heartbeatOutgoing: 30000,
      onConnect: () => {
        connected.value = true
        stomp.subscribe('/user/queue/ack', (frame) => {
          try {
            const parsed = JSON.parse(frame.body)
            onAck?.(typeof parsed === 'string' ? JSON.parse(parsed) : parsed)
          } catch {
            // ignore malformed frame
          }
        })
        stomp.subscribe('/user/queue/messages', (frame) => {
          try {
            onMessage?.(JSON.parse(frame.body))
          } catch {
            // ignore malformed frame
          }
        })
        stomp.subscribe('/user/queue/presence', (frame) => {
          try {
            onPresence?.(JSON.parse(frame.body))
          } catch {
            // ignore malformed frame
          }
        })
        if (heartbeatTimer) clearInterval(heartbeatTimer)
        heartbeatTimer = setInterval(sendHeartbeat, 30000)
        sendHeartbeat()
      },
      onDisconnect: () => {
        connected.value = false
      },
      onWebSocketClose: () => {
        connected.value = false
      }
    })

    stomp.activate()
    client.value = stomp
  }

  const publishMessage = (payload) => {
    if (!client.value?.connected) {
      throw new Error('聊天连接尚未就绪，请稍后重试')
    }
    client.value.publish({
      destination: '/app/sendMessage',
      body: JSON.stringify(payload)
    })
  }

  const disconnect = () => {
    if (heartbeatTimer) {
      clearInterval(heartbeatTimer)
      heartbeatTimer = null
    }
    if (client.value) {
      client.value.deactivate()
      client.value = null
    }
    connected.value = false
  }

  onUnmounted(disconnect)

  return {
    connected,
    connect,
    disconnect,
    publishMessage
  }
}
