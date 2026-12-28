import axios from '@/services/axios'

export const login = (payload) => axios.post('/login', payload)
export const logout = () => axios.post('/logout')
export const register = (payload) => axios.post('/user/register', payload)
export const checkPhone = (phoneNumber) => axios.post('/user/check-phone', { phoneNumber })
export const checkEmail = (email) => axios.post('/user/check-email', { email })
export const verifyEmailChatNumber = (payload) => axios.post('/verify-email-chatNumber', payload)
export const sendCode = (payload) => axios.post('/send-code', payload)
export const verifyCode = (payload) => axios.post('/verify-code', payload)
export const resetPassword = (payload) => axios.post('/reset-password', payload)
export const changePassword = (payload) => axios.put('/user/change-password', payload)
export const updatePresence = (userId, online = true) =>
  axios.put(`/presence/${userId}`, null, { params: { online } })
