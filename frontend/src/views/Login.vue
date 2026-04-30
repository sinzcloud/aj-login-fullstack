<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2>系统登录</h2>

      <el-form :model="form" label-position="top">
        <el-form-item label="验证码类型">
          <el-radio-group v-model="captchaType">
            <el-radio-button label="blockPuzzle">滑块验证</el-radio-button>
            <el-radio-button label="clickWord">文字点选</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>

        <el-form-item label="密码">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>

        <el-button type="primary" class="login-btn" @click="openCaptcha">
          登录
        </el-button>
      </el-form>
    </el-card>

    <Verify
      ref="verifyRef"
      mode="pop"
      :captchaType="captchaType"
      :imgSize="{ width: '330px', height: '155px' }"
      :barSize="{ width: '330px', height: '40px' }"
      @success="onCaptchaSuccess"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api/request'
import Verify from '@/components/verifition/Verify.vue'

const router = useRouter()
const verifyRef = ref()

const captchaType = ref('blockPuzzle')

const form = ref({
  username: 'admin',
  password: '123456'
})

const openCaptcha = () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  verifyRef.value.show()
}

const onCaptchaSuccess = async (data) => {
  console.log('验证码成功回调：', data)

  const res = await request.post('/auth/login', {
    username: form.value.username,
    password: form.value.password,
    captchaType: captchaType.value,
    token: data.token,
    rawPointJson: data.pointJson,
    secretKey: data.secretKey
  })

  if (res.data.code === 200) {
    localStorage.setItem('token', res.data.data.token)
    ElMessage.success('登录成功')
    router.push('/home')
  } else {
    ElMessage.error(res.data.message || '登录失败')
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.login-card {
  width: 420px;
  border-radius: 16px;
}

h2 {
  text-align: center;
  margin-bottom: 24px;
}

.login-btn {
  width: 100%;
}
</style>
