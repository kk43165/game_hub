<template>
  <div class="auth-page">
    <div class="auth-container">
      <div class="auth-card">
        <div class="auth-header">
          <div class="auth-logo">🎮</div>
          <h1>GameHub</h1>
          <p>创建你的游戏账号</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-width="0" class="auth-form">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名（3-20位）" prefix-icon="User" size="large" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码（至少6位）" prefix-icon="Lock" size="large" show-password />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" prefix-icon="Lock" size="large" show-password />
          </el-form-item>
          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="邮箱（选填）" prefix-icon="Message" size="large" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="auth-btn" @click="handleRegister">注册</el-button>
          </el-form-item>
        </el-form>

        <div class="auth-footer">
          已有账号？<router-link to="/login">立即登录</router-link>
        </div>
      </div>

      <div class="auth-decor">
        <div class="decor-circle c1"></div>
        <div class="decor-circle c2"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '', confirmPassword: '', email: '' })

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) callback(new Error('两次密码不一致'))
  else callback()
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }, { min: 3, max: 20, message: '用户名 3-20 位', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码至少 6 位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }]
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.register({ username: form.username, password: form.password, email: form.email })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch {} finally { loading.value = false }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-base);
  position: relative;
  overflow: hidden;
}
.auth-container { position: relative; z-index: 1; }
.auth-card {
  width: 420px;
  padding: 40px;
  background: var(--bg-surface);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-subtle);
  box-shadow: var(--shadow-lg), var(--shadow-glow);
}
.auth-header { text-align: center; margin-bottom: 28px; }
.auth-logo { font-size: 48px; margin-bottom: 12px; }
.auth-header h1 {
  font-size: 28px;
  font-weight: 800;
  background: linear-gradient(135deg, var(--color-primary-light), var(--color-accent));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 6px;
}
.auth-header p { color: var(--text-muted); font-size: 14px; }
.auth-btn { width: 100%; height: 44px; font-size: 16px; font-weight: 600; border-radius: var(--radius-md) !important; }
.auth-footer { text-align: center; margin-top: 16px; color: var(--text-muted); font-size: 14px; }
.auth-footer a { color: var(--color-primary-light); font-weight: 500; }

.auth-decor { position: fixed; inset: 0; pointer-events: none; z-index: 0; }
.decor-circle { position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.12; }
.c1 { width: 400px; height: 400px; background: var(--color-accent); top: -120px; left: -100px; }
.c2 { width: 350px; height: 350px; background: var(--color-primary); bottom: -100px; right: -80px; }
</style>
