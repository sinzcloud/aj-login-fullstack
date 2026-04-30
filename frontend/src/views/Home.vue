<template>
  <div class="home-page">
    <el-card class="home-card">
      <h2>登录成功</h2>
      <p>当前用户：{{ nickname || '管理员' }}</p>
      <p>Token 已保存到 localStorage。</p>
      <el-button type="primary" @click="checkMe">测试受保护接口</el-button>
      <el-button @click="logout">退出登录</el-button>
      <pre v-if="result">{{ result }}</pre>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const router = useRouter()
const nickname = localStorage.getItem('nickname')
const result = ref('')

async function checkMe() {
  const res = await request.get('/auth/me')
  result.value = JSON.stringify(res.data, null, 2)
  ElMessage.success('接口访问成功')
}
function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('nickname')
  router.push('/login')
}
</script>

<style scoped>
.home-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; }
.home-card { width: 520px; border-radius: 16px; }
pre { padding: 12px; background: #f5f7fa; border-radius: 8px; }
</style>
