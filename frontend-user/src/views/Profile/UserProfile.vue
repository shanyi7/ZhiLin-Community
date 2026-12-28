<template>
    <div class="user-profile-container">
        <!-- 主体内容区 -->
        <el-main>
            <div class="main-content">
                <el-card shadow="never" class="box-card">
                    <div class="clearfix">
                        <el-row :gutter="20">
                            <el-col :span="3">
                                <div class="avatar-container">
                                    <!-- @mouseover="state.showCamera = true"
                                    @mouseout="state.showCamera = false" -->
                                    <img :src="state.userInfo.avatarUrl" alt="User Avatar" @error="handleAvatarError"
                                        class="user-avatar" />
                                    <div class="camera-overlay" @click="triggerFileInput">
                                        <el-icon>
                                            <Camera />
                                        </el-icon>
                                    </div>
                                    <input ref="fileInput" type="file" accept="image/*" hidden
                                        @change="handleFileSelect" />

                                    <!-- 头像裁剪组件 -->
                                    <AvatarCropper v-model:dialogVisibleCropper="showCropper"
                                        :initialImage="selectedImage" @confirm="handleCropComplete" />
                                </div>
                                <!-- 添加分享按钮 -->
                                <el-button link type="primary" round @click="copyLinkToClipboard">
                                    <el-icon size="25" class="share-button">
                                        <Share />
                                    </el-icon>
                                </el-button>
                            </el-col>

                            <el-col :span="21">
                                <h2>{{ state.userInfo.nickname }}</h2>
                                <div class="community-id" v-if="chatNumber" @click="copyCommunityId">
                                    <span class="prefix">社区ID：</span>
                                    <span class="id-text">{{ chatNumber }}</span>
                                    <el-tooltip content="社区唯一标识符，不可修改，点击复制" placement="right" effect="light">
                                        <el-icon class="info-icon">
                                            <InfoFilled />
                                        </el-icon>
                                    </el-tooltip>
                                </div>
                                <p v-if="state.userInfo.briefing" class="bio-text">{{ state.userInfo.briefing }}</p>
                                <el-tag type="info" v-if="state.userInfo.gender === 'female'"
                                    class="custom-female-tag"><el-icon color="#d81e5b">
                                        <Female />
                                    </el-icon>女</el-tag>
                                <el-tag type="info" v-else-if="state.userInfo.gender === 'male'"
                                    class="custom-male-tag"> <el-icon color=" #00bfff">
                                        <Male />
                                    </el-icon>男
                                </el-tag>
                            </el-col>
                        </el-row>
                    </div>

                    <hr style="margin: 20px 0; border: none; height: 0.5px; background-color: #ddd;">

                    <div class="stats">
                        <el-row :gutter="20">
                            <el-col :span="2">
                                <span class="stat-item" @click="handleStatClick('following')">关注 <strong>{{
                                    state.stats.following
                                        }}</strong></span>
                            </el-col>
                            <el-col :span="2">
                                <span class="stat-item" @click="handleStatClick('followers')">粉丝 <strong>{{
                                    state.stats.followers
                                        }}</strong></span>
                            </el-col>
                            <el-col :span="2">
                                <span>积分 <strong>{{ state.stats.points }}</strong></span>
                            </el-col>
                            <el-col :span="2">
                                <span>获赞 <strong>{{ state.stats.likes }}</strong></span>
                            </el-col>
                            <el-col :span="2">
                                <span>浏览 <strong>{{ state.stats.views }}</strong></span>
                            </el-col>
                        </el-row>
                    </div>
                </el-card>

                <!-- 标签页 -->
                <el-card shadow="never" style="margin-bottom: 20px;">
                    <el-tabs :model-value="activeTab" @tab-click="handleTabClick">
                        <el-tab-pane label="个人资料" name="profile">
                            <UserProfileDetails />
                        </el-tab-pane>
                        <el-tab-pane label="我的帖子" name="posts">
                            <UserPosts />
                            <!-- <div v-if="state.posts.length === 0" class="empty-state">
                                <div class="info">
                                    <el-icon :size="50">
                                        <MessageBox />
                                    </el-icon>
                                    <p>您还没有分享过帖子哦</p>
                                </div>
                                <el-button type="primary" @click="createPost">分享帖子</el-button>
                            </div> -->
                        </el-tab-pane>
                        <el-tab-pane label="社区活动" name="activities">
                            <div v-if="!emptyStates.hasActivities" class="empty-state">
                                <div class="info">
                                    <el-icon :size="50">
                                        <Failed />
                                    </el-icon>
                                    <p>您还没有参与任何社区活动</p>
                                </div>
                                <el-button type="primary" @click="joinActivity">参加活动</el-button>
                            </div>
                        </el-tab-pane>
                        <el-tab-pane label="关注列表" name="following">
                            <UserFollowing />
                        </el-tab-pane>
                        <el-tab-pane label="粉丝列表" name="followers">
                            <UserFollowers />
                        </el-tab-pane>
                        <el-tab-pane label="收藏夹" name="collections">
                            <UserCollections />
                            <!-- <div v-if="!emptyStates.hasCollections" class="empty-state">
                                <div class="info">
                                    <el-icon :size="50">
                                        <Star />
                                    </el-icon>
                                    <p>您的收藏夹为空</p>
                                </div>
                                <el-button type="primary" @click="addFavorite">添加收藏</el-button>
                            </div> -->
                        </el-tab-pane>
                    </el-tabs>
                </el-card>
            </div>
        </el-main>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue';
