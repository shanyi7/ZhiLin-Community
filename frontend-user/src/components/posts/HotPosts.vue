<template>
    <div class="hot-posts">
        <PostList :posts="posts" />
    </div>

</template>
<script setup>
import { ref, onMounted } from 'vue';
import PostList from '@/components/posts/PostList.vue';
import axios from '@/services/axios'

const posts = ref([]);

const userInfo = JSON.parse(localStorage.getItem('userInfo'));

onMounted(() => {
    loadPosts();
});

// 加载热门帖子数据
const loadPosts = async () => {
    try {
        const { data } = await axios.get('/posts/hot', {
            params: {
                userId: userInfo.userId,
                page: 1,
                pageSize: 10
            }
        });

        posts.value = data.list.map(formatPost);
    } catch (error) {
        console.error('加载热门帖子数据失败:', error);
    }
};

// 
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
<style scoped></style>