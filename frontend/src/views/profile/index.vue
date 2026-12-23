<template>
  <div class="page-container profile-page">
    <div class="page-title">
      <div class="title-left">
        <h2>个人中心</h2>
        <span class="sub">维护头像与联系方式、修改登录密码</span>
      </div>
    </div>

    <div class="profile-grid">
      <div class="app-card user-card">
        <div class="cover"></div>
        <div class="avatar-wrap">
          <el-avatar :size="96" :src="store.avatar || undefined">{{ store.nickname.slice(0, 1) }}</el-avatar>
        </div>
        <h3>{{ store.nickname }}</h3>
        <p class="account">@{{ store.info.username }}</p>

        <div class="badges">
          <el-tag v-for="role in store.info.roles || []" :key="role" size="small" effect="plain" type="primary">{{ role }}</el-tag>
        </div>

        <div class="info-list">
          <div class="info-item">
            <span>所属部门</span>
            <strong>{{ store.deptName || '-' }}</strong>
          </div>
          <div class="info-item">
            <span>手机号</span>
            <strong>{{ store.info.phone || '未填写' }}</strong>
          </div>
          <div class="info-item">
            <span>邮箱</span>
            <strong>{{ store.info.email || '未填写' }}</strong>
          </div>
          <div class="info-item">
            <span>账号状态</span>
            <strong>{{ store.info.status === 0 ? '正常' : '停用' }}</strong>
          </div>
        </div>

        <div class="avatar-upload">
          <ImageUpload v-model="profileForm.avatar" avatar :size="72" tip="点击更换头像，保存后在顶部导航生效" />
        </div>
      </div>

      <div class="app-card form-card">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本信息" name="basic">
            <el-form ref="basicRef" :model="profileForm" label-width="90px" class="basic-form">
              <el-form-item label="登录账号">
                <el-input :model-value="store.info.username" disabled />
              </el-form-item>
              <el-form-item label="姓名" prop="nickname" :rules="[{ required: true, message: '请输入姓名', trigger: 'blur' }]">
                <el-input v-model="profileForm.nickname" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="profileForm.phone" placeholder="11 位手机号" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="profileForm.email" placeholder="example@example.com" />
              </el-form-item>
              <el-form-item label="头像地址">
                <el-input v-model="profileForm.avatar" placeholder="上传后自动填充" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="saving" @click="saveProfile">保存修改</el-button>
                <el-button @click="resetProfile">重置</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="修改密码" name="password">
            <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="90px" class="basic-form">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="pwdForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="pwdForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="saving" @click="savePassword">确认修改</el-button>
              </el-form-item>
            </el-form>
            <div class="pwd-tip">
              <el-icon><InfoFilled /></el-icon>
              修改成功后当前登录状态会失效，需要重新登录。
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { useUserStore } from '@/store/user'
import { updateProfileApi, changePasswordApi } from '@/api/system'

const router = useRouter()
const store = useUserStore()

const activeTab = ref('basic')
const saving = ref(false)
const basicRef = ref(null)
const pwdRef = ref(null)

const profileForm = reactive({
  nickname: store.info.nickname || '',
  phone: store.info.phone || '',
  email: store.info.email || '',
  avatar: store.info.avatar || ''
})

const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const saveProfile = async () => {
  await basicRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await updateProfileApi(profileForm)
      await store.fetchInfo()
      ElMessage.success('个人信息已更新')
    } finally {
      saving.value = false
    }
  })
}

const resetProfile = () => {
  Object.assign(profileForm, {
    nickname: store.info.nickname || '',
    phone: store.info.phone || '',
    email: store.info.email || '',
    avatar: store.info.avatar || ''
  })
}

const savePassword = async () => {
  await pwdRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await changePasswordApi({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
      ElMessage.success('密码修改成功，请重新登录')
      await store.logout()
      router.push('/login')
    } finally {
      saving.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.profile-grid {
  display: grid;
  grid-template-columns: 340px 1fr;
  gap: 18px;
}

.user-card {
  padding: 0 22px 24px;
  text-align: center;
  overflow: hidden;

  .cover {
    height: 96px;
    margin: 0 -22px 0;
    background: linear-gradient(120deg, #0f2a5c, #1d4ed8 70%, #0f766e);
  }

  .avatar-wrap {
    margin-top: -48px;
    display: flex;
    justify-content: center;

    :deep(.el-avatar) {
      border: 4px solid #fff;
      box-shadow: 0 10px 24px rgba(15, 42, 92, 0.2);
    }
  }

  h3 {
    margin: 12px 0 2px;
    font-size: 18px;
    color: #0f2a5c;
  }

  .account {
    margin: 0 0 12px;
    font-size: 12px;
    color: #94a3b8;
    font-family: Consolas, monospace;
  }

  .badges {
    display: flex;
    justify-content: center;
    flex-wrap: wrap;
    gap: 6px;
    margin-bottom: 18px;
  }

  .info-list {
    text-align: left;
    border-top: 1px dashed #eef2f7;
    padding-top: 14px;
  }

  .info-item {
    display: flex;
    justify-content: space-between;
    padding: 7px 0;
    font-size: 12px;

    span {
      color: #94a3b8;
    }

    strong {
      color: #334155;
      font-weight: 500;
    }
  }

  .avatar-upload {
    margin-top: 16px;
    display: flex;
    justify-content: center;
  }
}

.form-card {
  padding: 10px 26px 24px;
}

.basic-form {
  max-width: 520px;
  margin-top: 10px;
}

.pwd-tip {
  max-width: 520px;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 14px;
  border-radius: 8px;
  background: #f0f7ff;
  color: #2563eb;
  font-size: 12px;
}

@media (max-width: 1100px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}
</style>
