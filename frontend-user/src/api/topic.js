import axios from '@/services/axios'

export const getHotTopics = (limit = 6) =>
  axios.get('/topics/hot', { params: { limit } })

export const getTopics = (params) =>
  axios.get('/topics', { params })

export const getTopicDetail = (topicId) =>
  axios.get(`/topics/${topicId}`)

export const getTopicPosts = (topicId, params) =>
  axios.get(`/topics/${topicId}/posts`, { params })

export const createTopic = (payload) =>
  axios.post('/topics', payload)

export const notifyTopicsChanged = () => {
  if (typeof window !== 'undefined') {
    window.dispatchEvent(new CustomEvent('zhiqu:topics-updated'))
  }
}
