<template>
    <div class="message-input">
        <div class="input-wrapper">
            <el-input v-model="postContent" placeholder="分享你的新鲜事..." type="textarea" :rows="4" resize="none"
                class="post-input" @keyup.enter="handlePost" />
            <div v-if="previewImages.length" class="image-preview">
                <div v-for="(img, idx) in previewImages" :key="idx" class="preview-item">
                    <img :src="img.url" class="preview-image" />
                    <el-icon class="remove-btn" @click="removeImage(idx)">
                        <Close />
                    </el-icon>
                </div>
            </div>
            <!-- 操作栏 -->
            <div class="action-container">
                <div class="action-bar">
                    <!-- 表情选择 -->
                    <el-popover ref="emojiPopoverRef" placement="bottom-start" :width="300" trigger="click">
                        <template #reference>
                            <el-button link class="content-btn">
                                <SmileOutlined style="font-size: 20px;" />
                                <span class="emoji-text">表情</span>
                            </el-button>
                        </template>
                        <div class="emoji-picker">
                            <span v-for="(emoji, index) in emojis" :key="index" class="emoji-item"
                                @click="insertEmoji(emoji)">
                                {{ emoji }}
                            </span>
                        </div>
                    </el-popover>

                    <!-- 图片上传 -->
                    <el-upload action="#" :auto-upload="false" :show-file-list="false" :on-change="handleImageSelect">
                        <el-button link class="content-btn">
                            <el-icon size="20">
                                <Picture />
                            </el-icon>
                            <span class="action-text">图片</span>
                        </el-button>
                    </el-upload>

                    <el-button link class="content-btn">
                        <el-icon size="20">
                            <Paperclip />
                        </el-icon>
                        <span class="action-text">关联话题</span>
                    </el-button>
                </div>


                <div class="form-actions">
                    <el-button type="primary" :icon="Promotion" class="send-btn" @click="handlePost">发布</el-button>
                </div>
            </div>
        </div>
    </div>
    <!-- </div> -->
</template>
<script setup>
import { ref } from 'vue';
import { SmileOutlined } from '@ant-design/icons-vue';
import { Promotion } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus';
import axios from '@/services/axios'

const postContent = ref('');
const emojis = [
    // 笑脸与情感
    '😀', '😁', '😂', '🤣', '😃', '😄', '😅', '😇', '😉', '😊',
    '🙂', '😍', '🥰', '😘', '😋', '😛', '😜', '🤪', '😝', '🤑',

    // 手势与动作
    '👍', '👎', '👌', '✌️', '🤞', '🤟', '🤘', '🤙', '👋', '👏',
    '🙌', '👐', '✋', '💪', '🦾', '🦿', '🦵', '🦶',

    // 物品与符号
    '🎉', '✨', '❤️', '🔥', '💡', '💯', '🎁', '🎈', '🎂', '🎃',
    '🎄', '🎆', '🎇', '🎗️', '🎖️', '🏆', '🏅', '🥇', '🥈', '🥉',

    // 自然与动物
    '🌞', '🌝', '🌛', '🌜', '🌚', '🌕', '🌖', '🌗', '🌘', '🌑',
    '🐶', '🐱', '🐭', '🐹', '🐰', '🦊', '🐻', '🐼', '🐨', '🐯',

    // 特殊场景
    '🚀', '💎', '📌', '📍', '✅', '❌', '⭕', '❎', '➡️', '⬅️',
    '💤', '🚫', '⚠️', '⚡', '🌀', '💨', '🌈', '🌊', '🎯', '⚽'
];
const previewImages = ref([]);
const userInfo = JSON.parse(localStorage.getItem('userInfo'));
const userId = userInfo.userId;
// 添加表情弹窗引用
const emojiPopoverRef = ref(null);

const emit = defineEmits(['post-created']);

// 插入表情
const insertEmoji = (emoji) => {
    postContent.value += emoji;
    // 关闭表情弹窗
    if (emojiPopoverRef.value) {
        emojiPopoverRef.value.hide();
    }
};

