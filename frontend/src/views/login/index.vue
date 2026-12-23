<template>
  <div class="login-page">
    <div class="orb orb-a"></div>
    <div class="orb orb-b"></div>
    <div class="grid-bg"></div>

    <div class="login-shell">
      <section class="brand">
        <div class="brand-top">
          <div class="brand-logo">
            <el-icon><Cpu /></el-icon>
          </div>
          <div>
            <h1>设备管理系统</h1>
            <p class="en">DEVICE MANAGEMENT SYSTEM</p>
          </div>
        </div>

        <div class="brand-slogan">
          <h2>让每一台设备<br />都有迹可循</h2>
          <p>学院 · 专业 · 班级 三级组织，机房 / 教室 / 宿舍 统一台账，AI 助手随时回答设备问题。</p>
        </div>

        <div class="feature-list">
          <div class="feature">
            <el-icon><Grid /></el-icon>
            <div>
              <strong>三级权限体系</strong>
              <span>模块 / 目录 / 按钮，权限精确到每个操作</span>
            </div>
          </div>
          <div class="feature">
            <el-icon><DataAnalysis /></el-icon>
            <div>
              <strong>可视化设备看板</strong>
              <span>ECharts 实时呈现设备状态与分布</span>
            </div>
          </div>
          <div class="feature">
            <el-icon><MagicStick /></el-icon>
            <div>
              <strong>AI 设备助手</strong>
              <span>DeepSeek 驱动，随时咨询设备情况</span>
            </div>
          </div>
        </div>

        <div class="brand-foot">
          <span>Spring Boot 4.1</span>
          <span>Spring AI 2.0</span>
          <span>Vue 3</span>
          <span>MySQL 8</span>
        </div>
      </section>

      <section class="form-panel">
        <div class="form-head">
          <h2>欢迎回来</h2>
          <p>请使用账号登录设备管理平台</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="登录账号" clearable>
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="登录密码" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-button class="login-btn" type="primary" :loading="loading" @click="submit">
            {{ loading ? '正在登录...' : '登 录' }}
          </el-button>
        </el-form>

        <div class="demo-box">
          <div class="demo-title">
            <span>体验账号</span>
            <em>密码均为 123456</em>
          </div>
          <div class="demo-list">
            <button v-for="item in demoAccounts" :key="item.username" class="demo-item" @click="quickLogin(item)">
              <span class="role">{{ item.role }}</span>
              <span class="account">{{ item.username }}</span>
            </button>
          </div>
        </div>

        <div class="form-foot">
          <el-icon><Lock /></el-icon>
          <span>登录信息经 JWT 加密传输，操作全程记录审计日志</span>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const store = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入登录密码', trigger: 'blur' }]
}

const demoAccounts = [
  { role: '超级管理员', username: 'admin' },
  { role: '设备管理员', username: 'device' },
  { role: '学院管理员', username: 'college' },
  { role: '教师', username: 'teacher' },
  { role: '学生', username: 'student' }
]

const submit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await store.login({ username: form.username, password: form.password })
      await store.fetchInfo()
      ElMessage.success('登录成功，欢迎回来')
      router.push('/dashboard/index')
    } catch (e) {
      // 错误信息由请求拦截器提示
    } finally {
      loading.value = false
    }
  })
}

const quickLogin = (item) => {
  // 体验账号只填入用户名，密码由使用者自行输入
  form.username = item.username
  form.password = ''
  formRef.value?.clearValidate()
}
</script>

<style scoped lang="scss">
.login-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: radial-gradient(circle at 15% 20%, #153a7a 0%, #0b1f43 45%, #071631 100%);
  padding: 30px;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  opacity: 0.55;
  animation: float 10s ease-in-out infinite;
}

.orb-a {
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(56, 189, 248, 0.55), transparent 65%);
  top: -120px;
  right: 8%;
}

.orb-b {
  width: 360px;
  height: 360px;
  background: radial-gradient(circle, rgba(20, 184, 166, 0.4), transparent 65%);
  bottom: -100px;
  left: 6%;
  animation-delay: -4s;
}

.grid-bg {
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 46px 46px;
  mask-image: radial-gradient(circle at center, rgba(0, 0, 0, 0.9), transparent 78%);
}

