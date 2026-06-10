<template>
  <div class="tool-page">
    <h2 class="page-title">MD5 摘要</h2>
    <p class="page-desc">根据输入文本生成 MD5 消息摘要。</p>

    <div class="page-card">
      <div class="tool-section">
        <div class="section-label">输入文本</div>
        <el-input v-model="inputText" type="textarea" :rows="5" placeholder="请输入文本..." />
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="generate">生成 MD5</el-button>
        <el-button @click="clear">清空</el-button>
        <el-button v-if="result" @click="copy">复制结果</el-button>
      </div>

      <div v-if="result" class="tool-section">
        <div class="section-label">MD5 哈希值（32位小写）</div>
        <div class="result-area">{{ result }}</div>
      </div>
    </div>
  </div>
</template>

<script>
import { md5Digest } from '@/api/tools'

export default {
  name: 'Md5Tool',
  data() {
    return { inputText: '', result: '', loading: false }
  },
  methods: {
    async generate() {
      if (!this.inputText.trim()) { this.$message.warning('请输入文本'); return }
      this.loading = true
      try {
        const res = await md5Digest({ text: this.inputText })
        this.result = res.data.result
      } catch (e) { /* handled */ }
      this.loading = false
    },
    clear() { this.inputText = ''; this.result = '' },
    copy() { navigator.clipboard.writeText(this.result).then(() => this.$message.success('已复制')) }
  }
}
</script>