import { useRoute, useRouter } from 'vue-router'
import axios from '@/services/axios'
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/stores/user';
import UserProfileDetails from './UserProfileDetails.vue';
import UserPosts from './UserPosts.vue';
import UserFollowing from './UserFollowing.vue';
import UserFollowers from './UserFollowers.vue';
import UserCollections from './UserCollections.vue';
import AvatarCropper from '@/components/cropper/AvatarCropper.vue';

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();
const chatNumber = route.params.chatNumber
const defaultAvatar = require('@/assets/images/avatar/default.jpg');
// 裁剪相关状态
const showCropper = ref(false)
const selectedImage = ref(null)
const fileInput = ref(null)

const state = reactive({
    userInfo: {       // 用户信息
        nickname: '',
        briefing: '',
        gender: '',
        avatarUrl: ''
    },
    stats: {         // 用户统计信息  
        following: 0,
        followers: 0,
        points: 0,
        likes: 0,
        views: 0
    },
    posts: [],                  // 用户帖子
    loading: false,
    activeTab: 'profile',     // 默认激活的标签页
    showCamera: false         // 是否显示摄像头
});

// 空状态相关
const emptyStates = reactive({
    hasProfileData: true,     // 是否有个人资料数据
    hasActivities: false,     // 是否有社区活动数据
    hasInteractions: false,   // 是否有互动历史数据
    hasCollections: false,    // 是否有收藏夹数据
    hasNotifications: false   // 是否有通知数据
});

onMounted(async () => {
    await loadUserProfile();
    await loadUserStats();
});

// 加载用户资料
const loadUserProfile = async () => {
    try {
        state.loading = true;
        const { data } = await axios.get(`/user/profile/${chatNumber}`);
        state.userInfo = {
            nickname: data.nickname || '未命名用户',
            briefing: data.briefing || '这个人很懒，什么都没留下~',
            gender: data.gender || 'unknown',
            avatarUrl: data.avatarUrl || defaultAvatar,
        };
        emptyStates.hasProfileData = !!data.briefing; // 根据实际字段调整
    } catch (error) {
        handleApiError(error, '无法加载用户资料');
    } finally {
        state.loading = false;
    }
};

// 加载用户统计数据
const loadUserStats = async () => {
    try {
        const { data } = await axios.get(`/user/stats/${chatNumber}`);
        state.stats = {
            following: data.following || 0,
            followers: data.followers || 0,
            points: data.points || 0,
            likes: data.likes || 0,
            views: data.views || 0
        };
    } catch (error) {
        handleApiError(error, '无法加载统计数据');
    }
};
// 触发文件选择
const triggerFileInput = () => {
    fileInput.value.click()
}

