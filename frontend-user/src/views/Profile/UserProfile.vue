<template>
  <div class="profile-page">
    <div v-loading="state.loading" class="profile-sheet">
      <!-- 全幅个性化主页封面（本人悬停可切换精选封面或上传自定义图） -->
      <div class="cover-banner" :class="{ editable: isOwnProfile }">
        <img
          :src="state.userInfo.coverUrl || profileCoverImg"
          alt="主页封面"
          class="cover-img"
          @error="(e) => (e.target.src = profileCoverImg)"
        />
        <button
          v-if="isOwnProfile"
          type="button"
          class="cover-edit-btn"
          @click="showCoverPicker = true"
        >
          <ImagePlus :size="14" :stroke-width="2.1" />
          <span>更换封面</span>
        </button>
      </div>

      <div class="profile-head">
        <div
          class="avatar-wrap"
          :class="{ editable: isOwnProfile }"
          @click="isOwnProfile && (showAvatarPicker = true)"
        >
          <img
            :src="state.userInfo.avatarUrl || defaultAvatar"
            alt="头像"
            class="hero-avatar"
            @error="(e) => (e.target.src = defaultAvatar)"
          />
          <div v-if="isOwnProfile" class="avatar-mask">
            <el-icon :size="18"><Camera /></el-icon>
          </div>
        </div>
        <CoverPickerDialog
          v-if="isOwnProfile"
          v-model="showCoverPicker"
          :chat-number="String(chatNumber)"
          :current-cover-url="state.userInfo.coverUrl"
          :avatar-url="state.userInfo.avatarUrl"
          @updated="handleCoverUpdated"
        />
        <AvatarPickerDialog
          v-if="isOwnProfile"
          v-model="showAvatarPicker"
          :chat-number="String(chatNumber)"
          :current-avatar-url="state.userInfo.avatarUrl"
          @updated="handleAvatarPresetUpdated"
          @upload-file="handleLocalAvatarFile"
        />
        <AvatarCropper
          v-if="isOwnProfile"
          v-model:dialogVisibleCropper="showCropper"
          :initialImage="selectedImage"
          @confirm="handleCropComplete"
        />

        <div class="head-actions">
          <template v-if="isOwnProfile">
            <el-button @click="router.push('/hub/profile/edit')">编辑资料</el-button>
          </template>
          <template v-else>
            <el-button
              :type="state.relation.isFollowing ? 'default' : 'primary'"
              :loading="state.followLoading"
              :disabled="!profileUserId"
              @click="handleToggleFollow"
            >
              <ArrowLeftRight v-if="state.relation.isMutual" :size="14" class="btn-ic" />
              <Check v-else-if="state.relation.isFollowing" :size="14" class="btn-ic" />
              <UserPlus v-else :size="14" class="btn-ic" />
              <span>{{ followButtonLabel }}</span>
            </el-button>
            <el-button
              :loading="state.chatLoading"
              :disabled="!profileUserId"
              @click="handleStartMessage"
            >
              <MessageCircle :size="14" class="btn-ic" />
              <span>发私信</span>
            </el-button>
          </template>
          <el-button @click="copyLinkToClipboard">分享</el-button>
        </div>
      </div>

      <div class="identity-block">
        <div class="name-line">
          <h1 class="nickname">{{ state.userInfo.nickname }}</h1>
          <span v-if="state.userInfo.gender === 'female'" class="gender-tag female">女</span>
          <span v-else-if="state.userInfo.gender === 'male'" class="gender-tag male">男</span>
          <span v-if="!isOwnProfile && state.relation.isMutual" class="relation-pill mutual">互相关注</span>
          <span v-else-if="!isOwnProfile && state.relation.isFollowedBy" class="relation-pill">关注了你</span>
          <button type="button" class="id-btn" title="点击复制账号" @click="copyCommunityId">
            @{{ chatNumber }}
          </button>
        </div>

        <p v-if="state.userInfo.briefing" class="bio-text">{{ state.userInfo.briefing }}</p>

        <div class="stats-row">
          <button type="button" class="stat-link" @click="handleStatClick('following')">
            <strong>{{ state.stats.following }}</strong> 关注
          </button>
          <button type="button" class="stat-link" @click="handleStatClick('followers')">
            <strong>{{ state.stats.followers }}</strong> 粉丝
          </button>
          <span class="stat-plain"><strong>{{ state.stats.likes }}</strong> 获赞</span>
          <span class="stat-plain"><strong>{{ state.stats.points }}</strong> 积分</span>
          <span class="stat-plain"><strong>{{ state.stats.views }}</strong> 浏览</span>
        </div>
      </div>

      <div class="tabs-wrap">
        <el-tabs :model-value="activeTab" @tab-click="handleTabClick">
          <el-tab-pane label="资料" name="profile" lazy>
            <UserProfileDetails />
          </el-tab-pane>
          <el-tab-pane label="动态" name="posts" lazy>
            <UserPosts />
          </el-tab-pane>
          <el-tab-pane label="收藏" name="collections" lazy>
            <UserCollections />
          </el-tab-pane>
          <el-tab-pane label="关注" name="following" lazy>
            <UserFollowing />
          </el-tab-pane>
          <el-tab-pane label="粉丝" name="followers" lazy>
            <UserFollowers />
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch, provide } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import { ImagePlus, UserPlus, Check, ArrowLeftRight, MessageCircle } from 'lucide-vue-next'
import { useUserStore } from '@/stores/user'
import { getUserProfile, getUserStats, uploadImage, updateAvatar, followUser, unfollowUser } from '@/api/user'
import { checkSession, createSession } from '@/api/chat'
import UserProfileDetails from './UserProfileDetails.vue'
import UserPosts from './UserPosts.vue'
import UserFollowing from './UserFollowing.vue'
import UserFollowers from './UserFollowers.vue'
import UserCollections from './UserCollections.vue'
import CoverPickerDialog from '@/components/profile/CoverPickerDialog.vue'
import AvatarPickerDialog from '@/components/profile/AvatarPickerDialog.vue'
import AvatarCropper from '@/components/cropper/AvatarCropper.vue'
import defaultAvatar from '@/assets/images/avatar/default.jpg'
import profileCoverImg from '@/assets/images/editorial/profile-cover.jpg'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const chatNumber = computed(() => route.params.chatNumber || userStore.userInfo.chatNumber)
const isOwnProfile = computed(
  () => String(chatNumber.value || '') === String(userStore.userInfo.chatNumber || '')
)

