<template>
    <div class="relation-container">
        <!-- 搜索栏（实时筛选当前关注列表） -->
        <div class="search-bar">
            <el-input v-model="searchText" placeholder="按昵称或简介筛选已关注的人" clearable>
                <template #prefix>
                    <el-icon><Search /></el-icon>
                </template>
            </el-input>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
            <el-skeleton :rows="6" animated />
        </div>

        <!-- 用户列表 -->
        <template v-else>
            <!-- 空状态 -->
            <el-empty v-if="followingList.length === 0" description="还没有关注任何人">
                <el-button type="primary" @click="router.push('/hub/initial/hot')">去广场逛逛</el-button>
            </el-empty>
            <el-empty v-else-if="filteredFollowing.length === 0" description="未找到匹配的关注用户" />

            <!-- 用户列表 -->
            <user-list v-else :list="filteredFollowing" type="following" @follow-action="handleFollowAction" />
        </template>
    </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import UserList from '@/components/users/UserList.vue'
import { getFollowing, followUser, unfollowUser } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const searchText = ref('')
const loading = ref(true)
const followingList = reactive([])

// 初始化加载数据
onMounted(async () => {
    try {
        const { data } = await getFollowing(userStore.userInfo.userId)
        followingList.splice(0, followingList.length, ...(Array.isArray(data) ? data : []))
    } catch (error) {
        ElMessage.error('数据加载失败')
        console.error('加载关注列表失败:', error)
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

const filteredFollowing = computed(() => {
    const lowerKeyword = searchText.value.trim().toLowerCase()
    if (!lowerKeyword) return followingList
    return followingList.filter(user =>
        (user.nickname || '').toLowerCase().includes(lowerKeyword) ||
        (user.bio || user.briefing || '').toLowerCase().includes(lowerKeyword)
    )
})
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

.search-bar {
    margin-bottom: 24px;
    max-width: 500px;
}
</style>