<template>
  <div class="login-container">
    <el-card class="login-card">
      <h2 class="login-title">需求信息管理系统</h2>
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-width="0" size="medium">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="el-icon-user">
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock"
            show-password @keyup.enter.native="handleLogin">
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading" style="width: 100%">登 录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { login } from '@/api/login'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false
    }
  },
  created() {
    // 如果已登录，跳转到需求管理
    const userInfo = localStorage.getItem('user_info')
    if (userInfo) {
      this.$router.push('/requirement')
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginFormRef.validate(valid => {
        if (valid) {
          this.loading = true
          login(this.loginForm).then(res => {
            if (res.code === 200) {
              // 保存用户信息到localStorage
              const userInfo = {
                id: res.data.id,
                username: res.data.username,
                realName: res.data.realName,
                role: res.data.role
              }
              localStorage.setItem('user_info', JSON.stringify(userInfo))
              this.$message.success('登录成功')
              this.$router.push('/requirement')
            }
          }).finally(() => {
            this.loading = false
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
  padding: 20px;
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
  font-size: 24px;
}
</style>
