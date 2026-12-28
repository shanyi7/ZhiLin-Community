<template>
    <div class="relation-container">
        <!-- 搜索栏 -->
        <div class="search-bar">
            <el-input v-model="searchText" placeholder="搜索用户：请输入关键词" clearable :loading="searchLoading">
                <template #append>
                    <el-button :icon="Search" @click="handleSearch" />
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
            <el-empty v-if="followingList.length === 0" description="暂无关注用户">
                <el-button type="primary">去关注</el-button>
            </el-empty>

            <!-- 用户列表 -->
            <user-list v-else :list="filteredFollowing" type="following" @follow-action="handleFollowAction" />
        </template>
    </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import UserList from '@/components/users/UserList.vue'
import axios from '@/services/axios'
import { ElMessage } from 'element-plus'

const searchText = ref('')
const searchLoading = ref(false)
const loading = ref(true)
const followingList = reactive([])
const currentUserId = JSON.parse(localStorage.getItem('userInfo')).userId;
// 防抖计时器
let searchTimer = null

// 初始化加载数据
onMounted(async () => {
    try {
        const { data } = await axios.get(`/user/following`, {
            params: { userId: currentUserId }
        }
        )
        followingList.splice(0, followingList.length, ...data)
    } catch (error) {
        ElMessage.error('数据加载失败')
        console.error('加载关注列表失败:', error)
    } finally {
        loading.value = false
    }
})

// 搜索处理（带防抖）
const handleSearch = () => {
    clearTimeout(searchTimer)
    searchTimer.value = setTimeout(async () => {
        try {
            searchLoading.value = true
            const { data } = await axios.get('/api/user/search', {
                params: { keyword: searchText.value }
            })
            followingList.splice(0, followingList.length, ...data)
        } catch (error) {
            ElMessage.error('搜索失败')
            console.error('搜索失败:', error)
        } finally {
            searchLoading.value = false
        }
    }, 500)
}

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

// 过滤后的列表（本地过滤，如果搜索是服务端搜索可移除）
const filteredFollowing = computed(() => {
    if (!searchText.value) return followingList
    const lowerKeyword = searchText.value.toLowerCase()
    return followingList.filter(user =>
        user.nickname.toLowerCase().includes(lowerKeyword) ||
        user.bio?.toLowerCase().includes(lowerKeyword)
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