// 处理文件选择
const handleFileSelect = async (e) => {
    const file = e.target.files[0]
    if (!file) return

    // 文件验证
    if (!validateFile(file)) return

    // 读取文件并显示裁剪器
    const reader = new FileReader()
    reader.onload = (e) => {
        selectedImage.value = e.target.result
        showCropper.value = true
    }
    reader.readAsDataURL(file)
}

// 文件验证逻辑
const validateFile = (file) => {
    const MAX_SIZE = 10 * 1024 * 1024 // 10MB
    const ALLOWED_TYPES = ['image/jpeg', 'image/png']

    if (file.size > MAX_SIZE) {
        ElMessage.error('文件大小不能超过10MB')
        return false
    }

    if (!ALLOWED_TYPES.includes(file.type)) {
        ElMessage.error('仅支持JPEG/PNG格式')
        return false
    }

    return true
}

// 处理裁剪完成
const handleCropComplete = async (blob) => {
    try {
        // 创建FormData
        const formData = new FormData()
        const filename = `avatar_${Date.now()}.png`
        formData.append('image', blob, filename)

        // 上传到服务器
        const { data: uploadData } = await axios.post('/upload/image', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })

        // 更新用户信息
        const newAvatarUrl = uploadData
        await axios.put(`/user/update-avatar/${chatNumber}`, {
            avatarUrl: newAvatarUrl
        })

        // 更新前端状态
        state.userInfo.avatarUrl = newAvatarUrl
        userStore.updateAvatar(newAvatarUrl)

        ElMessage.success('头像更新成功')
    } catch (error) {
        console.error('上传失败:', error)
        ElMessage.error('头像更新失败')
    }
}
// 处理头像上传
// const handleAvatarUpload = () => {
//     const fileInput = document.createElement('input');
//     fileInput.type = 'file';
//     fileInput.accept = 'image/*';

//     fileInput.onchange = async (e) => {
//         const file = e.target.files[0];
//         if (file) {
//             if (file.size > 10 * 1024 * 1024) {
//                 ElMessage.error('文件大小不能超过10MB');
//                 return;
//             }
//             if (!['image/jpeg', 'image/png'].includes(file.type)) {
//                 ElMessage.error('仅支持JPEG/PNG格式');
//                 return;
//             }

//             try {
//                 const formData = new FormData();
//                 formData.append('image', file);
//                 // 上传图片到后端
//                 const { data: uploadData } = await axios.post(`/upload/image`, formData, {
//                     headers: {
//                         'Content-Type': 'multipart/form-data'
//                     }
//                 });
//                 // 更新用户头像URL
//                 const newAvatarUrl = uploadData;
//                 console.log(newAvatarUrl);
//                 await axios.put(`/user/update-avatar/${chatNumber}`, { avatarUrl: newAvatarUrl });
//                 // 更新前端显示
//                 state.userInfo.avatarUrl = newAvatarUrl;
//                 userStore.updateAvatar(newAvatarUrl)
//                 ElMessage.success('头像更新成功');
//             } catch (error) {
//                 ElMessage.error('头像上传失败');
//                 console.error('Upload error:', error);
//             }
//         }
//     };
//     fileInput.click();
// };

// 处理头像加载错误
const handleAvatarError = (e) => {
    e.target.src = defaultAvatar;
};

