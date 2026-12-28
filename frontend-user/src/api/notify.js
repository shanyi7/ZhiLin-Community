import axios from '@/services/axios'

export const getUnreadCounts = () => axios.get('/notify/unread-counts')
export const markNotificationsAsRead = (notifyType) =>
  axios.put('/notify/mark-as-read', { notifyType })
export const getInteractionNotify = (params) => axios.get('/notify/interactions', { params })
export const getLikeNotify = (params) => axios.get('/notify/likes', { params })
export const getSystemNotify = () => axios.get('/notify/system')
export const getDeclarations = (params) => axios.get('/notify/declare', { params })
