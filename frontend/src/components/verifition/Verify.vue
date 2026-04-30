<template>
  <el-dialog
    v-model="visible"
    title="安全验证"
    width="380px"
    :close-on-click-modal="false"
    :close-on-press-escape="true"
    @opened="refresh"
  >
    <div class="verify-box" v-loading="loading">
      <div
        class="image-wrap"
        :class="{ clickable: isClickWord }"
        :style="{ width: imgSize.width, height: imgSize.height }"
        @click="handleImageClick"
      >
        <img v-if="captcha.originalImageBase64" class="bg-img" :src="bgSrc" draggable="false" />
        <img
          v-if="isBlockPuzzle && captcha.jigsawImageBase64"
          class="block-img"
          :src="blockSrc"
          :style="{ left: left + 'px' }"
          draggable="false"
        />
        <span
          v-for="(point, index) in clickPoints"
          :key="index"
          class="click-point"
          :style="{ left: point.x + 'px', top: point.y + 'px' }"
        >{{ index + 1 }}</span>
        <div v-if="!captcha.originalImageBase64" class="empty">验证码加载中...</div>
      </div>

      <div v-if="isClickWord" class="click-tip" :style="{ width: imgSize.width }">
        <span>请依次点击：</span>
        <b>{{ wordText }}</b>
      </div>

      <div
        v-if="isBlockPuzzle"
        ref="barRef"
        class="slider-bar"
        :style="{ width: barSize.width, height: barSize.height }"
      >
        <div class="slider-progress" :style="{ width: left + 42 + 'px' }"></div>
        <div
          class="slider-btn"
          :class="{ moving }"
          :style="{ left: left + 'px' }"
          @mousedown.prevent="startDrag"
          @touchstart.prevent="startDrag"
        >
          →
        </div>
        <span class="slider-text">{{ statusText }}</span>
      </div>

      <div class="actions" :style="{ width: imgSize.width }">
        <el-link type="primary" :underline="false" @click="refresh">刷新验证码</el-link>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import CryptoJS from 'crypto-js'

const props = defineProps({
  mode: { type: String, default: 'pop' },
  captchaType: { type: String, default: 'blockPuzzle' },
  imgSize: { type: Object, default: () => ({ width: '330px', height: '155px' }) },
  barSize: { type: Object, default: () => ({ width: '330px', height: '40px' }) },
  apiPrefix: { type: String, default: '/captcha' }
})

const emit = defineEmits(['success', 'fail', 'close'])

const visible = ref(false)
const loading = ref(false)
const moving = ref(false)
const startX = ref(0)
const startLeft = ref(0)
const left = ref(0)
const barRef = ref(null)
const statusText = ref('向右拖动滑块完成拼图')
const clickPoints = ref([])

const captcha = reactive({
  token: '',
  secretKey: '',
  originalImageBase64: '',
  jigsawImageBase64: '',
  wordList: []
})

const isBlockPuzzle = computed(() => props.captchaType === 'blockPuzzle')
const isClickWord = computed(() => props.captchaType === 'clickWord')
const bgSrc = computed(() => toImgSrc(captcha.originalImageBase64))
const blockSrc = computed(() => toImgSrc(captcha.jigsawImageBase64))
const wordText = computed(() => (captcha.wordList || []).join('、'))

function toImgSrc(base64) {
  if (!base64) return ''
  if (base64.startsWith('data:image')) return base64
  return `data:image/png;base64,${base64}`
}

function show() {
  visible.value = true
  if (props.mode !== 'pop') refresh()
}

function close() {
  visible.value = false
  emit('close')
}

async function refresh() {
  loading.value = true
  left.value = 0
  clickPoints.value = []
  statusText.value = isBlockPuzzle.value ? '向右拖动滑块完成拼图' : '请按提示依次点击图片文字'
  try {
    const { data } = await axios.post(`${props.apiPrefix}/get`, {
      captchaType: props.captchaType,
      clientUid: getClientUid(),
      ts: Date.now()
    })

    const ok = data.repCode === '0000' || data.success === true
    const repData = data.repData || data.data || {}
    if (!ok) throw new Error(data.repMsg || data.message || '验证码获取失败')

    captcha.token = repData.token || ''
    captcha.secretKey = repData.secretKey || ''
    captcha.originalImageBase64 = repData.originalImageBase64 || repData.originalImage || ''
    captcha.jigsawImageBase64 = repData.jigsawImageBase64 || repData.jigsawImage || ''
    captcha.wordList = repData.wordList || []
  } catch (e) {
    ElMessage.error(e.message || '验证码加载失败')
    emit('fail', e)
  } finally {
    loading.value = false
  }
}

function startDrag(event) {
  if (!captcha.token || loading.value || !isBlockPuzzle.value) return
  moving.value = true
  startX.value = getPageX(event)
  startLeft.value = left.value
  window.addEventListener('mousemove', onMove)
  window.addEventListener('mouseup', endDrag)
  window.addEventListener('touchmove', onMove, { passive: false })
  window.addEventListener('touchend', endDrag)
}

