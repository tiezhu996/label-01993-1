<template>
  <div class="tool-page">
    <h2 class="page-title">Word 转 PDF</h2>
    <p class="page-desc">将 Word 文档（.docx）转换为 PDF 格式。</p>

    <div class="page-card">
      <div class="tool-section" style="margin-bottom: 16px;">
        <el-alert type="info" :closable="false" show-icon>
          <template slot="title">
            没有测试文件？<a :href="sampleUrl" style="color: var(--color-primary); text-decoration: underline; margin-left: 4px;">点击下载示例 .docx 文件</a>
          </template>
        </el-alert>
      </div>

      <div class="tool-section">
        <div class="section-label">上传 Word 文件</div>
        <el-upload
          ref="upload"
          :auto-upload="false"
          :limit="1"
          :on-change="handleFileChange"
          :on-remove="handleFileRemove"
          accept=".docx"
          drag
        >
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <div class="el-upload__tip" slot="tip">仅支持 .docx 文件，最大 50MB</div>
        </el-upload>
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="loading" :disabled="!selectedFile" @click="convert">
          开始转换
        </el-button>
      </div>

      <div v-if="downloadUrl" class="tool-section">
        <div class="section-label">下载</div>
        <div class="result-area">
          <el-button type="primary" icon="el-icon-download" @click="download">
            下载 PDF 文件
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { wordToPdf, getDownloadUrl } from '@/api/tools'

export default {
  name: 'WordToPdf',
  data() {
    const base = process.env.VUE_APP_API_BASE || '/api'
    return { selectedFile: null, loading: false, downloadUrl: '', sampleUrl: base + '/tools/file/sample-docx' }
  },
  methods: {
    handleFileChange(file) { this.selectedFile = file.raw; this.downloadUrl = '' },
    handleFileRemove() { this.selectedFile = null; this.downloadUrl = '' },
    async convert() {
      if (!this.selectedFile) return
      this.loading = true
      try {
        const res = await wordToPdf(this.selectedFile)
        this.downloadUrl = getDownloadUrl(res.data.fileId)
        this.$message.success('转换成功')
      } catch (e) { /* handled */ }
      this.loading = false
    },
    download() { window.open(this.downloadUrl, '_blank') }
  }
}
</script>
