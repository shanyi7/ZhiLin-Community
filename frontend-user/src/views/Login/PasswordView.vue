<template>
  <AuthShell title="设置新密码">
    <el-form
      ref="resetFormRef"
      :model="resetForm"
      :rules="rules"
      label-position="top"
      @submit.prevent
    >
      <el-form-item label="社区账号" prop="chat_number">
        <el-input v-model="resetForm.chat_number" size="large" disabled />
      </el-form-item>

      <el-form-item label="新密码" prop="password">
        <el-input
          v-model="resetForm.password"
          size="large"
          type="password"
          show-password
          placeholder="8-20 位，包含字母和数字"
        />
      </el-form-item>

      <el-form-item label="确认新密码" prop="confirmPassword">
        <el-input
          v-model="resetForm.confirmPassword"
          size="large"
          type="password"
          show-password
          placeholder="请再次输入新密码"
          @keyup.enter="submitResetForm"
        />
      </el-form-item>

      <el-button
        type="primary"
        size="large"
        class="submit-full-btn"
        :loading="submitting"
        @click="submitResetForm"
      >
        确认重置密码
      </el-button>

      <div class="auth-links">
        <router-link to="/user/login" class="text-link">
          <ArrowLeft :size="14" :stroke-width="2" />
          <span>返回登录</span>
        </router-link>
      </div>
    </el-form>
  </AuthShell>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import AuthShell from '@/components/common/AuthShell.vue'
import { resetPassword } from '@/api/auth'

const router = useRouter()
const resetFormRef = ref(null)
const submitting = ref(false)

const resetForm = reactive({
  chat_number: '',
  password: '',
  confirmPassword: '',
  resetToken: ''
})

onMounted(() => {
  try {
    const ctx = JSON.parse(sessionStorage.getItem('passwordResetCtx') || 'null')
    if (ctx && ctx.resetToken) {
      resetForm.chat_number = ctx.chatNumber || ''
      resetForm.resetToken = ctx.resetToken
    } else {
      ElMessage.warning('请先通过邮箱验证码完成身份核验')
      router.replace('/user/reset')
    }
  } catch {
    router.replace('/user/reset')
  }
})

const validatePassword = (_rule, value, callback) => {
  const regex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d\W_]{8,20}$/
  if (!value) return callback(new Error('请输入新密码'))
  if (!regex.test(value)) return callback(new Error('密码需为 8-20 位且同时包含字母和数字'))
  callback()
}

const validateConfirmPassword = (_rule, value, callback) => {
  if (value !== resetForm.password) return callback(new Error('两次输入的密码不一致'))
  callback()
}

const rules = reactive({
  password: [{ required: true, validator: validatePassword, trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
})

const submitResetForm = async () => {
  try {
    await resetFormRef.value.validate()
    submitting.value = true
    const res = await resetPassword({
      chatNumber: resetForm.chat_number,
      passwordHash: resetForm.password,
      resetToken: resetForm.resetToken
    })
    if (res.code === 1) {
      sessionStorage.removeItem('passwordResetCtx')
      ElMessage.success('密码重置成功，请重新登录')
      router.push('/user/login')
    } else {
      ElMessage.error(res.msg || '密码重置失败')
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
}

.text-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--zl-text-secondary);
  text-decoration: none;
}

.text-link:hover {
  color: var(--zl-primary);
}
</style>
