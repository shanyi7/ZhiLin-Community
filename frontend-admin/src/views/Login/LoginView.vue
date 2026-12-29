<template>
  <div class="admin-login-page">
    <div class="login-split">
      <!-- 左侧：晴空玻璃幕墙摄影 + 悬浮品牌徽章 -->
      <section class="visual-half">
        <img :src="adminHeroImg" alt="知趣管理控制台" class="visual-img" />
        <div class="visual-brand-pill">
          <BrandMark class="admin-login-brand" />
          <span class="brand-sub">CONSOLE</span>
        </div>
      </section>

      <section class="form-half">
        <div class="form-wrap">
          <h1>管理员登录</h1>
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="rules"
            label-position="top"
            @submit.prevent
          >
            <el-form-item label="管理员账号" prop="account">
              <el-input
                v-model="loginForm.account"
                size="large"
                placeholder="请输入管理员账号"
                @keyup.enter="toLogin"
              />
            </el-form-item>

            <el-form-item label="密码" prop="password">
              <el-input
                v-model="loginForm.password"
                size="large"
                type="password"
                show-password
                placeholder="请输入密码"
                @keyup.enter="toLogin"
              />
            </el-form-item>

            <el-button
              type="primary"
              size="large"
              class="submit-btn"
              :loading="loading"
              @click="toLogin"
            >
              进入控制台
            </el-button>
          </el-form>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminLogin } from '@/api/admin'
import { useAdminAuthStore } from '@/stores/auth'
import BrandMark from '@/components/BrandMark.vue'
import adminHeroImg from '@/assets/image/editorial/admin-hero.jpg'

const router = useRouter()
const authStore = useAdminAuthStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({ account: '', password: '' })

const rules = reactive({
  account: [
    { required: true, message: '请输入管理员账号', trigger: 'blur' },
    { min: 3, max: 32, message: '长度在 3 到 32 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 64, message: '长度在 6 到 64 个字符', trigger: 'blur' }
  ]
})

const toLogin = async () => {
  try {
    await loginFormRef.value.validate()
    loading.value = true
    const res = await adminLogin({
      account: loginForm.account.trim(),
      password: loginForm.password
    })
    if (res.code === 1) {
      authStore.setAuth(res.data.token, res.data.userInfo)
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } else {
      ElMessage.error(res.msg || '账号或密码错误')
    }
  } catch {
    // ignore validation errors
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-login-page {
  min-height: 100vh;
  background: #ffffff;
}

.login-split {
  width: 100%;
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.06fr 1fr;
}

.visual-half {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #eaf4ff;
}

.visual-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.visual-brand-pill {
  position: absolute;
  top: 28px;
  left: 32px;
  z-index: 2;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  padding: 7px 14px 7px 8px;
  border-radius: 8px;
  box-shadow: 0 4px 14px rgba(15, 23, 42, 0.08);
}

.admin-login-brand :deep(.brand-unified) {
  height: 36px;
}

.brand-sub {
  font-family: var(--zl-font-latin);
  font-size: 9.5px;
  font-weight: 800;
  letter-spacing: 0.16em;
  color: var(--zl-text-secondary);
  background: var(--zl-bg-subtle);
  padding: 3px 7px;
  border-radius: 4px;
}

.form-half {
  padding: 48px 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ffffff;
}

.form-wrap {
  width: 100%;
  max-width: 348px;
}

.form-wrap h1 {
  margin: 0 0 28px;
  font-size: 26px;
  font-weight: 800;
  color: var(--zl-text-primary);
}

.submit-btn {
  width: 100%;
  margin-top: 8px;
  font-weight: 700;
}

@media (max-width: 820px) {
  .login-split {
    grid-template-columns: 1fr;
  }

  .visual-half {
    display: none;
  }

  .form-half {
    padding: 40px 24px;
  }
}
</style>
