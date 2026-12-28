<template>
  <div class="register-container">
    <!-- 内容包装器 -->
    <div class="content-wrapper">
      <!-- 左侧图片 -->
      <div class="image-container content-block">
        <img src="@/assets/images/info/Facebook Ad.png" alt="Register Image" class="register-image">
      </div>
      <!-- 右侧注册表单 -->
      <div class="form-container content-block">
        <img src="@/assets/images/logo/max.jpg" alt="Logo"
          style="height: 150px;width: 250px; margin-right: 15px;margin-bottom: 15px;" />
        <el-card class="box-card">
          <template #header>
            <div class="clearfix">
              <span>注册账号</span>
            </div>
          </template>
          <el-form :model="registerForm" status-icon :rules="rules" ref="registerFormRef" label-width="100px"
            class="demo-ruleForm">
            <el-form-item label="手机号" prop="phone_number">
              <el-input v-model="registerForm.phone_number" placeholder="请输入手机号" class="input-field"></el-input>
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="registerForm.email" placeholder="请输入邮箱号" class="input-field"></el-input>
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input type="password" v-model="registerForm.password" autocomplete="off" show-password
                placeholder="请输入密码" class="input-field"></el-input>
            </el-form-item>
            <el-form-item label="确认密码" prop="checkPassword">
              <el-input type="password" v-model="registerForm.checkPassword" autocomplete="off" show-password
                placeholder="注意前后密码须与一致" class="input-field"></el-input>
            </el-form-item>
            <el-form-item>
              <el-form-item class="button-container">
                <el-button type="primary" @click="submitForm" :disabled="state.submitting" class="submit-btn"> {{
                  state.submitting
                    ? '注册中...' : '注册' }}</el-button>
                <el-button @click="resetForm" class="reset-btn">重置</el-button>
              </el-form-item>
            </el-form-item>
            <el-form-item class="link-container">
              <el-link type="primary" @click="handleBackToLogin">已有账号？立即登录</el-link>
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
const registerFormRef = ref(null);

// 表单数据
const registerForm = reactive({
  phone_number: '',
  email: '',
  password: '',
  checkPassword: ''
});
const state = reactive({
  submitting: false
});
// 验证规则
// 手机号验证规则
const validatePhone = async (rule, value, callback) => {
  const phoneRegex = /^1[3-9]\d{9}$/;
  if (!value) {
    return callback(new Error('请输入手机号'));
  }
  if (!Number.isInteger(+value)) {
    callback(new Error('手机号必须是数字'));
  } else if (!phoneRegex.test(value)) {
    callback(new Error('请输入有效的手机号'));
  } else {
    try {
      const res = await axios.post('/user/check-phone', { phoneNumber: value });
      if (res.msg === "手机号已被注册") {
        callback(new Error('该手机号已被注册'));
      } else {
        callback();
      }
    } catch (error) {
      callback(new Error('验证服务不可用'));
    }
  }
};
const validateEmail = async (rule, value, callback) => {
  if (!value) return callback(new Error('请输入邮箱'));

  try {
    const res = await axios.post('/user/check-email', { email: value });
    if (res.msg === "邮箱已被注册") {
      callback(new Error('该邮箱已被注册'));
    } else {
      callback();
    }
  } catch (error) {
    callback(new Error('验证服务不可用'));
  }
};
const validatePass = (rule, value, callback) => {
  const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,}$/;

  if (!value) {
    callback(new Error('请输入密码'));
  } else if (value.length < 8) {
    callback(new Error('密码长度不能小于8位'));
  } else if (!passwordRegex.test(value)) {
    callback(new Error('密码必须包含字母和数字'));
  } else {
    if (registerForm.checkPassword !== '') {
      registerFormRef.value.validateField('checkPassword');
    }
    callback();
  }
};

const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'));
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致!'));
  } else {
    callback();
  }
};

const rules = reactive({
  phone_number: [
    { required: true, validator: validatePhone, trigger: 'blur' },
    { len: 11, message: '手机号长度必须为11位', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] },
    { validator: validateEmail, trigger: 'blur' }
  ],
  password: [
    { required: true, validator: validatePass, trigger: 'blur' }
  ],
  checkPassword: [
    { required: true, validator: validatePass2, trigger: 'blur' }
  ]
});

// 提交表单
const submitForm = () => {
  if (state.submitting) return;
  registerFormRef.value.validate(async (valid) => {
    if (!valid) return;
    state.submitting = true;
    try {
      const res = await axios.post('/user/register', {
        phoneNumber: registerForm.phone_number,
        email: registerForm.email,
        password: registerForm.password
      });

      if (res.code === 1) {
        ElMessage.success('注册成功，请登录');
        router.push('/user/login');
      } else {
        ElMessage.error(res.data.message || '注册失败');
      }
    } catch (error) {
      const msg = error.res?.data?.message || '网络错误，请稍后重试';
      ElMessage.error(msg);
    }
    finally {
      state.submitting = false;
    }
  });
};

// 重置表单
const resetForm = () => {
  registerFormRef.value.resetFields();
};

// 返回登录页面
const handleBackToLogin = () => {
  router.push({ path: '/user/login' });
};
</script>

<style scoped>
/* 引入艺术字体 */
.register-container {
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

.register-title {
  font-family: 'Great Vibes', cursive;
  font-size: 3em;
  color: #2C3E50;
  letter-spacing: 2px;
  margin-bottom: 20px;
  text-align: left;
}

.register-image {
  width: 400px;
  height: 400px;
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
  justify-content: flex-start;
  align-items: center;
  margin-top: 20px;
}
</style>