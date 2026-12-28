<template>
  <div class="security-panel">
    <div class="security-section">
      <div class="section-head">
        <h3>修改登录密码</h3>
        <p>定期更新密码有助于保障账号安全；修改成功后需要重新登录。</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="security-form"
        @submit.prevent
      >
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input
            v-model="form.oldPassword"
            type="password"
            show-password
            placeholder="请输入当前登录密码"
          />
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="form.newPassword"
            type="password"
            show-password
            placeholder="8-20 位，需同时包含字母和数字"
          />
        </el-form-item>

        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入新密码"
          />
        </el-form-item>

        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          保存新密码
        </el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { useNotifyStore } from '@/stores/notify'

const router = useRouter()
const userStore = useUserStore()
const notifyStore = useNotifyStore()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateNewPass = (_rule, value, callback) => {
  const regex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d\W_]{8,20}$/
  if (!value) return callback(new Error('请输入新密码'))
  if (!regex.test(value)) return callback(new Error('新密码需为 8-20 位且同时包含字母和数字'))
  if (value === form.oldPassword) return callback(new Error('新密码不能与当前密码相同'))
  callback()
}

const validateConfirm = (_rule, value, callback) => {
  if (!value) return callback(new Error('请确认新密码'))
  if (value !== form.newPassword) return callback(new Error('两次输入的新密码不一致'))
  callback()
}

const rules = reactive({
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [{ required: true, validator: validateNewPass, trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
})

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    const res = await changePassword({
      oldPassword: form.oldPassword,
      newPassword: form.newPassword
    })
    if (res.code === 1) {
      ElMessage.success(res.msg || '密码修改成功，请重新登录')
      userStore.resetUser()
      notifyStore.reset()
      router.push('/user/login')
    } else {
      ElMessage.error(res.msg || '修改密码失败')
    }
  } catch {
    // ignore validation errors
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.security-panel {
  padding: 8px 0 16px;
}

.section-head {
  margin-bottom: 20px;
}

.section-head h3 {
  margin: 0 0 6px;
  font-size: 16px;
  font-weight: 600;
  color: var(--zl-text-primary);
}

.section-head p {
  margin: 0;
  font-size: 13px;
  color: var(--zl-text-secondary);
}

.security-form {
  max-width: 420px;
}
</style>