// 通用错误处理
const handleApiError = (error, defaultMsg) => {
    console.error('API Error:', error);
    const message = error.response?.data?.message || defaultMsg;
    ElMessage.error(message);
};
// 复制链接到剪贴板
// const copyLinkToClipboard = () => {
//     const link = window.location.href;
//     navigator.clipboard.writeText(link).then(() => {
//         ElMessage.success('链接已复制到剪贴板！');
//     }, (err) => {
//         console.error('Failed to copy text: ', err);
//     });
// };
// const copyCommunityId = () => {
//     navigator.clipboard.writeText(state.userInfo.communityId)
//         .then(() => ElMessage.success('ID已复制'))
//         .catch(() => ElMessage.error('复制失败'));
// };
const copyLinkToClipboard = () => {
    const link = window.location.href;

    // 安全上下文判断 + 剪贴板API兼容性检查 
    if (window.isSecureContext && navigator.clipboard) {
        navigator.clipboard.writeText(link)
            .then(() => ElMessage.success('链接已复制到剪贴板！'))
            .catch(err => {
                console.error('复制失败:', err);
                ElMessage.error(`复制失败: ${err.message}`);
            });
    } else {
        // 降级方案：execCommand实现 
        const textArea = document.createElement('textarea');
        textArea.value = link;
        textArea.style.position = 'fixed';
        textArea.style.opacity = '0';  // 避免视觉干扰

        document.body.appendChild(textArea);
        textArea.select();

        try {
            const success = document.execCommand('copy');
            document.body.removeChild(textArea);
            if (success) {
                ElMessage.success('链接已复制到剪贴板！');
            } else {
                throw new Error('execCommand执行失败');
            }
        } catch (err) {
            console.error('传统复制方式失败:', err);
            ElMessage.error('复制失败，请手动复制地址栏');
        }
    }
};
const copyCommunityId = () => {
    // 新增剪贴板API存在性检查
    if (!navigator.clipboard) {
        // 降级方案：使用旧版execCommand
        const textArea = document.createElement('textarea');
        textArea.value = chatNumber;
        textArea.style.position = 'fixed';  // 避免滚动到页面底部
        document.body.appendChild(textArea);
        textArea.focus();
        textArea.select();

        try {
            const successful = document.execCommand('copy');
            document.body.removeChild(textArea);
            if (successful) {
                ElMessage.success('ID已复制');
                return;
            }
            throw new Error('复制失败');
        } catch (err) {
            ElMessage.error('复制失败');
            return;
        }
    }

    // 原始现代剪贴板API
    navigator.clipboard.writeText(chatNumber)
        .then(() => ElMessage.success('ID已复制'))
        .catch(() => ElMessage.error('复制失败'));
};
const activeTab = computed(() => {
    const matched = route.matched.find(r => r.meta?.tab)
    return matched ? matched.meta.tab : 'profile'
})

// 处理标签切换
const handleTabClick = (tab) => {
    const tabName = tab.props.name
    router.push({
        name: `User${tabName.charAt(0).toUpperCase() + tabName.slice(1)}`,
        params: { chatNumber }
    })
}
// 处理统计项点击
const handleStatClick = (type) => {
    const routeName = `User${type.charAt(0).toUpperCase() + type.slice(1)}`
    router.push({
        name: routeName,
        params: {
            chatNumber,
            ...route.params
        }
    })
    // 滚动到选项卡区域
    nextTick(() => {
        const tabCard = document.querySelector('.el-card__body')
        tabCard?.scrollIntoView({ behavior: 'smooth' })
    })
}
// const createPost = () => {
//     console.log('Create post');
// };

const joinActivity = () => {
    console.log('Join activity');
};

// const startInteraction = () => {
//     console.log('Start interaction');
// };

// const addFavorite = () => {
//     console.log('Add favorite');
// };

</script>
<style scoped>
.user-profile-container {
    height: 100vh;
    display: flex;
    flex-direction: column;
}

.user-avatar {
    height: 100px;
    width: 100px;
    border-radius: 50%;
    cursor: pointer;
}

.avatar-container {
    position: relative;
    display: inline-block;
    margin-top: 15px;
    margin-left: 15px;
    transition: all 0.3s ease;
}

.camera-overlay {
    position: absolute;
    top: 0;
    left: 0;
    background-color: rgba(0, 0, 0, 0.6);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1;
}

.camera-overlay .el-icon {
    color: white;
    font-size: 30px;
}

