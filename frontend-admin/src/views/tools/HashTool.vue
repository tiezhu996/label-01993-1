<template>
  <div class="tool-page">
    <h2 class="page-title">哈希生成器</h2>
    <p class="page-desc">使用 MD5、SHA-1、SHA-256 或 SHA-512 算法生成哈希值。</p>

    <div class="page-card">
      <div class="tool-section">
        <div class="section-label">输入文本</div>
        <el-input v-model="inputText" type="textarea" :rows="5" placeholder="请输入要计算哈希的文本..." />
      </div>

      <div class="tool-section">
        <div class="section-label">算法</div>
        <el-radio-group v-model="algorithm">
          <el-radio-button label="MD5">MD5</el-radio-button>
          <el-radio-button label="SHA1">SHA-1</el-radio-button>
          <el-radio-button label="SHA256">SHA-256</el-radio-button>
          <el-radio-button label="SHA512">SHA-512</el-radio-button>
        </el-radio-group>
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="generate">生成哈希</el-button>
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
import { hashGenerate } from '@/api/tools'

export default {
  name: 'HashTool',
  data() {
    return { inputText: '', algorithm: 'MD5', result: '', loading: false }
  },
  methods: {
    async generate() {
      if (!this.inputText.trim()) { this.$message.warning('请输入文本'); return }
      this.loading = true
      try {
        const res = await hashGenerate({ text: this.inputText, algorithm: this.algorithm })
        this.result = res.data.result
      } catch (e) { /* handled */ }
      this.loading = false
    },
    clear() { this.inputText = ''; this.result = '' },
    copy() { navigator.clipboard.writeText(this.result).then(() => this.$message.success('已复制')) }
  }
}
</script>