const showCoverPicker = ref(false)
const showAvatarPicker = ref(false)
const showCropper = ref(false)
const selectedImage = ref(null)

const state = reactive({
  profileUserId: null,
  userInfo: {
    nickname: '',
    briefing: '',
    gender: 'unknown',
    avatarUrl: defaultAvatar,
    coverUrl: ''
  },
  stats: { following: 0, followers: 0, points: 0, likes: 0, views: 0 },
  relation: { isFollowing: false, isFollowedBy: false, isMutual: false },
  followLoading: false,
  chatLoading: false,
  loading: false
})

const followButtonLabel = computed(() => {
  if (state.relation.isMutual) return '互相关注'
  if (state.relation.isFollowing) return '已关注'
  if (state.relation.isFollowedBy) return '回关'
  return '关注'
})

const profileUserId = computed(() =>
  state.profileUserId || (isOwnProfile.value ? userStore.userInfo.userId : null)
)

provide('profileContext', {
  userId: profileUserId,
  chatNumber,
  isOwnProfile
})

const activeTab = computed(() => {
  const matched = route.matched.find((r) => r.meta?.tab)
  return matched ? matched.meta.tab : 'profile'
})

const loadUserProfile = async () => {
  try {
    state.loading = true
    state.profileUserId = isOwnProfile.value ? userStore.userInfo.userId : null
    const { data } = await getUserProfile(chatNumber.value)
    if (data) {
      state.profileUserId = data.userId || (isOwnProfile.value ? userStore.userInfo.userId : null)
      state.userInfo = {
        nickname: data.nickname || chatNumber.value,
        briefing: data.briefing || '',
        gender: data.gender || 'unknown',
        avatarUrl: data.avatarUrl || defaultAvatar,
        coverUrl: data.coverUrl || ''
      }
      state.relation = {
        isFollowing: Boolean(data.isFollowing),
        isFollowedBy: Boolean(data.isFollowedBy),
        isMutual: Boolean(data.isMutual)
      }
      if (isOwnProfile.value) {
        userStore.updateProfile({
          nickname: state.userInfo.nickname,
          avatarUrl: state.userInfo.avatarUrl,
          coverUrl: state.userInfo.coverUrl
        })
      }
    }
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('加载用户资料失败')
    }
  } finally {
    state.loading = false
  }
}