// 处理图片选择
const handleImageSelect = (file) => {
    const reader = new FileReader();
    reader.onload = (e) => {
        previewImages.value.push({
            url: e.target.result,
            file: file.raw
        });
    };
    reader.readAsDataURL(file.raw);
};

// 删除图片
const removeImage = (index) => {
    previewImages.value.splice(index, 1);
};

const handlePost = async () => {
    try {
        // 验证内容或图片至少有一个
        if (!postContent.value.trim() && previewImages.value.length === 0) {
            return ElMessage.warning('内容或图片不能为空');
        }

        // 创建FormData对象
        const formData = new FormData();
        formData.append('content', postContent.value);
        previewImages.value.forEach((img) => {
            formData.append('images', img.file);
        });

        // 发送请求
        const { data } = await axios.post(`/posts/create/${userId}`, formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });

        // 处理响应数据
        const newPost = {
            ...data,
            id: data.postId,
            author: data.nickname,
            avatar: data.avatarUrl,
            time: new Date(data.releaseDate).getTime(),
            images: data.images || [],
            comments: 0,
            likes: 0,
            liked: false
        };

        // 触发事件
        emit('post-created', newPost);

        // 清空内容
        postContent.value = '';
        previewImages.value = [];
        ElMessage.success('发布成功');
    } catch (error) {
        console.error('发布失败:', error);
        ElMessage.error(`发布失败: ${error.response?.data?.message || error.message}`);
    }
};


</script>
<style scoped>
.post-input {
    margin-bottom: 12px;
}

.message-input {
    position: relative;
    padding: 16px;
}

.input-wrapper {
    position: relative;
}

.action-container {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 12px;
}

.image-preview {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
    gap: 8px;
    margin-top: 12px;
}

.preview-item {
    position: relative;
    width: 100px;
    height: 100px;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    transition: transform 0.2s;
}

.preview-item:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.preview-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.remove-btn {
    position: absolute;
    top: 4px;
    right: 4px;
    background: rgba(0, 0, 0, 0.6);
    color: white;
    border-radius: 50%;
    padding: 3px;
    cursor: pointer;
    transition: background 0.2s;
}

.remove-btn:hover {
    background: rgba(0, 0, 0, 0.8);
}

.form-actions {
    justify-content: flex-end;
    display: flex;
    margin-left: auto;
}

.action-bar {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 8px;
}

.emoji-text {
    margin-left: 5px;
}

.content-btn {
    padding: 4px;
    color: #606266;

    &:hover {
        color: #0078D4;
    }
}

.send-btn {
    margin-left: auto;
    padding: 8px 20px;
    border-radius: 18px;
    box-shadow: 0 2px 8px rgba(26, 115, 232, 0.2);
    transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);

    &:disabled {
        opacity: 0.7;
        cursor: not-allowed;
    }
}

/* 悬停动画 */
.send-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(26, 115, 232, 0.3);
}

/* 按下效果 */
.send-btn:active {
    transform: translateY(0);
    box-shadow: 0 1px 4px rgba(26, 115, 232, 0.2);
}

.emoji-picker {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    /* 项间距 */
    max-height: 300px;
    overflow-y: auto;
    padding: 8px 4px;
}

.emoji-item {
    flex: 0 0 calc(5% - 8px);
    /* 每行5个（100%/5=20%），扣除间隙 */
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 24px;
    cursor: pointer;
    padding: 6px;
    border-radius: 4px;
    transition: all 0.2s;
}

.emoji-item:hover {
    background-color: #f0f2f5;
    transform: scale(1.15);
}

.emoji-item:active {
    transform: scale(0.95);
}

/* 滚动条样式 */
.emoji-picker::-webkit-scrollbar {
    width: 6px;
}

.emoji-picker::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
}

.emoji-picker::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;
}

.emoji-picker::-webkit-scrollbar-thumb:hover {
    background: #a8a8a8;
}
</style>
