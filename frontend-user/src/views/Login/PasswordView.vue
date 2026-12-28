<template>
    <div class="reset-container">
        <div class="content-wrapper">
            <div class="image-container content-block">
                <img src="@/assets/images/info/Password.png" alt="Forgot Password Image" class="forgot-image">
            </div>

            <div class="form-container content-block">
                <img src="@/assets/images/logo/max.jpg" alt="Logo"
                    style="height: 150px;width: 250px; margin-right: 15px;margin-bottom: 15px;" />
                <el-card class="box-card">
                    <template #header>
                        <div class="clearfix">
                            <span>重置密码</span>
                        </div>
                    </template>
                    <el-form :model="resetForm" status-icon :rules="rules" ref="resetFormRef" label-width="100px"
                        @submit.prevent>
                        <el-form-item label="社区账号" prop="chat_number">
                            <el-input v-model="resetForm.chat_number" placeholder="请输入社区账号"
                                class="input-field"></el-input>
                        </el-form-item>

                        <el-form-item label="新密码" prop="password">
                            <el-input v-model="resetForm.password" type="password" placeholder="8-20位，包含字母和数字"
                                show-password class="input-field"></el-input>
                        </el-form-item>

                        <el-form-item label="确认密码" prop="confirmPassword">
                            <el-input v-model="resetForm.confirmPassword" type="password" placeholder="请再次输入新密码"
                                show-password class="input-field"></el-input>
                        </el-form-item>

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
import { reactive, ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import axios from '@/services/axios'

const router = useRouter();
const resetFormRef = ref(null);

const resetForm = reactive({
    chat_number: '',
    password: '',
    confirmPassword: '',
    resetToken: ''
});

onMounted(() => {
    try {
        const ctx = JSON.parse(sessionStorage.getItem('passwordResetCtx') || 'null');
        if (ctx && ctx.resetToken) {
            resetForm.chat_number = ctx.chatNumber || '';
            resetForm.resetToken = ctx.resetToken;
        } else {
            ElMessage.warning('请先通过邮箱验证码验证身份');
            router.replace('/user/reset');
        }
    } catch {
        router.replace('/user/reset');
    }
});

// 密码复杂度验证
const validatePassword = (rule, value, callback) => {
    const regex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,20}$/;
    if (!value) {
        callback(new Error('请输入密码'));
    } else if (!regex.test(value)) {
        callback(new Error('密码必须包含字母和数字，长度8-20位'));
    } else {
        callback();
    }
};

// 确认密码验证
const validateConfirmPassword = (rule, value, callback) => {
    if (value !== resetForm.password) {
        callback(new Error('两次输入的密码不一致'));
    } else {
        callback();
    }
};

const rules = reactive({
    chat_number: [
        { required: true, message: '请输入社区账号', trigger: 'blur' },
        { min: 3, max: 20, message: '长度在3到20个字符', trigger: 'blur' }
    ],
    password: [
        { required: true, validator: validatePassword, trigger: 'blur' }
    ],
    confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' }
    ]
});

const submitResetForm = async () => {
    try {
        await resetFormRef.value.validate();

        const response = await axios.post('/reset-password', {
            chatNumber: resetForm.chat_number,
            passwordHash: resetForm.password,
            resetToken: resetForm.resetToken,
        });

        if (response.code === 1) {
            sessionStorage.removeItem('passwordResetCtx');
            ElMessage.success('密码重置成功');
            router.push('/user/login');
        } else {
            ElMessage.error(response.msg || '密码重置失败');
        }
    } catch (error) {
        const msg = error.response?.data?.message || '请求失败，请稍后重试';
        ElMessage.error(msg);
    }
};

const resetFormFields = () => {
    resetFormRef.value.resetFields();
};

const handleBackToLogin = () => {
    router.push('/user/login');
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

.captcha-refresh-btn {
    padding: 0;
    margin-left: -10px;
}

.captcha-img {
    height: 40px;
    cursor: pointer;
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