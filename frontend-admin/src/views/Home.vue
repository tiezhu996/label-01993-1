<template>
  <div class="home-page">
    <div class="welcome-banner page-card">
      <h1>欢迎使用在线工具箱</h1>
      <p>为开发者和日常使用提供的实用在线工具集合</p>
    </div>

    <div v-for="category in categories" :key="category.id" class="category-section">
      <h3 class="category-title">
        <i :class="category.icon"></i>
        {{ category.name }}
      </h3>
      <div class="tool-grid">
        <div v-for="tool in category.tools" :key="tool.id" class="tool-card page-card" @click="$router.push(tool.routePath)">
          <div class="tool-icon"><i :class="tool.icon"></i></div>
          <div class="tool-info">
            <h4>{{ tool.name }}</h4>
            <p>{{ tool.description }}</p>
          </div>
        </div>
      </div>
    </div>

    <div v-if="loading" class="loading-area">
      <i class="el-icon-loading"></i> 加载中...
    </div>
  </div>
</template>

<script>
import { getToolsWithCategories } from '@/api/tools'

export default {
  name: 'Home',
  data() {
    return { categories: [], loading: false }
  },
  async created() {
    this.loading = true
    try {
      const res = await getToolsWithCategories()
      this.categories = res.data || []
    } catch (e) { /* handled */ }
    this.loading = false
  }
}
</script>

<style scoped>
.welcome-banner { text-align: center; padding: 40px 24px; margin-bottom: 32px; background: linear-gradient(135deg, #F8F5F2 0%, #EDE8E3 100%); }
.welcome-banner h1 { font-size: 24px; color: var(--text-primary); margin-bottom: 8px; }
.welcome-banner p { color: var(--text-secondary); font-size: 14px; }
.category-section { margin-bottom: 32px; }
.category-title { font-size: 16px; color: var(--text-primary); margin-bottom: 16px; display: flex; align-items: center; gap: 8px; }
.category-title i { color: var(--color-primary); }
.tool-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.tool-card { display: flex; align-items: center; gap: 16px; padding: 20px; cursor: pointer; transition: box-shadow 0.2s, transform 0.2s; }
.tool-card:hover { box-shadow: var(--shadow-hover); transform: translateY(-2px); }
.tool-icon { width: 48px; height: 48px; border-radius: 12px; background: var(--bg-main); display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.tool-icon i { font-size: 22px; color: var(--color-primary); }
.tool-info h4 { font-size: 15px; color: var(--text-primary); margin-bottom: 4px; }
.tool-info p { font-size: 12px; color: var(--text-secondary); line-height: 1.4; }
.loading-area { text-align: center; padding: 40px; color: var(--text-secondary); }
</style>