function onMove(event) {
  if (!moving.value) return
  if (event.cancelable) event.preventDefault()
  const max = getMaxLeft()
  const next = startLeft.value + getPageX(event) - startX.value
  left.value = Math.max(0, Math.min(max, next))
}

async function endDrag() {
  if (!moving.value) return
  moving.value = false
  removeDragEvents()
  await checkCaptcha(JSON.stringify({ x: Math.round(left.value), y: 5 }))
}

async function handleImageClick(event) {
  if (!isClickWord.value || loading.value || !captcha.token) return
  const rect = event.currentTarget.getBoundingClientRect()
  const x = Math.round(event.clientX - rect.left)
  const y = Math.round(event.clientY - rect.top)
  clickPoints.value.push({ x, y })

  const needCount = captcha.wordList?.length || 3
  if (clickPoints.value.length >= needCount) {
    await checkCaptcha(JSON.stringify(clickPoints.value))
  }
}

async function checkCaptcha(pointJson) {
  loading.value = true
  const submitPointJson = getSubmitPointJson(pointJson)

  try {
    const checkRes = await axios.post(`${props.apiPrefix}/check`, {
      captchaType: props.captchaType,
      token: captcha.token,
      pointJson: submitPointJson,
      clientUid: getClientUid(),
      ts: Date.now()
    })

    const checkData = checkRes.data
    const checkOk = checkData.repCode === '0000' || checkData.success === true

    if (!checkOk) {
      statusText.value = '验证失败，请重试'
      ElMessage.warning(checkData.repMsg || checkData.message || '验证码错误')
      await refresh()
      return
    }

    statusText.value = '验证成功'

    emit('success', {
      captchaType: props.captchaType,
      token: captcha.token,
      pointJson,
      secretKey: captcha.secretKey
    })

    await nextTick()
    close()
  } catch (e) {
    ElMessage.error(e.message || '验证码校验失败')
    await refresh()
  } finally {
    loading.value = false
  }
}

function getSubmitPointJson(pointJson) {
  if (!captcha.secretKey) return pointJson
  return aesEncrypt(pointJson, captcha.secretKey)
}

function aesEncrypt(text, secretKey) {
  const key = CryptoJS.enc.Utf8.parse(secretKey)
  const src = CryptoJS.enc.Utf8.parse(text)
  return CryptoJS.AES.encrypt(src, key, {
    mode: CryptoJS.mode.ECB,
    padding: CryptoJS.pad.Pkcs7
  }).toString()
}

function getMaxLeft() {
  const el = barRef.value
  if (!el) return 288
  return Math.max(0, el.clientWidth - 42)
}

function getPageX(event) {
  return event.touches?.[0]?.pageX ?? event.changedTouches?.[0]?.pageX ?? event.pageX
}

function removeDragEvents() {
  window.removeEventListener('mousemove', onMove)
  window.removeEventListener('mouseup', endDrag)
  window.removeEventListener('touchmove', onMove)
  window.removeEventListener('touchend', endDrag)
}

function getClientUid() {
  let uid = localStorage.getItem('captcha_client_uid')
  if (!uid) {
    uid = `web-${Date.now()}-${Math.random().toString(16).slice(2)}`
    localStorage.setItem('captcha_client_uid', uid)
  }
  return uid
}

onBeforeUnmount(removeDragEvents)

defineExpose({ show, close, refresh })
</script>

<style scoped>
.verify-box { display: flex; flex-direction: column; align-items: center; }
.image-wrap { position: relative; overflow: hidden; border-radius: 8px; background: #f5f7fa; user-select: none; }
.image-wrap.clickable { cursor: crosshair; }
.bg-img { width: 100%; height: 100%; display: block; }
.block-img { position: absolute; top: 0; height: 100%; pointer-events: none; }
.empty { height: 100%; display: flex; align-items: center; justify-content: center; color: #909399; font-size: 13px; }
.click-point { position: absolute; width: 24px; height: 24px; margin-left: -12px; margin-top: -12px; border-radius: 50%; background: #409eff; color: #fff; font-size: 13px; font-weight: 700; display: flex; align-items: center; justify-content: center; box-shadow: 0 2px 8px rgba(0,0,0,.2); pointer-events: none; }
.click-tip { margin-top: 12px; padding: 8px 10px; border-radius: 8px; background: #f5f7fa; color: #606266; font-size: 14px; }
.click-tip b { color: #409eff; }
.slider-bar { position: relative; margin-top: 14px; border-radius: 20px; background: #eef0f4; overflow: hidden; user-select: none; }
.slider-progress { position: absolute; left: 0; top: 0; height: 100%; background: #d9ecff; }
.slider-btn { position: absolute; top: 0; width: 42px; height: 100%; line-height: 40px; text-align: center; border-radius: 20px; background: #409eff; color: #fff; cursor: pointer; z-index: 2; font-weight: 700; }
.slider-btn.moving { cursor: grabbing; }
.slider-text { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; color: #909399; font-size: 13px; pointer-events: none; }
.actions { margin-top: 10px; text-align: right; }
</style>
