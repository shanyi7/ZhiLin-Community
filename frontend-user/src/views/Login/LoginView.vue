<template>
    <div class="login-container">
        <!-- 内容包装器 -->
        <div class="content-wrapper">
            <!-- 左侧图片 -->
            <div class="image-container content-block">
                <img src="@/assets/images/info/Log In.png" alt="Login Image" class="login-image">
            </div>
            <!-- 右侧登录表单 -->
            <div class="form-container content-block">
                <img src="@/assets/images/logo/max.jpg" alt="Logo"
                    style="height: 150px;width: 250px; margin-right: 15px;margin-bottom: 15px;" />
                <el-card class="box-card">
                    <template #header>
                        <div class="clearfix">
                            <span>用户登录</span>
                        </div>
                    </template>
                    <el-form :model="loginForm" status-icon :rules="rules" ref="loginFormRef" label-width="100px"
                        @submit.prevent>
                        <el-form-item label="账号" prop="account">
                            <el-input v-model="loginForm.account" placeholder="请输入社区账号/手机号/邮箱"
                                class="input-field"></el-input>
                        </el-form-item>
                        <el-form-item label="密码" prop="password">
                            <el-input type="password" v-model="loginForm.password" autocomplete="off" show-password
                                placeholder="请输入密码" class="input-field"></el-input>
                        </el-form-item>
                        <el-form-item label="验证码" prop="captcha">
                            <div style="display: flex; align-items: center;">
                                <el-input v-model="loginForm.captcha" placeholder="请输入验证码"
                                    class="input-field captcha-input"></el-input>
                                <img :src="captchaUrl" @click="refreshCaptcha" class="captcha-img">
                            </div>
                        </el-form-item>
                        <!-- 按钮居中对齐 -->
                        <el-form-item class="button-container">
                            <el-button type="primary" @click="submitForm" class="submit-btn"
                                :loading="loading">登录</el-button>
                            <el-button @click="resetForm" class="reset-btn">重置</el-button>
                        </el-form-item>
                        <el-form-item class="link-container">
                            <el-link type="primary" @click="handleForgetPassword">忘记密码？</el-link>
                            <el-link type="success" @click="handleRegister">注册新账号</el-link>
                        </el-form-item>
                    </el-form>
                </el-card>
            </div>
        </div>
    </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import axios from '@/services/axios'

const router = useRouter();
const loginFormRef = ref(null);
const loading = ref(false) // 加载状态

const loginForm = reactive({
    account: '',
    password: '',
    captcha: ''
});

const rules = reactive({
    account: [
        { required: true, message: '请输入账号', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
    ],
    captcha: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { min: 4, max: 4, message: '验证码应为4位数', trigger: 'blur' }
    ]

});
const captchaUrl = ref(`/api/captcha?_t=` + Date.now());
const refreshCaptcha = () => {
    captchaUrl.value = `/api/captcha?_t=${Date.now()}`;
    loginForm.captcha = '';
};
const submitForm = async () => {
    try {
        await loginFormRef.value.validate();
        loading.value = true;

        const res = await axios.post('/login', {
            account: loginForm.account,
            password: loginForm.password,
            captcha: loginForm.captcha,
        });
        if (res.code === 1) {
            localStorage.setItem('token', res.data.token);
            localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo));
            const userId = res.data.userInfo.userId;
            try {
                await axios.put(`/presence/${userId}?online=true`);
            } catch (presenceErr) {
                // 在线状态更新失败不阻断登录主流程
            }
            ElMessage.success('登录成功');
            router.push({ path: '/hub' });
        } else if (res.code === 0 && res.msg === '验证码错误') {
            ElMessage.error('验证码有误，请重新输入！');
            refreshCaptcha();
        } else {
            ElMessage.error(res.msg || '账号或密码错误');
            refreshCaptcha();
        }
    } catch (error) {
        if (error && error.message && error.message !== 'NOT_LOGIN') {
            // 表单校验失败时不重复弹网络错误
        }
    } finally {
        loading.value = false;
    }
};

const resetForm = () => {
    loginFormRef.value.resetFields();
};

const handleRegister = () => {
    router.push({ path: '/user/register' });
};

const handleForgetPassword = () => {
    router.push({ path: '/user/reset' });
};
</script>

<style scoped>
.login-container {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
    background-color: #f0f2f5;
}

.content-wrapper {
    display: grid;
    grid-template-columns: 1fr 1fr;
    /* 调整右侧卡片的比例 */
    gap: 20px;
    max-width: 1200px;
    width: 90%;
    padding: 20px;
    box-sizing: border-box;
    border-radius: 10px;
    background-color: #ffffff;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.content-block {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
}

.image-container {
    background-color: #f9f9f9;
}

.form-container {
    background-color: #ffffff;
    text-align: left;
    flex-direction: column;
    justify-content: center;
    padding: 40px;
}

.box-card {
    width: 100%;
    height: 100%;
    max-width: 480px;
    border-radius: 10px;
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.community-title {
    font-family: 'Great Vibes', cursive;
    font-size: 3em;
    letter-spacing: 2px;
    color: #2C3E50;
    margin-bottom: 20px;
    text-align: left;
}

.login-image {
    width: 400px;
    height: 400px;
}

.el-form-item {
    margin-bottom: 24px;
}

.input-field {
    width: 90%;
    /* 确保输入框占据整个可用宽度 */
    height: 40px;
    /* 固定高度 */
    padding: 0px;
    /* 内边距 */
    font-size: 16px;
    /* 字体大小 */
    border-radius: 5px;
    /* 圆角 */
    border: 1px solid #dcdfe6;
    /* 边框颜色 */
    transition: border-color 0.3s ease;
    /* 平滑过渡 */
}

.input-field:focus {
    border-color: #409eff;
    /* 聚焦时改变边框颜色 */
}

.captcha-input {
    flex-grow: 1;
    /* 输入框扩展以填满剩余空间 */
    margin-right: 10px;
    /* 与验证码图片之间保持间距 */
}

.captcha-img {
    height: 40px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    padding: 2px;
    transition: all 0.3s ease;
}

.captcha-img:hover {
    box-shadow: 0 2px 12px 0 rgba(64, 158, 255, 0.2);
    cursor: pointer;
}

.button-container {
    display: flex;
    justify-content: center;
    gap: 10px;
    margin-top: 10px;
    /* 调整与输入框的距离 */
}

.submit-btn,
.reset-btn {
    width: auto;
    /* 让按钮宽度自适应内容 */
    padding: 10px 20px;
    transition: all 0.3s ease;
}

.link-container {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 20px;
}

/* 确保链接占据剩余空间但不超出容器宽度 */
.link-container .el-link {
    flex-grow: 1;
    text-align: left;
    padding-right: 10px;
    /* 确保链接之间有适当间距 */
}

.link-container .el-link:last-child {
    text-align: right;
    padding-left: 10px;
    /* 确保链接之间有适当间距 */
}
</style>