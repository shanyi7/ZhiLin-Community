<template>
    <div class="reset-container">
        <div class="content-wrapper">
            <div class="image-container content-block">
                <img src="@/assets/images/info/Reset Password.png" alt="Forgot Password Image" class="forgot-image">
            </div>
            <div class="form-container content-block">
                <img src="@/assets/images/logo/max.jpg" alt="Logo"
                    style="height: 150px;width: 250px; margin-right: 15px;margin-bottom: 15px;" />
                <el-card class="box-card">
                    <template #header>
                        <div class="clearfix">
                            <span>找回密码</span>
                        </div>
                    </template>
                    <el-form :model="resetForm" status-icon :rules="rules" ref="resetFormRef" label-width="100px"
                        @submit.prevent>
                        <el-form-item label="社区账号" prop="chat_number">
                            <el-input v-model="resetForm.chat_number" placeholder="请输入社区账号"
                                class="input-field"></el-input>
                        </el-form-item>
                        <el-form-item label="注册邮箱" prop="email">
                            <el-input v-model="resetForm.email" placeholder="请输入注册时使用的邮箱"
                                class="input-field"></el-input>
                        </el-form-item>
                        <el-form-item label="验证码" prop="captcha">
                            <div class="captcha-wrapper">
                                <el-input v-model="resetForm.captcha" placeholder="请输入对应验证码"
                                    @keyup.enter="submitResetForm" />
                                <el-button type="primary" :icon="Promotion" :disabled="isCountdown"
                                    @click="sendVerificationCode" class="captcha-btn">
                                    {{ countdownText }}
                                </el-button>
                            </div>
                        </el-form-item>
                        <!-- 按钮居中对齐 -->
                        <el-form-item class="button-container">
                            <el-button type="primary" @click="submitResetForm" class="submit-btn">提交</el-button>
                            <el-button @click="resetFormFields" class="reset-btn">重置</el-button>
                        </el-form-item>
                        <el-form-item class="link-container">
                            <el-link type="primary" @click="handleBackToLogin">返回登录</el-link>
                        </el-form-item>
                    </el-form>
                </el-card>
            </div>
        </div>
    </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import axios from '@/services/axios'
import { Promotion } from '@element-plus/icons-vue'

const router = useRouter();
const resetFormRef = ref(null);

const resetForm = reactive({
    chat_number: '',
    email: '',
    captcha: ''
});
const countdown = ref(0);
const isCountdown = ref(false);
const countdownText = computed(() => {
    return isCountdown.value
        ? `${String(countdown.value).padStart(2, '0')}秒后重发`
        : '获取'
});
const rules = reactive({
    chat_number: [
        { required: true, message: '请输入社区账号', trigger: 'blur' },
        { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
    ],
    email: [
        { required: true, message: '请输入注册邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
    ],
    captcha: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
    ]
});
// 发送验证码方法
const sendVerificationCode = async () => {
    try {
        // 先校验邮箱和账号
        const valid = await axios.post('/verify-email-chatNumber', {
            account: resetForm.email,
            chatNumber: resetForm.chat_number,
        })
        if (valid.code !== 1) {
            ElMessage.error(valid.msg)
            return
        }
        const response = await axios.post('/send-code', {
            account: resetForm.email,
            type: 'email',
            kind: 'RESET_PASSWORD'
        })
        console.log(response.data)
        // 启动倒计时
        startCountdown(60)
        ElMessage.success('验证码已发送至邮箱')
    } catch (error) {
        ElMessage.error(error.response?.data?.message || '发送失败')
    }
}

// 倒计时逻辑
const startCountdown = (seconds) => {
    isCountdown.value = true
    countdown.value = seconds
    const timer = setInterval(() => {
        if (countdown.value <= 0) {
            clearInterval(timer)
            isCountdown.value = false
        } else {
            countdown.value--
        }
    }, 1000)
}
const submitResetForm = async () => {
    try {
        await resetFormRef.value.validate()

        // 调用验证接口
        const res = await axios.post('/verify-code', {
            account: resetForm.email,
            code: resetForm.captcha
        })

        if (res.code === 1 && res.data?.resetToken) {
            sessionStorage.setItem('passwordResetCtx', JSON.stringify({
                chatNumber: res.data.chatNumber || resetForm.chat_number,
                resetToken: res.data.resetToken
            }))
            ElMessage.success('验证成功，请谨慎修改您的密码！')
            router.push('/user/reset-password')
        } else {
            ElMessage.error(res.msg || '验证码错误或已过期')
        }
    } catch (error) {
        ElMessage.error('验证码错误或已过期')
    }
}
const resetFormFields = () => {
    resetFormRef.value.resetFields();
};

const handleBackToLogin = () => {
    router.push({ path: '/user/login' });
};
</script>

<style scoped>
.reset-container {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
    background-color: #f0f2f5;
}

.content-wrapper {
    display: grid;
    grid-template-columns: 1fr 1fr;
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
    color: #2C3E50;
    letter-spacing: 2px;
    margin-bottom: 20px;
    text-align: left;
}

.forgot-image {
    width: 400px;
    height: 400px;
}

.el-form-item {
    margin-bottom: 24px;
}

.input-field {
    width: 90%;
    height: 40px;
    padding: 0px;
    font-size: 16px;
    border-radius: 5px;
    border: 1px solid #dcdfe6;
    transition: border-color 0.3s ease;
}

.input-field:focus {
    border-color: #409eff;
}

.captcha-input {
    flex-grow: 1;
    margin-right: 10px;
}

.captcha-wrapper {
    display: flex;
    gap: 1rem;

    :deep(.el-input) {
        flex: 1;
    }
}

.captcha-btn {
    width: 95px;
    transition: all 0.3s ease;

    /* 正常状态 */
    &:not(.is-disabled) {
        background: linear-gradient(135deg, #409eff 0%, #2979ff 100%);
        border: none;
        box-shadow: 0 2px 6px rgba(64, 158, 255, 0.2);

        &:hover {
            transform: translateY(-1px);
            box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
        }

        &:active {
            transform: translateY(0);
            box-shadow: 0 1px 3px rgba(64, 158, 255, 0.2);
        }
    }

    /* 禁用状态 */
    &.is-disabled {
        background: linear-gradient(135deg, #f0f0f0 0%, #e0e0e0 100%) !important;
        color: #a0a0a0 !important;
        border-color: #e0e0e0 !important;
        cursor: not-allowed;
    }
}

.button-container {
    display: flex;
    justify-content: center;
    gap: 10px;
    margin-top: 10px;
}

.submit-btn,
.reset-btn {
    width: auto;
    padding: 10px 20px;
    transition: all 0.3s ease;
}

.link-container {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 20px;
}
</style>