import axios from '@/services/axios'

export const getUserProfile = (chatNumber) => axios.get(`/user/profile/${chatNumber}`)
export const getUserPresets = () => axios.get('/user/presets')
export const getUserStats = (chatNumber) => axios.get(`/user/stats/${chatNumber}`)
export const getUserInfo = (chatNumber) => axios.get(`/user/info/${chatNumber}`)
export const updateUserInfo = (payload) => axios.put('/user/update', payload)
export const updateAvatar = (chatNumber, avatarUrl) =>
  axios.put(`/user/update-avatar/${chatNumber}`, { avatarUrl })
export const updateCover = (chatNumber, coverUrl) =>
  axios.put(`/user/update-cover/${chatNumber}`, { coverUrl })

export const uploadImage = (formData) =>
  axios.post('/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 60000
  })

export const checkUserAccount = (account) => axios.get('/user/check', { params: { account } })
export const getSessionUser = (targetUserId) =>
  axios.get('/user/session', { params: { targetUserId } })

export const bindEmail = (payload) => axios.post('/user/bind', payload)
export const searchUsers = (keyword, limit = 12) =>
  axios.get('/user/search', { params: { keyword, limit } })
export const getPrivacySettings = () => axios.get('/user/privacy')
export const updatePrivacySettings = (dmPolicy) =>
  axios.put('/user/privacy', { dmPolicy })
export const getFollowing = (userId) => axios.get('/user/following', { params: { userId } })
export const getFollowers = (userId) => axios.get('/user/followers', { params: { userId } })
export const followUser = (followedId) => axios.post(`/user/follow/${followedId}`)
export const unfollowUser = (followedId) => axios.delete(`/user/follow/${followedId}`)
