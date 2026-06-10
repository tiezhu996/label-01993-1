<template>
  <div>
    <h2 class="page-title" style="margin-bottom: 24px;">仪表盘</h2>

    <div class="stats-row">
      <div class="stat-card page-card">
        <div class="stat-icon" style="background: #FFF2E8;">
          <i class="el-icon-user" style="color: #FF7A45;"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ dashboard.totalUsers || 0 }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
      <div class="stat-card page-card">
        <div class="stat-icon" style="background: #F0F5FF;">
          <i class="el-icon-data-analysis" style="color: #B99E8D;"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ dashboard.totalUsage || 0 }}</div>
          <div class="stat-label">使用总次数</div>
        </div>
      </div>
    </div>

    <div class="page-card" style="margin-top: 24px;">
      <h3 style="margin-bottom: 16px; font-size: 16px;">工具使用排行</h3>
      <el-table :data="dashboard.toolStats || []" stripe style="width: 100%">
        <el-table-column prop="tool_code" label="工具代码" />
        <el-table-column prop="count" label="使用次数" />
      </el-table>
    </div>

    <div class="page-card" style="margin-top: 24px;">
      <h3 style="margin-bottom: 16px; font-size: 16px;">近 7 天使用趋势</h3>
      <el-table :data="dashboard.recentTrend || []" stripe style="width: 100%">
        <el-table-column prop="date" label="日期" />
        <el-table-column prop="count" label="使用次数" />
      </el-table>
    </div>
  </div>
</template>

<script>
import { getDashboard } from '@/api/admin'

export default {
  name: 'Dashboard',
  data() {
    return { dashboard: {} }
  },
  async created() {
    try {
      const res = await getDashboard()
      this.dashboard = res.data || {}
    } catch (e) { /* handled */ }
  }
}
</script>

<style scoped>
.stats-row { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 16px; }
.stat-card { display: flex; align-items: center; gap: 16px; padding: 24px; }
.stat-icon { width: 56px; height: 56px; border-radius: 12px; display: flex; align-items: center; justify-content: center; }
.stat-icon i { font-size: 24px; }
.stat-value { font-size: 28px; font-weight: 600; color: var(--text-primary); }
.stat-label { font-size: 13px; color: var(--text-secondary); margin-top: 4px; }
</style>
