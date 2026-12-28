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
import axios from '@/services/axios'
import { ElMessage } from 'element-plus'

const loading = ref(true)
const followingList = reactive([])
const currentUserId = JSON.parse(localStorage.getItem('userInfo')).userId;

// 初始化加载数据
onMounted(async () => {
    try {
        const { data } = await axios.get('/user/followers', {
            params: { userId: currentUserId }
        })
        followingList.splice(0, followingList.length, ...data)
    } catch (error) {
        ElMessage.error('数据加载失败')
        console.error('加载粉丝列表失败:', error)
    } finally {
        loading.value = false
    }
})

// 处理关注操作
const handleFollowAction = async ({ userId, action }) => {
    const index = followingList.findIndex(u => u.userId === userId) // 确保字段正确
    if (index === -1) return

    const originalStatus = followingList[index].isFollowing

    // 立即响应式更新
    followingList[index] = {
        ...followingList[index],
        isMutual: action === 'follow',
        isFollowing: action === 'follow'
    }
    const followedId = userId
    try {
        // 发送API请求
        const method = action === 'follow' ? 'post' : 'delete'
        if (method === 'post') {
            await axios.post(`/user/follow/${followedId}`, {
                followerId: currentUserId
            })
        } else {
            await axios.delete(`/user/follow/${followedId}`, {
                params: { followerId: currentUserId }
            })
        }
        ElMessage.success(action === 'follow' ? '关注成功' : '已取消关注')
    } catch (error) {
        // 回滚状态
        followingList.forEach(u => {
            if (u.id === userId) {
                u.isFollowing = !originalStatus
            }
        })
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