const loadUserStats = async () => {
  try {
    const { data } = await getUserStats(chatNumber.value)
    if (data) {
      state.stats = {
        following: data.following || 0,
        followers: data.followers || 0,
        points: data.points || 0,
        likes: data.likes || 0,
        views: data.views || 0
      }
    }
  } catch {
    // ignore
  }
}

const handleCoverUpdated = (newCoverUrl) => {
  state.userInfo.coverUrl = newCoverUrl || ''
  userStore.updateCover(newCoverUrl || '')
}

const handleToggleFollow = async () => {
  const targetId = profileUserId.value
  if (!targetId || state.followLoading || isOwnProfile.value) return
  state.followLoading = true
  const wasFollowing = state.relation.isFollowing
  try {
    if (wasFollowing) {
      await unfollowUser(targetId)
      state.relation.isFollowing = false
      state.relation.isMutual = false
      state.stats.followers = Math.max(0, (state.stats.followers || 0) - 1)
      ElMessage.success('已取消关注')
    } else {
      await followUser(targetId)
      state.relation.isFollowing = true
      state.relation.isMutual = Boolean(state.relation.isFollowedBy)
      state.stats.followers = (state.stats.followers || 0) + 1
      ElMessage.success(state.relation.isMutual ? '已互相关注，现可自由畅聊' : '关注成功')
    }
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('操作失败，请稍后重试')
    }
  } finally {
    state.followLoading = false
  }
}

const handleStartMessage = async () => {
  const targetId = profileUserId.value
  if (!targetId || state.chatLoading || isOwnProfile.value) return
  state.chatLoading = true
  try {
    const checkRes = await checkSession(targetId)
    let sessionId = checkRes?.data?.id
    if (!sessionId) {
      const createRes = await createSession(targetId)
      sessionId = createRes?.data
    }
    if (!sessionId) {
      ElMessage.error('创建对话失败，请稍后重试')
      return
    }
    router.push({
      name: 'Whisper',
      params: { chatNumber: userStore.userInfo.chatNumber },
      query: { sessionId }
    })
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('发起私信失败')
    }
  } finally {
    state.chatLoading = false
  }
}

const handleAvatarPresetUpdated = (newAvatarUrl) => {
  state.userInfo.avatarUrl = newAvatarUrl
  userStore.updateAvatar(newAvatarUrl)
}

const handleLocalAvatarFile = (file) => {
  const reader = new FileReader()
  reader.onload = (evt) => {
    selectedImage.value = evt.target.result
    showCropper.value = true
  }
  reader.readAsDataURL(file)
}

const handleCropComplete = async (blob) => {
  try {
    const formData = new FormData()
    formData.append('image', blob, `avatar_${Date.now()}.png`)
    const { data: newAvatarUrl } = await uploadImage(formData)
    await updateAvatar(chatNumber.value, newAvatarUrl)
    state.userInfo.avatarUrl = newAvatarUrl
    userStore.updateAvatar(newAvatarUrl)
    ElMessage.success('头像已更新')
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('头像更新失败')
    }
  }
}

const copyText = async (text, label) => {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success(`${label}已复制`)
  } catch {
    ElMessage.info(`${label}：${text}`)
  }
}

const copyCommunityId = () => copyText(String(chatNumber.value), '社区账号')
const copyLinkToClipboard = () => copyText(window.location.href, '主页链接')

const tabRouteMap = {
  profile: 'UserProfileDetails',
  posts: 'UserPosts',
  collections: 'UserCollections',
  following: 'UserFollowing',
  followers: 'UserFollowers'
}

const handleTabClick = (tab) => {
  const routeName = tabRouteMap[tab.props.name]
  if (routeName) router.push({ name: routeName, params: { chatNumber: chatNumber.value } })
}

