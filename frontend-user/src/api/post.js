import axios from '@/services/axios'

export const formatPost = (post) => ({
  ...post,
  id: post.postId,
  author: post.nickname || '匿名用户',
  avatar: post.avatarUrl || '',
  followCount: post.following || 0,
  fansCount: post.followers || 0,
  followed: !!post.isFollowing,
  userId: post.userId,
  time: post.releaseDate ? new Date(post.releaseDate).getTime() : Date.now(),
  images: Array.isArray(post.images) ? post.images : [],
  likes: post.likes || 0,
  comments: post.comments || 0,
  stars: post.stars || 0,
  commentsList: [],
  commentsLoaded: false,
  loadingComments: false,
  liked: !!post.liked,
  stared: !!post.stared,
  topic: post.topic || null,
  friendLikers: Array.isArray(post.friendLikers) ? post.friendLikers : [],
  friendLikeCount: post.friendLikeCount || 0
})

export const getFollowedPosts = (params) => axios.get('/posts/followed', { params })
export const getHotPosts = (params) => axios.get('/posts/hot', { params })
export const getAllPosts = (params) => axios.get('/posts/all', { params })
export const getSelfPosts = (params) => axios.get('/posts/self', { params })
export const getCollectionsPosts = (params) => axios.get('/posts/collections', { params })
export const getPostDetail = (postId) => axios.get(`/posts/${postId}`)

export const createPost = (formData) =>
  axios.post('/posts/create', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })

export const deletePost = (postId) => axios.delete(`/posts/${postId}`)

export const getComments = (params) => axios.get('/posts/comments', { params })
export const addComment = (payload) => axios.post('/posts/send-comments', payload)
export const getReplies = (params) => axios.get('/comments/replies', { params })
export const addReply = (payload) => axios.post('/comments/send-replies', payload)

export const toggleLike = (payload) => axios.post('/like/toggle', payload)
export const toggleStar = (payload) => axios.post('/star/toggle', payload)
