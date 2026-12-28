<template>
    <div class="relation-container">


        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
            <el-skeleton :rows="6" animated />
        </div>

        <!-- 用户列表 -->
        <template v-else>
            <!-- 空状态 -->
            <el-empty v-if="followingList.length === 0" description="暂无粉丝数据">
            </el-empty>

            <!-- 用户列表 -->
            <user-list v-else :list="followingList" type="followers" @follow-action="handleFollowAction" />
        </template>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import UserList from '@/components/users/UserList.vue'
import { getFollowers, followUser, unfollowUser } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const loading = ref(true)
const followingList = reactive([])

// 初始化加载数据
onMounted(async () => {
    try {
        const { data } = await getFollowers(userStore.userInfo.userId)
        followingList.splice(0, followingList.length, ...(Array.isArray(data) ? data : []))
    } catch (error) {
        ElMessage.error('数据加载失败')
        console.error('加载粉丝列表失败:', error)
    } finally {
        loading.value = false
    }
})

// 处理关注操作
const handleFollowAction = async ({ userId, action }) => {
    const index = followingList.findIndex(u => u.userId === userId)
    if (index === -1) return

    const originalStatus = followingList[index].isFollowing

    followingList[index] = {
        ...followingList[index],
        isMutual: action === 'follow',
        isFollowing: action === 'follow'
    }
    try {
        if (action === 'follow') {
            await followUser(userId)
        } else {
            await unfollowUser(userId)
        }
        ElMessage.success(action === 'follow' ? '关注成功' : '已取消关注')
    } catch (error) {
        followingList[index].isFollowing = originalStatus
        ElMessage.error('操作失败，请重试')
        console.error('关注操作失败:', error)
    }
}

</script>

<style scoped>
.relation-container {
    max-width: 1200px;
    margin: 20px auto;
    padding: 0 15px;
}

.loading-container {
    padding: 20px;
    background: #fff;
    border-radius: 8px;
}
</style>