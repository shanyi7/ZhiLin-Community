<template>
    <div class="login-container">
        <!-- 左侧展示区 -->
        <div class="left-banner">
            <div class="banner-content">
                <!-- <h1 class="system-title">智邻社区管理系统</h1> -->
                <!-- <p class="system-subtitle">智慧社区数字化解决方案</p> -->
                <div class="image-container">
                    <img src="@/assets/image/Logo/HomeLogo.jpg" alt="社区展示" class="banner-image" />
                </div>
                <div class="feature-list">
                    <div class="feature-item">
                        <el-icon :size="24" color="#fff">
                            <Avatar />
                        </el-icon>
                        <span>智能信息管理</span>
                    </div>
                    <div class="feature-item">
                        <el-icon :size="24" color="#fff">
                            <Promotion />
                        </el-icon>
                        <span>即时在线交流</span>
                    </div>
                </div>
            </div>
        </div>

        <!-- 右侧登录区 -->
        <div class="right-login">
            <div class="login-card">
                <div class="header">
                    <h2 class="welcome-text">欢迎回来</h2>
                    <p class="login-tip">请输入您的账号登录系统</p>
                </div>

                <el-form :model="loginForm" :rules="rules" ref="loginFormRef" @submit.prevent>
                    <!-- 表单内容保持不变 -->
                    <el-form-item prop="account">
                        <el-input v-model="loginForm.account" placeholder="请输入账号" class="custom-input"
                            prefix-icon="User" size="large" @keyup.enter="toLogin" />
                    </el-form-item>

                    <el-form-item prop="password">
                        <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" class="custom-input"
                            prefix-icon="Lock" show-password size="large" @keyup.enter="toLogin" />
                    </el-form-item>

                    <div class="remember-forgot">
                        <el-checkbox v-model="rememberMe">记住登录</el-checkbox>
                        <el-link type="primary" :underline="false">忘记密码?</el-link>
                    </div>

                    <div class="button-group">
                        <el-button class="login-btn" type="primary" size="large" :loading="loading" @click="toLogin">
                            立即登录
                        </el-button>
                        <el-button class="reset-btn" type="plain" size="large" @click="resetForm">
                            重置
                        </el-button>
                    </div>

                    <!-- <div class="footer">
                        <span class="tip-text">没有账号？</span>
                        <router-link to="/register" class="register-link">立即注册</router-link>
                    </div> -->

                    <div class="divider">
                        <span class="line"></span>
                        <span class="text">其他登录方式</span>
                        <span class="line"></span>
                    </div>

                    <div class="social-login">
                        <el-tooltip content="GitHub登录" placement="top">
                            <el-button circle size="large">
                                <GithubOutlined class="social-icon" />
                            </el-button>
                        </el-tooltip>
                        <el-tooltip content="微信登录" placement="top">
                            <el-button circle size="large">
                                <WechatOutlined class="social-icon" />
                            </el-button>
                        </el-tooltip>
                        <el-tooltip content="QQ登录" placement="top">
                            <el-button circle size="large">
                                <QqOutlined class="social-icon" />
                            </el-button>
                        </el-tooltip>
                    </div>
                </el-form>
            </div>
        </div>
    </div>
</template>

<script setup>
// 脚本部分保持不变
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { GithubOutlined, QqOutlined, WechatOutlined } from '@ant-design/icons-vue'
import axios from '@/http/axios';

const router = useRouter()
const loginFormRef = ref(null)
const rememberMe = ref(false)
const loading = ref(false)

const loginForm = reactive({
    account: '',
    password: ''
})

const rules = reactive({
    account: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '长度在3到20个字符', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '长度在6到20个字符', trigger: 'blur' }
    ]
})

