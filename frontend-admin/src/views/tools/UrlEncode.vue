<template>
  <div class="tool-page">
    <h2 class="page-title">URL 编解码</h2>
    <p class="page-desc">对 URL 字符串进行编码或解码，确保安全传输。</p>

    <div class="page-card">
      <div class="tool-section">
        <div class="section-label">输入文本</div>
        <el-input v-model="inputText" type="textarea" :rows="5" placeholder="请输入 URL 或文本..." />
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="process('ENCODE')">编码</el-button>
        <el-button type="primary" :loading="loading" @click="process('DECODE')">解码</el-button>
        <el-button @click="clear">清空</el-button>
        <el-button v-if="result" @click="copy">复制结果</el-button>
      </div>

      <div v-if="result" class="tool-section">
        <div class="section-label">结果</div>
        <div class="result-area">{{ result }}</div>
      </div>
    </div>
  </div>
</template>

<script>
import { urlEncode } from '@/api/tools'

export default {
  name: 'UrlEncode',
  data() {
    return { inputText: '', result: '', loading: false }
  },
  methods: {
    async process(action) {
      if (!this.inputText.trim()) { this.$message.warning('请输入文本'); return }
      this.loading = true
      try {
        const res = await urlEncode({ text: this.inputText, action })
        this.result = res.data.result
      } catch (e) { /* handled */ }
      this.loading = false
    },
    clear() { this.inputText = ''; this.result = '' },
    copy() { navigator.clipboard.writeText(this.result).then(() => this.$message.success('已复制')) }
  }
}
</script>
