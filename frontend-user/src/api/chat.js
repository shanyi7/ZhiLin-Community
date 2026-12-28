import axios from '@/services/axios'
import qs from 'qs'

export const getSessions = () => axios.get('/chat/sessions')
export const checkSession = (contactId) =>
  axios.get('/chat/sessions/check', { params: { contactId } })
export const createSession = (contactId) =>
  axios.post('/chat/sessions/create', { contactId })
export const getMessageHistory = (params) =>
  axios.get('/chat/messages/history', { params })
export const markMessagesRead = (contactId) =>
  axios.post('/chat/messages/markRead', { contactId })
export const getBulkPresence = (userIds) =>
  axios.get('/presence/bulk', {
    params: { userIds },
    paramsSerializer: (params) => qs.stringify(params, { arrayFormat: 'repeat' })
  })
