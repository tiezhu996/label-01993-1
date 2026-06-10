<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <i class="el-icon-s-platform"></i>
        <h2>在线工具箱</h2>
        <p>登录您的账号</p>
      </div>
      <el-form ref="loginForm" :model="form" :rules="rules" @submit.native.prevent="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" prefix-icon="el-icon-user" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" prefix-icon="el-icon-lock" placeholder="请输入密码" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%" native-type="submit">登 录</el-button>
        </el-form-item>
      </el-form>
      <div class="login-footer">
        还没有账号？
        <el-button type="text" @click="showRegister = true">立即注册</el-button>
      </div>
    </div>

    <el-dialog title="注册账号" :visible.sync="showRegister" width="400px" :close-on-click-modal="false" append-to-body>
      <el-form ref="regForm" :model="regForm" :rules="regRules">
        <el-form-item prop="username">
          <el-input v-model="regForm.username" prefix-icon="el-icon-user" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="regForm.password" prefix-icon="el-icon-lock" placeholder="请输入密码" type="password" show-password />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input v-model="regForm.nickname" prefix-icon="el-icon-postcard" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item prop="email">
          <el-input v-model="regForm.email" prefix-icon="el-icon-message" placeholder="请输入邮箱" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" :loading="regLoading" @click="handleRegister">注册</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { register } from '@/api/auth'

export default {
  name: 'Login',
  data() {
    return {
      form: { username: '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false,
      showRegister: false,
      regForm: { username: '', password: '', nickname: '', email: '' },
      regRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度为 3-20 个字符', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 32, message: '长度为 6-32 个字符', trigger: 'blur' }],
        nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
      },
      regLoading: false
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(async valid => {
        if (!valid) return
        this.loading = true
        try {
          await this.$store.dispatch('user/login', this.form)
          this.$message.success('登录成功')
          this.$router.push('/home')
        } catch (e) { /* handled by interceptor */ }
        this.loading = false
      })
    },
    handleRegister() {
      this.$refs.regForm.validate(async valid => {
        if (!valid) return
        this.regLoading = true
        try {
          await register(this.regForm)
          this.$message.success('注册成功，请登录')
          this.showRegister = false
          this.form.username = this.regForm.username
        } catch (e) { /* handled by interceptor */ }
        this.regLoading = false
      })
    }
  }
}
</script>

<style scoped>
.login-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: var(--bg-main); }
.login-card { width: 380px; background: var(--bg-card); border-radius: var(--radius); padding: 40px 32px; box-shadow: var(--shadow-card); border: 1px solid var(--border-color); }
.login-header { text-align: center; margin-bottom: 32px; }
.login-header i { font-size: 40px; color: var(--color-primary); }
.login-header h2 { margin: 12px 0 4px; font-size: 22px; color: var(--text-primary); }
.login-header p { color: var(--text-secondary); font-size: 13px; }
.login-footer { text-align: center; font-size: 13px; color: var(--text-secondary); }
</style>