@keyframes float {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-18px);
  }
}

.login-shell {
  position: relative;
  z-index: 2;
  width: min(1080px, 100%);
  min-height: 600px;
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  background: rgba(9, 25, 52, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 26px;
  overflow: hidden;
  box-shadow: 0 40px 90px rgba(0, 0, 0, 0.45);
  backdrop-filter: blur(16px);
}

.brand {
  padding: 44px 48px;
  display: flex;
  flex-direction: column;
  color: #fff;
  background: linear-gradient(160deg, rgba(37, 99, 235, 0.18), rgba(20, 184, 166, 0.1));

  .brand-top {
    display: flex;
    align-items: center;
    gap: 14px;
  }

  .brand-logo {
    width: 52px;
    height: 52px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 26px;
    background: linear-gradient(135deg, #38bdf8, #14b8a6);
    box-shadow: 0 10px 24px rgba(20, 184, 166, 0.35);
  }

  h1 {
    margin: 0;
    font-size: 24px;
    letter-spacing: 2px;
  }

  .en {
    margin: 6px 0 0;
    font-size: 10px;
    letter-spacing: 2px;
    color: rgba(255, 255, 255, 0.5);
  }
}

.brand-slogan {
  margin: 54px 0 34px;

  h2 {
    font-size: 38px;
    line-height: 1.35;
    margin: 0 0 16px;
    font-weight: 700;
    background: linear-gradient(90deg, #ffffff, #93c5fd, #5eead4);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }

  p {
    color: rgba(226, 236, 255, 0.72);
    line-height: 1.9;
    font-size: 14px;
    max-width: 420px;
  }
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature {
  display: flex;
  gap: 14px;
  align-items: center;
  padding: 12px 16px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);

  .el-icon {
    font-size: 22px;
    color: #5eead4;
  }

  strong {
    display: block;
    font-size: 14px;
    margin-bottom: 3px;
  }

  span {
    font-size: 12px;
    color: rgba(226, 236, 255, 0.62);
  }
}

.brand-foot {
  margin-top: auto;
  padding-top: 26px;
  display: flex;
  gap: 18px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.42);
  letter-spacing: 1px;
}

.form-panel {
  background: #ffffff;
  padding: 56px 52px;
  display: flex;
  flex-direction: column;
  justify-content: center;

  .form-head h2 {
    margin: 0;
    font-size: 26px;
    color: #0f2a5c;
  }

  .form-head p {
    margin: 8px 0 30px;
    color: #94a3b8;
    font-size: 13px;
  }
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  letter-spacing: 4px;
  border-radius: 10px;
  background: linear-gradient(90deg, #1d4ed8, #2563eb, #14b8a6);
  border: none;
  box-shadow: 0 12px 26px rgba(37, 99, 235, 0.28);

  &:hover {
    opacity: 0.92;
  }
}

.demo-box {
  margin-top: 26px;
  padding: 16px;
  border-radius: 12px;
  background: #f6f9ff;
  border: 1px dashed #d7e3f5;

  .demo-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;

    span {
      font-size: 13px;
      color: #0f2a5c;
      font-weight: 600;
    }

    em {
      font-style: normal;
      font-size: 11px;
      color: #94a3b8;
    }
  }

  .demo-list {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
  }

  .demo-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 10px;
    background: #fff;
    border: 1px solid #e2eaf7;
    border-radius: 8px;
    cursor: pointer;
    font-size: 12px;
    transition: all 0.2s;

    &:hover {
      border-color: #2563eb;
      box-shadow: 0 6px 14px rgba(37, 99, 235, 0.12);
    }

    .role {
      color: #334155;
    }

    .account {
      color: #2563eb;
      font-family: Consolas, monospace;
      font-size: 11px;
    }
  }
}

.form-foot {
  margin-top: 26px;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #a3b2c7;
  font-size: 11px;

  .el-icon {
    font-size: 13px;
  }
}

@media (max-width: 880px) {
  .login-shell {
    grid-template-columns: 1fr;
  }

  .brand {
    padding: 30px;
  }

  .brand-slogan h2 {
    font-size: 28px;
  }

  .feature-list,
  .brand-foot {
    display: none;
  }

  .form-panel {
    padding: 34px 26px;
  }
}
</style>
