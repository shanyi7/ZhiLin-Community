<template>
    <div class="user-grid">
        <el-card v-for="user in list" :key="user.userId" class="mini-card" shadow="hover">
            <div class="user-content">
                <router-link to="/profile" class="avatar-link">
                    <el-popover placement="top-start" content="用户信息" rigger="hover" :width="280"
                        popper-class="user-card-popover">
                        <template #reference>
                            <el-avatar :size="50" :src="user.avatarUrl" />
                        </template>
                        <div class="user-card">
                            <div class="card-header">
                                <img :src="user.avatarUrl" class="card-avatar" />
                                <div class="card-meta">
                                    <h4 class="username">{{ user.nickname }}</h4>
                                    <span class="follow-count">{{ user.following || 0 }} 关注</span>
                                    <span class="fans-count">{{ user.followers || 0 }}粉丝</span>
                                </div>
                            </div>

                            <div class="card-actions">
                                <el-button size="default" :type="user.isFollowing ? 'info' : 'primary'"
                                    @click="emitFollowAction(user)">
                                    <el-icon style="margin-right: 8px;">
                                        <Check v-if="user.isFollowing" />
                                        <Plus v-else />
                                    </el-icon>
                                    {{ user.isFollowing ? '已关注' : '关注' }}
                                </el-button>
                                <el-button size="default" :loading="user.chatLoading" @click="handleMessage(user)">
                                    <el-icon style="margin-right: 8px;">
                                        <Promotion />
                                    </el-icon>私信
                                </el-button>
                            </div>
                        </div>
                    </el-popover>
                </router-link>

                <div class="user-info">
                    <div class="nickname">{{ user.nickname }}</div>
                    <div class="bio">{{ user.briefing }}</div>
                </div>

                <div class="action-btn">
                    <el-button v-if="type === 'following'" :type="getFollowersBtnType(user)" :loading="user.loading"
                        @click="emitFollowAction(user)" round>
                        <el-icon style="margin-right: 8px;">
                            <Switch v-if="user.isMutual" />
                            <Check v-else-if="user.isFollowing" />
                            <Plus v-else />
                        </el-icon>
                        {{ getFollowersBtnText(user) }}
                    </el-button>

                    <!-- 粉丝列表三种状态 -->
                    <el-button v-if="type === 'followers'" :type="getFollowersBtnType(user)" :loading="user.loading"
                        @click="emitFollowAction(user)" round>
                        <el-icon style="margin-right: 8px;">
                            <Switch v-if="user.isMutual" />
                            <Check v-else-if="user.isFollowing" />
                            <Plus v-else />
                        </el-icon>
                        {{ getFollowersBtnText(user) }}
                    </el-button>
                </div>
            </div>
        </el-card>
    </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import axios from '@/services/axios'
import { ElMessage } from 'element-plus';
defineProps({
    list: Array,
    type: {
        type: String,
        validator: value => ['following', 'followers'].includes(value)
    }
})

const router = useRouter();
const userInfo = JSON.parse(localStorage.getItem('userInfo'))
const currentUserId = userInfo.userId;
// const chatNumber = userInfo.chatNumber;
// 粉丝列表按钮类型
const getFollowersBtnType = (user) => {
    if (user.isMutual) return 'info'
    return user.isFollowing ? 'default' : 'primary'
}

// 粉丝列表按钮文字
const getFollowersBtnText = (user) => {
    if (user.isMutual) return '互相关注'
    return user.isFollowing ? '已关注' : '关注'
}

const emit = defineEmits(['follow-action'])

const emitFollowAction = (user) => {
    if (user.loading) return

    let action = 'follow'
    action = user.isFollowing ? 'unfollow' : 'follow'
    emit('follow-action', {
        userId: user.userId,
        action: action
    })
}
const handleMessage = async (user) => {
    try {
        user.chatLoading = true
        const existingSession = await checkExistingSession(user.userId)
        if (existingSession) {
            return router.push({
                name: 'Whisper',
                query: { sessionId: existingSession.id }
            })
        }

        const newSession = await createNewChatSession(user)
        router.push({
            name: 'Whisper',
            params: { chatNumber: JSON.parse(localStorage.getItem('userInfo') || '{}').chatNumber },
            query: { sessionId: newSession.id }
        });
    } catch (error) {
        console.error('私信操作失败:', error)
        ElMessage.error(error.message || '私信功能暂时不可用')
    } finally {
        user.chatLoading = false
    }
}
// 检查是否存在已有会话
const checkExistingSession = async (userId) => {
    try {
        const { data: sessionRes } = await axios.get('/chat/sessions/check', {
            params: { userId: currentUserId, contactId: userId }
        })
        return sessionRes || null
    } catch (error) {
        console.error('检查会话失败:', error)
        return null
    }
}
// 通用会话创建方法
const createNewChatSession = async (user) => {
    try {
        const targetUserId = typeof user === 'object' ? user.userId : user
        // 获取用户详细信息
        const { data: userData } = await axios.get('/user/session', {
            params: { targetUserId }
        })
        // 创建新会话
        const { data: sessionData } = await axios.post('/chat/sessions/create', {
            userId: currentUserId,
            contactId: targetUserId
        })
        // 构建会话对象
        const newSession = {
            id: sessionData,
            contactId: targetUserId,
            contactNickname: userData.nickname,
            contactAvatarUrl: userData.avatarUrl,
            contactAccount: userData.chatNumber,
            lastMessage: '',
            lastActiveTime: new Date().toISOString(),
            unreadCount: 0,
            messages: []
        }
        return newSession
    } catch (error) {
        console.error('会话创建失败:', error)
        throw error
    }
}
</script>


<style scoped>
.user-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 20px;
}

.mini-card {
    transition: transform 0.2s;
}

/* .mini-card:hover {
    transform: translateY(-3px);
} */

.el-card {
    height: 100%;
    border-radius: 12px;
}

.user-content {
    padding: 20px;
    text-align: center;
}

.avatar-link {
    display: block;
    margin: 0 auto 15px;
}

.user-avatar {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    margin-right: 12px;
}

.user-card-popover {
    padding: 16px !important;
    border-radius: 8px !important;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15) !important;
}

.user-card {
    .card-header {
        display: flex;
        align-items: center;
        margin-bottom: 16px;

        .card-avatar {
            width: 56px;
            height: 56px;
            border-radius: 50%;
            margin-right: 12px;
            border: 2px solid #f0f0f0;
        }

        .username {
            margin: 0 0 4px;
            font-size: 16px;
            color: #1a1a1a;
        }

        .follow-count {
            font-size: 12px;
            color: #8590a6;
            margin-right: 16px;
        }

        .fans-count {
            font-size: 12px;
            color: #8590a6;
        }

    }

    .card-actions {
        display: flex;
        gap: 8px;

        .el-button {
            flex: 1;
            border-radius: 6px;
            padding: 8px 12px;
        }
    }
}


.user-info {
    margin-bottom: 15px;
}

.nickname {
    font-weight: 600;
    font-size: 16px;
    margin-bottom: 8px;
    color: #333;
}

.bio {
    font-size: 12px;
    color: #666;
    line-height: 1.4;
    height: 34px;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -line-clamp: 2;
    -webkit-box-orient: vertical;
}

.action-btn {
    margin-top: 10px;
}

/* .el-button--default {
    background-color: #f5f5f5;
    border-color: #e0e0e0;
    color: #666;
}

.el-button--default:hover {
    background-color: #eee;
} */

.el-button {
    width: 100px;
}
</style>