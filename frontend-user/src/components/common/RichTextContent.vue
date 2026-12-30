<template>
  <component :is="tag" class="zhiqu-rich-text">
    <template v-for="token in tokens" :key="token.key">
      <img
        v-if="token.type === 'emoji'"
        :src="token.emoji.src"
        :alt="token.emoji.code"
        :title="token.emoji.name"
        class="zhiqu-inline-emoji"
        :style="emojiStyle"
        draggable="false"
      />
      <template v-else>{{ token.value }}</template>
    </template>
  </component>
</template>

<script setup>
import { computed } from 'vue'
import { parseRichTextTokens } from '@/constants/emojis'

const props = defineProps({
  text: { type: String, default: '' },
  emojiSize: { type: Number, default: 21 },
  tag: { type: String, default: 'span' }
})

const tokens = computed(() => parseRichTextTokens(props.text))

const emojiStyle = computed(() => ({
  width: `${props.emojiSize}px`,
  height: `${props.emojiSize}px`
}))
</script>

<style scoped>
.zhiqu-rich-text {
  white-space: inherit;
  word-break: inherit;
}

.zhiqu-inline-emoji {
  display: inline-block;
  vertical-align: -0.24em;
  margin: 0 1.5px;
  object-fit: contain;
  user-select: none;
}
</style>
