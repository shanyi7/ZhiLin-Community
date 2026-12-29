<template>
    <div class="user-grid">
        <el-card v-for="user in list" :key="user.userId" class="mini-card" shadow="hover">
            <div class="user-content">
                <router-link :to="profileLink(user)" class="avatar-link">
                    <el-popover placement="top-start" trigger="hover" :width="280"
                        popper-class="user-card-popover">
                        <template #reference>
                            <el-avatar :size="50" :src="user.avatarUrl || defaultAvatar" @error="() => false">
                                <img :src="defaultAvatar" alt="头像" />
                            </el-avatar>
                        </template>
                        <div class="user-card">
                            <div class="card-header">
                                <img :src="user.avatarUrl || defaultAvatar" class="card-avatar" alt="头像"
                                    @error="(e) => (e.target.src = defaultAvatar)" />
                                <div class="card-meta">
                                    <h4 class="username">{{ user.nickname }}</h4>
                                    <span class="follow-count">{{ user.following || 0 }} 关注</span>
                                    <span class="fans-count">{{ user.followers || 0 }} 粉丝</span>
                                </div>
                            </div>

                            <div class="card-actions">
                                <el-button size="default" :type="user.isFollowing ? 'info' : 'primary'"
                                    :disabled="user.userId === currentUserId"
                                    @click="emitFollowAction(user)">
                                    <el-icon style="margin-right: 8px;">
                                        <Check v-if="user.isFollowing" />
                                        <Plus v-else />
                                    </el-icon>
                                    {{ user.userId === currentUserId ? '我自己' : (user.isFollowing ? '已关注' : '关注') }}
                                </el-button>
                                <el-button size="default" :disabled="user.userId === currentUserId"
                                    :loading="user.chatLoading" @click="handleMessage(user)">
                                    <el-icon style="margin-right: 8px;">
                                        <Promotion />
                                    </el-icon>私信
                                </el-button>
                            </div>
                        </div>
                    </el-popover>
                </router-link>

                <div class="user-info">
                    <router-link :to="profileLink(user)" class="nickname-link">
                        <div class="nickname">{{ user.nickname }}</div>
                    </router-link>
                    <div class="bio">{{ user.briefing }}</div>
                </div>

                <div class="action-btn">
                    <el-button v-if="user.userId !== currentUserId" :type="getFollowersBtnType(user)"
                        :loading="user.loading" @click="emitFollowAction(user)" round>
                        <el-icon style="margin-right: 8px;">
                            <Switch v-if="user.isMutual" />
                            <Check v-else-if="user.isFollowing" />
                            <Plus v-else />
                        </el-icon>
                        {{ getFollowersBtnText(user) }}
                    </el-button>
                    <el-tag v-else type="info" effect="plain" round>我自己</el-tag>
                </div>
            </div>
        </el-card>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Check, Plus, Promotion, Switch } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getSessionUser } from '@/api/user'
import { checkSession, createSession } from '@/api/chat'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

defineProps({
    list: Array,
    type: {
        type: String,
        validator: (value) => ['following', 'followers'].includes(value)
    }
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const currentUserId = computed(() => userStore.userInfo.userId)
const currentChatNumber = computed(() => userStore.userInfo.chatNumber)

const profileLink = (user) =>
    user?.chatNumber ? `/hub/profile/${user.chatNumber}` : route.fullPath

const getFollowersBtnType = (user) => {
    if (user.isMutual) return 'info'
    return user.isFollowing ? 'default' : 'primary'
}

const getFollowersBtnText = (user) => {
    if (user.isMutual) return '互相关注'
    return user.isFollowing ? '已关注' : '关注'
}

const emit = defineEmits(['follow-action'])

const emitFollowAction = (user) => {
    if (user.loading || user.userId === currentUserId.value) return
    const action = user.isFollowing ? 'unfollow' : 'follow'
    emit('follow-action', {
        userId: user.userId,
        action
    })
}

const handleMessage = async (user) => {
    if (user.userId === currentUserId.value) {
        return ElMessage.info('不能给自己发私信')
    }
    try {
        user.chatLoading = true
        const checkRes = await checkSession(user.userId)
        if (checkRes?.data?.id) {
            return router.push({
                name: 'Whisper',
                params: { chatNumber: currentChatNumber.value },
                query: { sessionId: checkRes.data.id }
            })
        }

        await getSessionUser(user.userId)
        const createRes = await createSession(user.userId)
        router.push({
            name: 'Whisper',
            params: { chatNumber: currentChatNumber.value },
            query: { sessionId: createRes.data }
        })
    } catch (error) {
        console.error('私信操作失败:', error)
        if (!error?.isAxiosError && error?.message !== 'NOT_LOGIN') {
            ElMessage.error(error?.message || '私信功能暂时不可用')
        }
    } finally {
        user.chatLoading = false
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
    text-decoration: none;
}

.nickname-link {
    text-decoration: none;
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
            object-fit: cover;
            margin-right: 12px;
            border: 2px solid #f0f0f0;
            flex-shrink: 0;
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

.nickname-link:hover .nickname {
    color: var(--zl-blue);
}

.bio {
    font-size: 12px;
    color: #666;
    line-height: 1.4;
    height: 34px;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    line-clamp: 2;
    -webkit-box-orient: vertical;
}

.action-btn {
    margin-top: 10px;
}

.el-button {
    width: 100px;
}
</style>