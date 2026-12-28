<template>
    <div class="community-dynamics">
        <div class="post-input">
            <PostInput @post-created="handleNewPost" />
        </div>
        <div class="post-list">
            <PostList :posts="posts" />
        </div>
    </div>
</template>
<script setup>
import { ref, onMounted } from 'vue';
import PostList from '@/components/posts/PostList.vue';
import PostInput from '@/components/posts/PostInput.vue';
import axios from '@/services/axios'

const posts = ref([]);
const userInfo = JSON.parse(localStorage.getItem('userInfo'));

onMounted(() => {
    loadPosts();
});


const loadPosts = async () => {
    try {
        const { data } = await axios.get('/posts/followed', {
            params: {
                userId: userInfo.userId,
                page: 1,
                pageSize: 10
            }
        });

        posts.value = data.list.map(formatPost);
    } catch (error) {
        console.error('加载失败:', error);
    }
};


const handleNewPost = (newPost) => {
    posts.value.unshift(formatPost(newPost));
};


const formatPost = (post) => ({
    ...post,
    id: post.postId,
    author: post.nickname,
    avatar: post.avatarUrl,
    followCount: post.following,
    fansCount: post.followers,
    followed: post.isFollowing,
    userId: post.userId,
    time: new Date(post.releaseDate).getTime(),
    images: post.images || [],
    commentsList: [],
    commentsLoaded: false,
    loadingComments: false,
    liked: post.liked || false
});


</script>
<style scoped>
.community-dynamics {
    display: flex;
    flex-direction: column;
    min-height: 100vh;
    /* align-items: center; */
}

.post-input {
    /* background-color: aqua;
  
    width: 100%;
    max-width: 850px; */

    margin: 0 auto;
    width: 100%;
    max-width: 800px;
    background: white;
    padding: 16px;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    margin-top: 20px;
    margin-bottom: 20px;
}

.post-list {
    /* background-color: aqua;
    width: 100%;
    max-width: 850px; */
    margin: 0 auto;
    width: 100%;
    max-width: 800px;
    padding: 16px;
    background: white;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
</style>