const handleStatClick = (tabName) => {
  const routeName = tabRouteMap[tabName]
  if (routeName) router.push({ name: routeName, params: { chatNumber: chatNumber.value } })
}

watch(chatNumber, () => {
  if (chatNumber.value) {
    Promise.all([loadUserProfile(), loadUserStats()])
  }
})

onMounted(async () => {
  await Promise.all([loadUserProfile(), loadUserStats()])
})
</script>

<style scoped>
.profile-page {
  max-width: 960px;
  margin: 0 auto;
  padding: 20px 24px 56px;
}

.profile-sheet {
  background: var(--zl-bg-surface);
  border: 1px solid var(--zl-border);
  border-radius: 10px;
  overflow: hidden;
}

.cover-banner {
  position: relative;
  height: 204px;
  overflow: hidden;
  background: var(--zl-bg-subtle);
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.cover-edit-btn {
  position: absolute;
  top: 14px;
  right: 16px;
  z-index: 3;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 13px;
  border-radius: 99px;
  border: 1px solid rgba(255, 255, 255, 0.36);
  background: rgba(15, 23, 42, 0.48);
  color: #ffffff;
  font-size: 12.5px;
  font-weight: 600;
  cursor: pointer;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  opacity: 0.84;
  transition: opacity 0.18s ease, background-color 0.18s ease, transform 0.18s ease;
}

.cover-banner:hover .cover-edit-btn,
.cover-edit-btn:focus-visible {
  opacity: 1;
  background: rgba(15, 23, 42, 0.66);
}

.cover-edit-btn:hover {
  transform: translateY(-1px);
}

.profile-head {
  padding: 0 28px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-top: -46px;
}

.avatar-wrap {
  position: relative;
  width: 96px;
  height: 96px;
  border-radius: 50%;
  border: 4px solid #fff;
  box-shadow: var(--zl-shadow-sm);
  overflow: hidden;
  background: #fff;
}

.avatar-wrap.editable {
  cursor: pointer;
}

.hero-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.avatar-mask {
  position: absolute;
  inset: 0;
  background: rgba(20, 20, 19, 0.45);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
}

.avatar-wrap:hover .avatar-mask {
  opacity: 1;
}

.head-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 6px;
}

.btn-ic {
  margin-right: 5px;
}

.relation-pill {
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 4px;
  background: var(--zl-bg-subtle);
  color: var(--zl-text-secondary);
}

.relation-pill.mutual {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.identity-block {
  padding: 14px 28px 20px;
}

.name-line {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.nickname {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.gender-tag {
  font-size: 11px;
  font-weight: 600;
  padding: 1px 7px;
  border-radius: 4px;
}

.gender-tag.female {
  background: var(--zl-coral-soft);
  color: var(--zl-coral);
}

.gender-tag.male {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.id-btn {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 13px;
  color: var(--zl-text-muted);
  cursor: pointer;
  font-variant-numeric: tabular-nums;
}

.id-btn:hover {
  color: var(--zl-primary);
}

.bio-text {
  margin: 10px 0 0;
  font-size: 14.5px;
  line-height: 1.65;
  color: var(--zl-text-secondary);
}

.stats-row {
  margin-top: 16px;
  display: flex;
  flex-wrap: wrap;
  gap: 22px;
  font-size: 13.5px;
  color: var(--zl-text-muted);
}

.stat-link,
.stat-plain {
  border: none;
  background: transparent;
  padding: 0;
  color: var(--zl-text-muted);
  font-size: 13.5px;
}

.stat-link {
  cursor: pointer;
}

.stat-link strong,
.stat-plain strong {
  color: var(--zl-text-primary);
  font-weight: 700;
  margin-right: 3px;
  font-variant-numeric: tabular-nums;
}

.stat-link:hover strong {
  color: var(--zl-primary);
}

.tabs-wrap {
  padding: 0 28px 28px;
  border-top: 1px solid var(--zl-border-light);
}

@media (max-width: 640px) {
  .profile-page {
    padding: 0 0 36px;
  }

  .profile-sheet {
    border-radius: 0;
    border-left: none;
    border-right: none;
  }

  .cover-banner {
    height: 140px;
  }

  .profile-head,
  .identity-block,
  .tabs-wrap {
    padding-left: 18px;
    padding-right: 18px;
  }
}
</style>
