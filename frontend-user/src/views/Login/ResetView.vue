<template>
  <AuthShell title="找回密码">
    <el-form
      ref="resetFormRef"
      :model="resetForm"
      :rules="rules"
      label-position="top"
      @submit.prevent
    >
      <el-form-item label="社区账号" prop="chat_number">
        <el-input v-model="resetForm.chat_number" size="large" placeholder="请输入您的社区账号" />
      </el-form-item>

      <el-form-item label="绑定邮箱" prop="email">
        <el-input v-model="resetForm.email" size="large" placeholder="请输入注册或绑定的邮箱" />
      </el-form-item>

      <el-form-item label="邮箱验证码" prop="captcha">
        <div class="code-row">
          <el-input
            v-model="resetForm.captcha"
            size="large"
            maxlength="6"
            placeholder="请输入 6 位数字验证码"
            @keyup.enter="submitResetForm"
          />
          <el-button
            size="large"
            class="send-code-btn"
            :loading="sendingCode"
            :disabled="isCountdown || sendingCode"
            @click="sendVerificationCode"
          >
            {{ countdownText }}
          </el-button>
        </div>
      </el-form-item>

      <el-button type="primary" size="large" class="submit-full-btn" @click="submitResetForm">
        下一步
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
import { reactive, ref, computed, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import AuthShell from '@/components/common/AuthShell.vue'
import { verifyEmailChatNumber, sendCode, verifyCode } from '@/api/auth'

const router = useRouter()
const resetFormRef = ref(null)

const resetForm = reactive({
  chat_number: '',
  email: '',
  captcha: ''
})

const countdown = ref(0)
const isCountdown = ref(false)
const sendingCode = ref(false)
let timer = null

const countdownText = computed(() =>
  isCountdown.value ? `${String(countdown.value).padStart(2, '0')}s 后重发` : '获取验证码'
)

const rules = reactive({
  chat_number: [
    { required: true, message: '请输入社区账号', trigger: 'blur' },
    { min: 3, max: 20, message: '长度为 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入绑定邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为 6 位数字', trigger: 'blur' }
  ]
})

const startCountdown = (seconds) => {
  isCountdown.value = true
  countdown.value = seconds
  timer = setInterval(() => {
    if (countdown.value <= 1) {
      clearInterval(timer)
      isCountdown.value = false
    } else {
      countdown.value--
    }
  }, 1000)
}

const sendVerificationCode = async () => {
  if (sendingCode.value || isCountdown.value) return
  if (!resetForm.chat_number.trim() || !resetForm.email.trim()) {
    return ElMessage.warning('请先填写社区账号和绑定邮箱')
  }
  sendingCode.value = true
  try {
    const valid = await verifyEmailChatNumber({
      account: resetForm.email.trim(),
      chatNumber: resetForm.chat_number.trim()
    })
    if (valid.code !== 1) {
      ElMessage.error(valid.msg || '账号与邮箱不匹配')
      return
    }
    const sendRes = await sendCode({
      account: resetForm.email.trim(),
      type: 'email',
      kind: 'RESET_PASSWORD'
    })
    if (sendRes.code !== 1) {
      ElMessage.error(sendRes.msg || '发送验证码失败')
      return
    }
    startCountdown(60)
    ElMessage.success('验证码已发送，请查收邮箱')
  } catch (error) {
    if (!error?.isAxiosError && error?.message !== 'NOT_LOGIN') {
      ElMessage.error('发送验证码失败')
    }
  } finally {
    sendingCode.value = false
  }
}

const submitResetForm = async () => {
  try {
    await resetFormRef.value.validate()
    const res = await verifyCode({
      account: resetForm.email.trim(),
      code: resetForm.captcha.trim()
    })
    if (res.code === 1 && res.data?.resetToken) {
      sessionStorage.setItem(
        'passwordResetCtx',
        JSON.stringify({
          chatNumber: res.data.chatNumber || resetForm.chat_number.trim(),
          resetToken: res.data.resetToken
        })
      )
      ElMessage.success('身份核验通过，请设置新密码')
      router.push('/user/reset-password')
    } else {
      ElMessage.error(res.msg || '验证码错误或已过期')
    }
  } catch {
    // ignore validation errors
  }
}

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.code-row {
  width: 100%;
  display: flex;
  gap: 10px;
}

.send-code-btn {
  flex-shrink: 0;
  min-width: 112px;
}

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
