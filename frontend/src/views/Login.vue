<template>
  <div class="login-container">
    <div class="login-content">
      <div class="login-header">
        <h1 class="system-title">图书借阅管理系统</h1>
        <p class="system-subtitle">Book Borrowing Management System</p>
      </div>
      <el-card class="login-card">
        <template #header>
          <div class="card-header">
            <span>欢迎登录</span>
          </div>
        </template>
        <el-form :model="form" @keyup.enter="handleLogin" size="large">
          <el-form-item>
            <el-input 
              v-model="form.username" 
              placeholder="请输入用户名" 
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item>
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="请输入密码" 
              :prefix-icon="Lock" 
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin">
              登 录
            </el-button>
          </el-form-item>
          <div class="form-footer">
            <router-link to="/register">注册新账号</router-link>
          </div>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const router = useRouter()
const loading = ref(false)

const form = reactive({
    username: '',
    password: ''
})

const handleLogin = async () => {
    if (!form.username || !form.password) {
        ElMessage.warning('请输入用户名和密码')
        return
    }
    loading.value = true
    try {
        await authStore.login({ username: form.username, password: form.password })
        ElMessage.success('登录成功')
        router.push('/')
    } catch (e) {
        // Error handled by interceptor
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  width: 100vw;
  background: linear-gradient(135deg, #2c3e50 0%, #3498db 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.05'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
}

.login-content {
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 30px;
}

.login-header {
  text-align: center;
  color: white;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.system-title {
  font-size: 32px;
  margin: 0;
  font-weight: 600;
  letter-spacing: 2px;
}

.system-subtitle {
  font-size: 14px;
  margin: 10px 0 0;
  opacity: 0.8;
  font-weight: 300;
}

.login-card {
  width: 400px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: none;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.card-header {
  text-align: center;
  font-size: 18px;
  font-weight: 500;
  color: #333;
}

.login-btn {
  width: 100%;
  padding: 20px 0;
  font-size: 16px;
  letter-spacing: 4px;
  background: linear-gradient(90deg, #3498db, #2980b9);
  border: none;
  transition: all 0.3s;
}

.login-btn:hover {
  background: linear-gradient(90deg, #2980b9, #3498db);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
}

.form-footer {
  text-align: center;
  margin-top: -10px;
}

.form-footer a {
  color: #666;
  font-size: 14px;
  text-decoration: none;
  transition: color 0.3s;
}

.form-footer a:hover {
  color: #3498db;
}

/* Element Plus Override */
:deep(.el-input__wrapper) {
  padding: 8px 15px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  transition: all 0.3s;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c0c4cc inset;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #3498db inset !important;
}
</style>
