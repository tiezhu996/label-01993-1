<template>
  <div class="tool-page">
    <h2 class="page-title">英文大小写转换</h2>
    <p class="page-desc">支持多种转换格式：全大写、全小写、首字母大写、驼峰命名、下划线命名、短横线命名、大小写互换。</p>

    <div class="page-card">
      <div class="tool-section">
        <div class="section-label">输入文本</div>
        <el-input v-model="inputText" type="textarea" :rows="5" placeholder="请输入要转换的文本..." />
      </div>

      <div class="tool-section">
        <div class="section-label">转换类型</div>
        <el-radio-group v-model="convertType">
          <el-radio-button label="UPPER">全大写</el-radio-button>
          <el-radio-button label="LOWER">全小写</el-radio-button>
          <el-radio-button label="CAPITALIZE">首字母大写</el-radio-button>
          <el-radio-button label="CAMEL">驼峰命名</el-radio-button>
          <el-radio-button label="SNAKE">下划线命名</el-radio-button>
          <el-radio-button label="KEBAB">短横线命名</el-radio-button>
          <el-radio-button label="SWAP">大小写互换</el-radio-button>
        </el-radio-group>
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" @click="convert">转换</el-button>
        <el-button @click="clear">清空</el-button>
        <el-button v-if="result" @click="copy">复制结果</el-button>
      </div>

      <div v-if="result" class="tool-section">
        <div class="section-label">转换结果</div>
        <div class="result-area">{{ result }}</div>
      </div>
    </div>
  </div>
</template>

<script>
import { caseConvert } from '@/api/tools'

export default {
  name: 'CaseConvert',
  data() {
    return { inputText: '', convertType: 'UPPER', result: '', loading: false }
  },
  methods: {
    async convert() {
      if (!this.inputText.trim()) { this.$message.warning('请输入文本'); return }
      this.loading = true
      try {
        const res = await caseConvert({ text: this.inputText, type: this.convertType })
        this.result = res.data.result
      } catch (e) { /* handled */ }
      this.loading = false
    },
    clear() { this.inputText = ''; this.result = '' },
    copy() { navigator.clipboard.writeText(this.result).then(() => this.$message.success('已复制')) }
  }
}
</script>
