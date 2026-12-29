<template>
  <div class="help-panel">
    <section class="help-block">
      <h3>知趣社区交流公约</h3>
      <ul class="guide-list">
        <li>真诚分享日常趣事、校园见闻、摄影光影与独立思考，尊重不同观点。</li>
        <li>评论区理性友善讨论，拒绝人身攻击、刷屏广告与不实信息。</li>
        <li>发布图文时请保护个人与他人的隐私信息，不公开敏感证件或联系方式。</li>
      </ul>
    </section>

    <section class="help-block with-rule">
      <h3>常见问题</h3>
      <div class="faq-list">
        <div class="faq-item">
          <div class="faq-q">忘记社区账号如何登录？</div>
          <div class="faq-a">登录页支持使用注册手机号、绑定邮箱或社区账号任意一种方式登录；进入个人主页可随时查看并复制您的社区账号。</div>
        </div>
        <div class="faq-item">
          <div class="faq-q">如何快速发布或筛选感兴趣的话题？</div>
          <div class="faq-a">在广场顶部可按关键词搜索动态，或点击左侧「热门圈子」与发帖框的快捷 `#话题` 标签一键过滤与标记。</div>
        </div>
        <div class="faq-item">
          <div class="faq-q">遇到不当内容如何处理？</div>
          <div class="faq-a">点击每条动态或评论右上角的「更多 → 举报」即可反馈，管理员将在后台及时核查处理。</div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
</script>

<style scoped>
.help-panel {
  padding: 8px 0 12px;
}

.help-block h3 {
  margin: 0 0 12px;
  font-size: 15.5px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.help-block.with-rule {
  margin-top: 24px;
  padding-top: 22px;
  border-top: 1px solid var(--zl-border);
}

.guide-list {
  margin: 0;
  padding-left: 18px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 14px;
  line-height: 1.75;
  color: var(--zl-text-secondary);
}

.faq-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.faq-q {
  font-size: 14px;
  font-weight: 700;
  color: var(--zl-text-primary);
  margin-bottom: 4px;
}

.faq-a {
  font-size: 13.5px;
  line-height: 1.75;
  color: var(--zl-text-secondary);
}
</style>