// const toLogin = () => {
//     loginFormRef.value.validate((valid) => {
//         if (valid) {
//             loading.value = true
//             setTimeout(() => {
//                 ElMessage.success('登录成功')
//                 localStorage.setItem('isLoggedIn', 'true')
//                 router.push({ path: '/admin' })
//                 loading.value = false
//             }, 1000)
//         }
//     })
// }
const toLogin = async () => {
    try {
        await loginFormRef.value.validate()
        loading.value = true
        const res = await axios.post('/admin', {
            account: loginForm.account,
            password: loginForm.password,
        })
        if (res.code === 1) {
            ElMessage.success('登录成功')
            localStorage.setItem('token', res.data.token)
            localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))
            localStorage.setItem('isLoggedIn', 'true')
            router.push({ path: '/admin' })
        } else {
            ElMessage.error(res.msg || '账号或密码错误')
        }
    } catch (error) {
        if (error && error.message && error.message !== 'NOT_LOGIN') {
            // 表单校验失败不重复弹窗
        }
    } finally {
        loading.value = false
    }
}
const resetForm = () => {
    loginFormRef.value.resetFields()
}
</script>

<style scoped>
.login-container {
    display: flex;
    height: 100vh;
    background: #ffffff;
    overflow: hidden;
    border-radius: 10px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.05);
}

/* 左侧展示区样式 */
.left-banner {
    flex: 1;
    background-color: #1a2b3c;
    padding: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    position: relative;
    overflow: hidden;
}

.banner-content {
    max-width: 600px;
    text-align: center;
    z-index: 2;
}

.system-title {
    font-size: 2.2rem;
    font-weight: 600;
    letter-spacing: 1.5px;
    margin-bottom: 1.2rem;
}

.system-subtitle {
    font-size: 1.2rem;
    opacity: 0.9;
    margin-bottom: 3rem;
}

.image-container {
    /* border-radius: 16px; */
    overflow: hidden;
    /* box-shadow: 0 12px 32px rgba(0, 0, 0, 0.2); */
    margin-bottom: 2.5rem;
}

.banner-image {
    width: 100%;
    height: auto;
    object-fit: cover;
    transition: transform 0.3s ease;
}

/* .banner-image:hover {
    transform: scale(1.03);
} */

.feature-list {
    display: flex;
    gap: 2rem;
    justify-content: center;
    margin-top: 2rem;
}

.feature-item {
    display: flex;
    align-items: center;
    gap: 0.8rem;
    font-size: 1.1rem;
    opacity: 0.9;
}

/* 右侧登录区样式 */
.right-login {
    flex: 1;
    display: flex;
    padding: 40px;
    align-items: center;
    justify-content: center;
    /* background: #f6f7fb; */
}

.login-card {
    background: white;
    padding: 40px 35px;
    /* border-radius: 20px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.05); */
    width: 480px;
    /* margin: 0 auto; */
    margin-top: 20px;
    transform: translateY(-5%);
}

.welcome-text {
    font-size: 2rem;
    color: #1a1a1a;
    margin-bottom: 0.8rem;
    text-align: center;
}

.login-tip {
    color: #666;
    text-align: center;
    margin-bottom: 2.5rem;
}

.custom-input {
    margin: 0.8rem 0;
}

.login-btn {
    width: 100%;
    margin-bottom: 12px;
}

.button-group {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-top: 1.5rem;
}

.reset-btn {
    width: 100%;
    display: block;
    margin-left: auto;
}

.remember-forgot {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin: 1.2rem 0;
}

.footer {
    text-align: center;
    margin: 2rem 0;
    color: #666;
}

.register-link {
    color: #4a6ee0;
    font-weight: 500;
    margin-left: 0.5rem;
}

.divider {
    display: flex;
    align-items: center;
    margin: 1.5rem 0;
}

.line {
    flex: 1;
    height: 1px;
    background: #ddd;
}

.text {
    padding: 0 1.2rem;
    color: #999;
    font-size: 0.9rem;
}

.social-login {
    display: flex;
    justify-content: center;
    gap: 1.5rem;
}

.social-icon {
    font-size: 1.8rem;
    color: #666;
    transition: all 0.3s ease;
}

.social-icon:hover {
    color: #4a6ee0;
    transform: scale(1.1);
}

@media (max-width: 768px) {
    .login-container {
        flex-direction: column;
    }

    .left-banner {
        padding: 3rem 1.5rem;
        text-align: center;
    }

    .system-title {
        font-size: 2rem;
    }

    .banner-image {
        height: 280px;
    }

    .login-card {
        width: 90%;
        padding: 2rem;
        margin: 2rem 0;
    }
}
</style>