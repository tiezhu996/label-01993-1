<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="logo">
        <i class="el-icon-s-platform"></i>
        <span>在线工具箱</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :router="true"
        background-color="#FFFFFF"
        text-color="#3D3D3D"
        active-text-color="#B99E8D"
      >
        <el-menu-item index="/home">
          <i class="el-icon-s-home"></i>
          <span slot="title">首页</span>
        </el-menu-item>

        <el-submenu index="text-tools">
          <template slot="title">
            <i class="el-icon-edit-outline"></i>
            <span>文本工具</span>
          </template>
          <el-menu-item index="/tools/case-convert">大小写转换</el-menu-item>
          <el-menu-item index="/tools/base64">Base64 编解码</el-menu-item>
          <el-menu-item index="/tools/url-encode">URL 编解码</el-menu-item>
          <el-menu-item index="/tools/hash">哈希生成器</el-menu-item>
          <el-menu-item index="/tools/regex-tester">正则测试</el-menu-item>
        </el-submenu>

        <el-submenu index="file-tools">
          <template slot="title">
            <i class="el-icon-document"></i>
            <span>文件转换</span>
          </template>
          <el-menu-item index="/tools/word-to-pdf">Word 转 PDF</el-menu-item>
        </el-submenu>

        <el-submenu index="crypto-tools">
          <template slot="title">
            <i class="el-icon-lock"></i>
            <span>加解密工具</span>
          </template>
          <el-menu-item index="/tools/aes">AES 加解密</el-menu-item>
          <el-menu-item index="/tools/des">DES 加解密</el-menu-item>
          <el-menu-item index="/tools/md5">MD5 摘要</el-menu-item>
        </el-submenu>
      </el-menu>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <div class="breadcrumb-area">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </header>
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Layout'
}
</script>

<style scoped>
.layout { display: flex; min-height: 100vh; }
.sidebar { width: var(--sidebar-width); background: var(--bg-card); border-right: 1px solid var(--border-color); position: fixed; top: 0; left: 0; bottom: 0; overflow-y: auto; z-index: 100; }
.logo { height: 56px; display: flex; align-items: center; justify-content: center; gap: 8px; font-size: 16px; font-weight: 600; color: var(--color-primary); border-bottom: 1px solid var(--border-color); }
.logo i { font-size: 22px; }
.main-area { margin-left: var(--sidebar-width); flex: 1; display: flex; flex-direction: column; }
.topbar { height: 56px; background: var(--bg-card); border-bottom: 1px solid var(--border-color); display: flex; align-items: center; padding: 0 24px; position: sticky; top: 0; z-index: 50; }
.content { padding: 24px; flex: 1; }
</style>
