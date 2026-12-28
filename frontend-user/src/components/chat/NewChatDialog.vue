<template>
  <el-dialog
    :model-value="visible"
    title="发起新私信"
    width="400px"
    @update:model-value="$emit('update:visible', $event)"
  >
    <el-form label-position="top" @submit.prevent>
      <el-form-item label="对方社区账号">
        <el-input
          v-model="account"
          placeholder="请输入对方的社区账号（如 100001）"
          clearable
          @keyup.enter="submit"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="$emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="loading" @click="submit">开始对话</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  visible: { type: Boolean, default: false },
  loading: { type: Boolean, default: false }
})

const emit = defineEmits(['update:visible', 'confirm'])
const account = ref('')

watch(
  () => props.visible,
  (open) => {
    if (!open) account.value = ''
  }
)

const submit = () => {
  emit('confirm', account.value.trim())
}
</script>
