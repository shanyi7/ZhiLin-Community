import axios from '@/http/axios'

export const adminLogin = (payload) => axios.post('/admin', payload)
export const adminLogout = () => axios.post('/logout')

export const getDashboardStats = () => axios.get('/admin/dashboard/stats')

export const getAccounts = (params) => axios.get('/admin/accounts', { params })
export const updateAccountStatus = (userId, status) =>
  axios.patch(`/admin/accounts/${userId}/status`, { status })
export const deleteAccount = (userId) => axios.delete(`/admin/accounts/${userId}`)

export const getUserInfos = (params) => axios.get('/admin/users/info', { params })
export const updateUserInfo = (userId, payload) =>
  axios.put(`/admin/users/${userId}/info`, payload)

export const getDeclarations = (params) => axios.get('/admin/declarations', { params })
export const createDeclaration = (payload) => axios.post('/admin/declarations', payload)
export const updateDeclaration = (declareId, payload) =>
  axios.put(`/admin/declarations/${declareId}`, payload)
export const deleteDeclaration = (declareId) =>
  axios.delete(`/admin/declarations/${declareId}`)

export const getPosts = (params) => axios.get('/posts/all', { params })
export const deletePost = (postId) => axios.delete(`/admin/posts/${postId}`)
export const batchDeletePosts = (ids) => axios.post('/admin/posts/batch-delete', { ids })

export const getRemarks = (params) => axios.get('/comments/all', { params })
export const deleteRemark = (kind, originId) =>
  axios.delete(`/admin/remarks/${kind}/${originId}`)
export const batchDeleteRemarks = (items) =>
  axios.post('/admin/remarks/batch-delete', { items })

export const getMessages = (params) => axios.get('/admin/messages', { params })
