<template>
  <AuthShell title="欢迎回来">
    <el-form
      ref="loginFormRef"
      :model="loginForm"
      :rules="rules"
      label-position="top"
      @submit.prevent
    >
      <el-form-item label="账号" prop="account">
        <el-input
          v-model="loginForm.account"
          size="large"
          placeholder="请输入社区账号 / 手机号 / 邮箱"
          @keyup.enter="submitForm"
        />
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="loginForm.password"
          size="large"
          type="password"
          show-password
          autocomplete="current-password"
          placeholder="请输入密码"
          @keyup.enter="submitForm"
        />
      </el-form-item>

      <el-form-item label="图形验证码" prop="captcha">
        <div class="captcha-row">
          <el-input
            v-model="loginForm.captcha"
            size="large"
            placeholder="请输入 4 位验证码"
            maxlength="4"
            @keyup.enter="submitForm"
          />
          <img
            :src="captchaUrl"
            alt="点击刷新验证码"
            title="点击刷新验证码"
            class="captcha-img"
            @click="refreshCaptcha"
          />
        </div>
      </el-form-item>

      <el-button
        type="primary"
        size="large"
        class="submit-full-btn"
        :loading="loading"
        @click="submitForm"
      >
        立即登录
      </el-button>

      <div class="auth-links">
        <router-link to="/user/reset" class="text-link">忘记密码？</router-link>
        <router-link to="/user/register" class="text-link primary">注册新账号</router-link>
      </div>
    </el-form>
  </AuthShell>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '@/components/common/AuthShell.vue'
import { login, updatePresence } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { clearFestivalSessionFlags } from '@/config/festival'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  account: typeof route.query.account === 'string' ? route.query.account : '',
  password: '',
  captcha: ''
})

const rules = reactive({
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度为 6 到 64 个字符', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 4, max: 4, message: '验证码应为 4 位字符', trigger: 'blur' }
  ]
})

const apiPrefix = process.env.VUE_APP_API_PREFIX || '/api'
const captchaUrl = ref(`${apiPrefix}/captcha?_t=${Date.now()}`)
const refreshCaptcha = () => {
  captchaUrl.value = `${apiPrefix}/captcha?_t=${Date.now()}`
  loginForm.captcha = ''
}

const submitForm = async () => {
  try {
    await loginFormRef.value.validate()
    loading.value = true

    const res = await login({
      account: loginForm.account.trim(),
      password: loginForm.password,
      captcha: loginForm.captcha.trim()
    })

    if (res.code === 1) {
      clearFestivalSessionFlags()
      userStore.setAuth(res.data.token, res.data.userInfo)
      try {
        await updatePresence(res.data.userInfo.userId, true)
      } catch {
        // 在线状态上报失败不阻断登录
      }
      ElMessage.success('登录成功')
      const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
      const safeTarget = redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : '/hub'
      router.push(safeTarget)
    } else {
      ElMessage.error(res.msg || '账号或密码错误')
      refreshCaptcha()
    }
  } catch {
    // 校验错误不重复弹窗
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.captcha-row {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
}

.captcha-img {
  height: 40px;
  border: 1px solid var(--zl-border);
  border-radius: var(--zl-radius-sm);
  cursor: pointer;
  flex-shrink: 0;
  transition: border-color 0.15s;
}

.captcha-img:hover {
  border-color: var(--zl-primary);
}

.submit-full-btn {
  width: 100%;
  margin-top: 6px;
  font-weight: 500;
}

.auth-links {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 18px;
  font-size: 13px;
}

.text-link {
  color: var(--zl-text-secondary);
  text-decoration: none;
}

.text-link:hover {
  color: var(--zl-primary);
}

.text-link.primary {
  color: var(--zl-primary);
  font-weight: 600;
}
</style>
