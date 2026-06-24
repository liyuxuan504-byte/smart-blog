<template>
  <div class="auth-wrap">
    <div class="auth-card">
      <div class="auth-brand">
        <span class="brand-icon">📝</span>
        <h2>智能博客</h2>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" class="auth-input" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password class="auth-input" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" class="auth-btn" native-type="submit" @click.prevent="handleLogin">
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <p class="switch-text">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { login } from '../api/auth'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const v = await formRef.value.validate().catch(() => false)
  if (!v) return
  loading.value = true
  try { const r = await login(form); userStore.setAuth(r.data); ElMessage.success('欢迎回来'); router.push('/articles') }
  finally { loading.value = false }
}
</script>

<style scoped>
.auth-wrap {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 70vh;
}
.auth-card {
  width: 400px;
  padding: 40px;
  background: var(--bg-card);
  border-radius: 16px;
  border: 1px solid var(--border);
  box-shadow: var(--shadow-lg);
}
.auth-brand {
  text-align: center;
  margin-bottom: 32px;
}
.brand-icon { font-size: 36px; }
.auth-brand h2 { font-size: 22px; font-weight: 700; margin-top: 8px; color: var(--text); }
.auth-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px var(--border);
}
.auth-input :deep(.el-input__wrapper:hover) { box-shadow: 0 0 0 1px var(--text-muted); }
.auth-input :deep(.el-input__wrapper.is-focus) { box-shadow: 0 0 0 1px var(--primary); }
.auth-btn {
  width: 100%;
  border-radius: 10px !important;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  background: var(--primary) !important;
  border-color: var(--primary) !important;
}
.auth-btn:hover { background: var(--primary-dark) !important; }
.switch-text { text-align: center; font-size: 14px; color: var(--text-muted); }
.switch-text a { color: var(--primary); font-weight: 500; }
</style>
