<template>
    <div class="coming-soon-container">
        <div class="content-wrapper">
            <!-- 施工图标 -->
            <el-icon :size="80" color="black" class="construction-icon">
                <GithubOutlined />
            </el-icon>

            <!-- 主要提示 -->
            <h2 class="title">该功能正处于研发中</h2>
            <p class="description">敬请期待...</p>

            <!-- 进度条 -->
            <el-progress :percentage="progress" :stroke-width="12" :format="progressFormat" status="success"
                class="progress-bar" />

            <!-- 动态装饰元素 -->
            <div class="decorations">
                <div v-for="(style, index) in dotStyles" :key="index" class="floating-dot" :style="style"></div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { GithubOutlined } from '@ant-design/icons-vue'

const progress = ref(0)
let interval = null

const dotStyles = [
    { animationDelay: '0s', left: '12%', top: '18%' },
    { animationDelay: '0.25s', left: '26%', top: '76%' },
    { animationDelay: '0.5s', left: '42%', top: '14%' },
    { animationDelay: '0.75s', left: '61%', top: '82%' },
    { animationDelay: '1.0s', left: '78%', top: '22%' },
    { animationDelay: '1.25s', left: '88%', top: '64%' },
    { animationDelay: '1.5s', left: '18%', top: '52%' },
    { animationDelay: '1.75s', left: '70%', top: '44%' }
]

// 进度条动画
onMounted(() => {
    interval = setInterval(() => {
        if (progress.value < 85) {
            progress.value = Math.min(85, progress.value + Math.random() * 15)
        } else {
            clearInterval(interval)
            interval = null
        }
    }, 300)
})

onBeforeUnmount(() => {
    if (interval) {
        clearInterval(interval)
        interval = null
    }
})

// 进度条文字格式化
const progressFormat = (p) => `开发进度 ${Math.min(p, 85).toFixed(1)}%`
</script>

<style scoped>
.coming-soon-container {
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: white;
    padding: 2rem;
}

.content-wrapper {
    position: relative;
    text-align: center;
    max-width: 600px;
    padding: 2.5rem;
    background: white;
    overflow: hidden;
}

.title {
    color: #2c3e50;
    font-size: 2.2rem;
    margin: 1.5rem 0 0.8rem;
}

.description {
    color: #7f8c8d;
    font-size: 1.1rem;
    margin-bottom: 2rem;
}

.progress-bar {
    margin: 2rem auto;
    width: 80%;
}

.action-button {
    margin-top: 1.5rem;
    padding: 0.8rem 2rem;
    font-size: 1.1rem;
    transition: transform 0.2s;
}

.action-button:hover {
    transform: translateY(-2px);
}

.floating-dot {
    position: absolute;
    width: 8px;
    height: 8px;
    background: #409EFF;
    border-radius: 50%;
    opacity: 0.3;
    animation: float 3s infinite ease-in-out;
}

@keyframes float {

    0%,
    100% {
        transform: translateY(0);
    }

    50% {
        transform: translateY(-15px);
    }
}

.construction-icon {
    animation: hammer 2s ease infinite;
    transform-origin: bottom center;
}

@keyframes hammer {
    0% {
        transform: rotate(0deg);
    }

    25% {
        transform: rotate(20deg);
        /* 向右旋转 */
    }

    50% {
        transform: rotate(-20deg);
        /* 向左旋转 */
    }

    75% {
        transform: rotate(20deg);
        /* 再次向右旋转 */
    }

    100% {
        transform: rotate(0deg);
        /* 回到起始位置 */
    }
}
</style>