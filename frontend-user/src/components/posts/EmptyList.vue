<template>
  <PostList :posts="posts" :is-guest="true" :loading="loading" empty-text="暂无热门动态" />
</template>

<script setup>
import PostList from './PostList.vue'

defineProps({
  posts: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})
</script>
