<template>
  <div>
    <h2 class="page-title" style="margin-bottom: 24px;">使用日志</h2>

    <div class="page-card">
      <div style="margin-bottom: 16px; display: flex; gap: 12px;">
        <el-select v-model="toolCode" placeholder="按工具筛选" clearable @change="loadLogs" style="width: 200px;">
          <el-option label="全部" value="" />
          <el-option label="大小写转换" value="CASE_CONVERT" />
          <el-option label="Base64" value="BASE64" />
          <el-option label="URL 编解码" value="URL_ENCODE" />
          <el-option label="哈希生成" value="HASH" />
          <el-option label="Word 转 PDF" value="WORD_TO_PDF" />
          <el-option label="AES" value="AES" />
          <el-option label="DES" value="DES" />
          <el-option label="MD5" value="MD5" />
        </el-select>
      </div>

      <el-table :data="logs" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="toolCode" label="工具" width="140" />
        <el-table-column prop="inputSummary" label="输入摘要" show-overflow-tooltip />
        <el-table-column prop="resultStatus" label="状态" width="100">
          <template slot-scope="{ row }">
            <el-tag :type="row.resultStatus === 1 ? 'success' : 'danger'" size="small">
              {{ row.resultStatus === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ipAddress" label="IP 地址" width="140" />
        <el-table-column prop="createdAt" label="时间" width="180" />
      </el-table>

      <el-pagination
        style="margin-top: 16px; text-align: right;"
        :current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script>
import { getUsageLogs } from '@/api/admin'

export default {
  name: 'UsageLogs',
  data() {
    return { logs: [], page: 1, size: 10, total: 0, toolCode: '', loading: false }
  },
  created() { this.loadLogs() },
  methods: {
    async loadLogs() {
      this.loading = true
      try {
        const res = await getUsageLogs({ page: this.page, size: this.size, toolCode: this.toolCode })
        this.logs = res.data.records || []
        this.total = res.data.total || 0
      } catch (e) { /* handled */ }
      this.loading = false
    },
    handlePageChange(page) { this.page = page; this.loadLogs() }
  }
}
</script>
