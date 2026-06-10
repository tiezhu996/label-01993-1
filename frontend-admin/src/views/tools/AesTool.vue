<template>
  <div class="tool-page">
    <h2 class="page-title">AES 加解密</h2>
    <p class="page-desc">AES 对称加密与解密（CBC 模式，PKCS5Padding），密钥通过 SHA-256 派生以保证强度一致。</p>

    <div class="page-card">
      <div class="tool-section">
        <div class="section-label">输入文本</div>
        <el-input v-model="inputText" type="textarea" :rows="5" placeholder="请输入明文或密文..." />
      </div>

      <div class="tool-section">
        <div class="section-label">密钥</div>
        <el-input v-model="secretKey" placeholder="请输入密钥（任意长度，将通过 SHA-256 派生为 16 字节）" show-password />
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="process('ENCRYPT')">加密</el-button>
        <el-button type="primary" :loading="loading" @click="process('DECRYPT')">解密</el-button>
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
import { aesProcess } from '@/api/tools'

export default {
  name: 'AesTool',
  data() {
    return { inputText: '', secretKey: '', result: '', loading: false }
  },
  methods: {
    async process(action) {
      if (!this.inputText.trim()) { this.$message.warning('请输入文本'); return }
      if (!this.secretKey.trim()) { this.$message.warning('请输入密钥'); return }
      this.loading = true
      try {
        const res = await aesProcess({ text: this.inputText, key: this.secretKey, action })
        this.result = res.data.result
      } catch (e) { /* handled */ }
      this.loading = false
    },
    clear() { this.inputText = ''; this.result = '' },
    copy() { navigator.clipboard.writeText(this.result).then(() => this.$message.success('已复制')) }
  }
}
</script>
