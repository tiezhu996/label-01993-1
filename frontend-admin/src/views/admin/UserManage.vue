<template>
  <div>
    <h2 class="page-title" style="margin-bottom: 24px;">用户管理</h2>

    <div class="page-card">
      <div style="margin-bottom: 16px; display: flex; gap: 12px;">
        <el-input v-model="keyword" placeholder="搜索用户名或昵称" style="width: 300px;" clearable @clear="loadUsers" />
        <el-button type="primary" @click="loadUsers">搜索</el-button>
      </div>

      <el-table :data="users" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="role" label="角色" width="100">
          <template slot-scope="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'warning' : 'info'" size="small">
              {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '已禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="120">
          <template slot-scope="{ row }">
            <el-button type="text" size="small" @click="toggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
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
import { getUsers, updateUserStatus } from '@/api/admin'

export default {
  name: 'UserManage',
  data() {
    return { users: [], page: 1, size: 10, total: 0, keyword: '', loading: false }
  },
  created() { this.loadUsers() },
  methods: {
    async loadUsers() {
      this.loading = true
      try {
        const res = await getUsers({ page: this.page, size: this.size, keyword: this.keyword })
        this.users = res.data.records || []
        this.total = res.data.total || 0
      } catch (e) { /* handled */ }
      this.loading = false
    },
    handlePageChange(page) { this.page = page; this.loadUsers() },
    async toggleStatus(row) {
      const newStatus = row.status === 1 ? 0 : 1
      try {
        await updateUserStatus(row.id, newStatus)
        this.$message.success('状态已更新')
        this.loadUsers()
      } catch (e) { /* handled */ }
    }
  }
}
</script>
