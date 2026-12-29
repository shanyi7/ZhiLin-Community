<template>
  <AuthShell title="创建账号" caption="分享趣事 · 找到同频">
    <el-form
      ref="registerFormRef"
      :model="registerForm"
      :rules="rules"
      label-position="top"
      @submit.prevent
    >
      <el-form-item label="社区昵称（选填）" prop="nickname">
        <el-input
          v-model="registerForm.nickname"
          size="large"
          maxlength="20"
          placeholder="起个好听的名字，不填将自动生成"
        />
      </el-form-item>

      <el-form-item label="手机号" prop="phone_number">
        <el-input v-model="registerForm.phone_number" size="large" placeholder="请输入 11 位手机号" />
      </el-form-item>

      <el-form-item label="电子邮箱" prop="email">
        <el-input v-model="registerForm.email" size="large" placeholder="用于找回密码与安全通知" />
      </el-form-item>

      <el-form-item label="登录密码" prop="password">
        <el-input
          v-model="registerForm.password"
          size="large"
          type="password"
          show-password
          placeholder="8-20 位，需包含字母和数字，支持符号"
        />
      </el-form-item>

      <el-form-item label="确认密码" prop="checkPassword">
        <el-input
          v-model="registerForm.checkPassword"
          size="large"
          type="password"
          show-password
          placeholder="请再次输入密码"
          @keyup.enter="submitForm"
        />
      </el-form-item>

      <el-button
        type="primary"
        size="large"
        class="submit-full-btn"
        :loading="submitting"
        @click="submitForm"
      >
        {{ submitting ? '正在创建账号...' : '完成注册' }}
      </el-button>

      <div class="auth-links">
        <span>已有社区账号？</span>
        <router-link to="/user/login" class="text-link primary">立即登录</router-link>
      </div>
    </el-form>
  </AuthShell>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AuthShell from '@/components/common/AuthShell.vue'
import { checkPhone, checkEmail, register } from '@/api/auth'

const router = useRouter()
const registerFormRef = ref(null)
const submitting = ref(false)

const registerForm = reactive({
  nickname: '',
  phone_number: '',
  email: '',
  password: '',
  checkPassword: ''
})

const validatePhone = async (_rule, value, callback) => {
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!value) return callback(new Error('请输入手机号'))
  if (!phoneRegex.test(value)) return callback(new Error('请输入有效的 11 位手机号'))
  try {
    const res = await checkPhone(value)
    if (res.code !== 1) return callback(new Error(res.msg || '该手机号已被注册'))
    callback()
  } catch {
    callback(new Error('验证服务暂不可用'))
  }
}

const validateEmail = async (_rule, value, callback) => {
  const emailRegex = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/
  if (!value) return callback(new Error('请输入邮箱'))
  if (!emailRegex.test(value.trim())) return callback(new Error('请输入正确的邮箱格式'))
  try {
    const res = await checkEmail(value.trim())
    if (res.code !== 1) return callback(new Error(res.msg || '该邮箱已被注册'))
    callback()
  } catch {
    callback(new Error('验证服务暂不可用'))
  }
}

const validatePass = (_rule, value, callback) => {
  const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[\S]{8,20}$/
  if (!value) return callback(new Error('请输入密码'))
  if (!passwordRegex.test(value)) {
    return callback(new Error('密码需为 8-20 位且同时包含字母和数字（不支持空格）'))
  }
  if (registerForm.checkPassword) {
    registerFormRef.value.validateField('checkPassword')
  }
  callback()
}

const validatePass2 = (_rule, value, callback) => {
  if (!value) return callback(new Error('请再次输入密码'))
  if (value !== registerForm.password) return callback(new Error('两次输入的密码不一致'))
  callback()
}

const rules = reactive({
  nickname: [{ max: 20, message: '昵称最多 20 个字符', trigger: 'blur' }],
  phone_number: [{ required: true, validator: validatePhone, trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] },
    { validator: validateEmail, trigger: 'blur' }
  ],
  password: [{ required: true, validator: validatePass, trigger: 'blur' }],
  checkPassword: [{ required: true, validator: validatePass2, trigger: 'blur' }]
})

const submitForm = async () => {
  if (submitting.value) return
  try {
    await registerFormRef.value.validate()
    submitting.value = true
    const res = await register({
      nickname: registerForm.nickname.trim() || undefined,
      phoneNumber: registerForm.phone_number,
      email: registerForm.email,
      password: registerForm.password
    })
    if (res.code === 1) {
      const chatNumber = res.data?.chatNumber || ''
      try {
        if (chatNumber) {
          await ElMessageBox.alert(
            `您的专属社区账号为：${chatNumber}（也可使用手机号或邮箱登录），请妥善保存以便找回密码。`,
            '账号创建成功',
            { confirmButtonText: '去登录', type: 'success' }
          )
        } else {
          ElMessage.success('注册成功，请登录')
        }
      } catch {
        // 用户按 Esc 或点击右上角关闭后依然跳转登录页
      } finally {
        router.push({
          path: '/user/login',
          query: { account: registerForm.phone_number }
        })
      }
    } else {
      ElMessage.error(res.msg || '注册失败')
    }
  } catch {
    // ignore validation errors
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.submit-full-btn {
  width: 100%;
  margin-top: 6px;
}

.auth-links {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: var(--zl-text-muted);
}

.text-link.primary {
  margin-left: 6px;
  color: var(--zl-primary);
  font-weight: 600;
  text-decoration: none;
}

.text-link.primary:hover {
  text-decoration: underline;
}
</style>
