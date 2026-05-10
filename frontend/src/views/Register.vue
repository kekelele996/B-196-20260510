<template>
  <div class="register-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="title">加入我们</span>
          <p class="subtitle">创建您的图书借阅账户</p>
        </div>
      </template>
      <el-form :model="form" label-width="0" size="large">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User"></el-input>
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.nickname" placeholder="昵称" :prefix-icon="Postcard"></el-input>
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password></el-input>
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" :prefix-icon="Lock" show-password></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegister" :loading="loading" style="width: 100%">注册</el-button>
        </el-form-item>
        <div class="links">
          <router-link to="/login">已有账号？去登录</router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Postcard } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const router = useRouter()
const loading = ref(false)
const form = reactive({
    username: '',
    password: '',
    confirmPassword: '',
    nickname: ''
})

const handleRegister = async () => {
    if (!form.username || !form.password || !form.confirmPassword) {
        ElMessage.warning('请填写完整信息')
        return
    }
    if (form.password !== form.confirmPassword) {
        ElMessage.error('两次密码输入不一致')
        return
    }
    loading.value = true
    try {
        await authStore.register(form)
        ElMessage.success('注册成功，请登录')
        router.push('/login')
    } catch (e) {
        // error handled
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #2c3e50 0%, #3498db 100%);
  position: relative;
}

.box-card {
  width: 400px;
  position: relative;
  z-index: 1;
  background-color: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.card-header {
  text-align: center;
}

.title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.subtitle {
  margin-top: 8px;
  font-size: 14px;
  color: #666;
}

.links {
  text-align: center;
  font-size: 14px;
}

.links a {
  color: #409EFF;
  text-decoration: none;
}
</style>