/* 相机图标默认状态 */
.camera-overlay {
    position: absolute;
    top: 0;
    left: 0;
    height: 100px;
    width: 100px;
    border-radius: 50%;
    background-color: rgba(0, 0, 0, 0.6);
    display: flex;
    justify-content: center;
    align-items: center;
    opacity: 0;
    transition: opacity 0.3s ease;
    cursor: pointer;
    z-index: 1;
}

/* 鼠标悬停时显示 */
.avatar-container:hover .camera-overlay {
    opacity: 1;
}

/* 图标颜色 */
.camera-overlay .el-icon {
    color: white;
    font-size: 30px;
    transition: transform 0.2s ease;
}

/* 悬停微交互 */
.camera-overlay:hover .el-icon {
    transform: scale(1.1);
}


.fade-enter-active,
.fade-leave-active {
    transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
    opacity: 0;
}

.clearfix::after {
    content: '';
    display: table;
    clear: both;
}

.share-button {
    margin-left: 1115px;
    color: #666666;
    cursor: pointer;
}

.share-button .el-button {
    background-color: #409EFF;
    color: white;
    border: none;
    border-radius: 5px;
    padding: 10px 20px;
}

.share-button :hover {
    color: #66b1ff;
}

.community-id {
    display: flex;
    align-items: center;
    margin: 8px 0;
    color: #666;
    font-size: 14px;

    .prefix {
        color: #909399;
        margin-right: 2px;
    }

    .id-text {
        letter-spacing: 0.5px;
        font-family: monospace;
        /* 等宽字体增强可读性 */
    }

    .info-icon {
        margin-left: 8px;
        cursor: pointer;
        color: #c0c4cc;
        transition: color 0.3s;

        &:hover {
            color: #409EFF;
        }
    }
}

.bio-text {
    color: #666666;
    font-size: 14px;
}

.info {
    color: #666666;
}

.custom-female-tag {
    background-color: #ffe4e1;
    border-color: #ffc0cb;
}

.custom-male-tag {
    background-color: #e0f7fa;
    border-color: #b3e5fc;
}

.el-tag {
    color: inherit;
}

.stats {
    margin-top: 10px;
}

.stats span {
    display: inline-block;
    padding: 0px;
}

.stat-item {
    cursor: pointer;
    transition: all 0.3s ease;
    padding: 4px 8px;
    border-radius: 4px;
}

.stat-item:hover {
    background-color: #f5f7fa;
    color: #409eff;
}

.stat-item:hover strong {
    color: #409eff;
}

.stat-item strong {
    transition: color 0.3s ease;
    color: #606266;
}

.empty-state {
    text-align: center;
    padding: 50px;
}

.empty-state img {
    width: 100px;
    height: 100px;
    margin-bottom: 10px;
}

.main-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
}

.box-card {
    margin-bottom: 20px;
    border-radius: 8px;
    padding: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
    transition: all 0.3s ease-in-out;
    position: relative;
    overflow: hidden;

    &:hover {
        background-color: #34495e !important;
        color: #0078D4 !important;

        &::after {
            content: '';
            position: absolute;
            left: 0;
            bottom: 0;
            height: 2px;
            width: 100%;
            background-color: #0078D4;
            transform: translateY(100%);
            transition: transform 0.2s ease-out;
            transform: translateY(0);
        }

        .el-icon {
            color: #0078D4 !important;
        }
    }

    &::after {
        content: '';
        position: absolute;
        left: 0;
        bottom: 0;
        height: 2px;
        width: 100%;
        background-color: #0078D4;
        transform: translateY(100%);
        transition: transform 0.2s ease-out;
    }
}

:deep(.el-menu-item:hover) {
    .el-sub-menu__title {
        background-color: #34495e !important;
        color: #0078D4 !important;

        .el-icon {
            color: #0078D4 !important;
        }
    }
}

:deep(.el-menu-item.is-active) {
    background-color: #34495e !important;
    color: #0078D4 !important;

    &::after {
        transform: translateY(0);
    }

    .el-icon {
        color: #0078D4 !important;
    }
}
</style>
