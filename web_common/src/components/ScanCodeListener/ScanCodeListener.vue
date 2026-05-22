<template>
  <!-- 隐藏的容器，用于接收全局键盘事件 -->
  <div style="width: 0; height: 0; opacity: 0; position: absolute; left: 0; top: 0" />
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref, computed, watch } from 'vue'

interface ScannerOptions {
  /** 字符间隔超时时间(ms)，默认100ms */
  timeout?: number
  /** 最长扫码时间(ms)，默认3000ms */
  maxDuration?: number
  /** 结束键数组，默认['Enter', 'Tab'] */
  endKeys?: string[]
  /** 排除的元素选择器数组 */
  excludeSelectors?: string[]
  /** 包含的元素选择器数组 */
  includeSelectors?: string[]
  /** 是否启用调试模式 */
  debug?: boolean
  /** 是否启用自动重置 */
  autoReset?: boolean
  /** 自动重置延迟时间(ms) */
  resetDelay?: number
  /** 是否允许退格键 */
  allowBackspace?: boolean
  /** 最小扫码字符数 */
  minLength?: number
  /** 最大扫码字符数 */
  maxLength?: number
}

// 默认配置
const defaultOptions: Required<ScannerOptions> = {
  timeout: 100,
  maxDuration: 3000,
  endKeys: ['Enter', 'Tab'],
  excludeSelectors: [],
  includeSelectors: [],
  debug: false,
  autoReset: true,
  resetDelay: 1000,
  allowBackspace: false,
  minLength: 1,
  maxLength: 100
}

// Props
const props = withDefaults(defineProps<{
  options?: ScannerOptions
  active?: boolean
}>(), {
  options: () => ({}),
  active: true
})

// 计算最终配置
const config = computed<Required<ScannerOptions>>(() => ({ ...defaultOptions, ...props.options }))

// 响应式状态
const scanResult = ref<ScanResult>({
  result: '',
  lastScanTime: '',
  scanDuration: 0,
  charCount: 0
})

const isActive = ref(true)
const scanStatus = ref<ScanStatus>('等待扫码')
const scanBuffer = ref('')

// 非响应式状态
let isScanning = false
let isComposing = false
let lastKeyTime = 0
let scanStartTime = 0
let scanError: string | null = null

// 计时器引用
let resetTimer: number | null = null
let timeoutTimer: number | null = null
let compositionTimeout: number | null = null

// 监听激活状态
watch(() => props.active, (newActive) => {
  isActive.value = newActive
  if (!newActive) {
    resetScan(true)
  }
}, { immediate: true })

// 事件定义
const emits = defineEmits<{
  scanCode: [result: ScanResult]
  scanStart: []
  scanError: [error: string]
  scanStatusChange: [status: ScanStatus]
}>()

// 判断元素是否可编辑
function isEditableElement(element: HTMLElement | null): boolean {
  if (!element) return false

  const tagName = element.tagName.toLowerCase()
  const isInput = tagName === 'input'
  const isTextarea = tagName === 'textarea'
  const isContentEditable = element.isContentEditable ||
      element.getAttribute('contenteditable') === 'true'

  // 如果是包含的选择器，允许扫码
  if (config.value.includeSelectors.length > 0) {
    for (const selector of config.value.includeSelectors) {
      if (element.matches(selector)) {
        return false
      }
    }
  }

  // 如果是排除的选择器，阻止扫码
  if (config.value.excludeSelectors.length > 0) {
    for (const selector of config.value.excludeSelectors) {
      if (element.matches(selector)) {
        return true
      }
    }
  }

  if (isInput) {
    const type = element.getAttribute('type')?.toLowerCase() || 'text'
    const nonTextInputs = [
      'button', 'checkbox', 'radio', 'file',
      'image', 'reset', 'submit', 'range',
      'color', 'hidden', 'date', 'time',
      'datetime-local', 'month', 'week'
    ]

    // 非文本输入类型不需要排除扫码
    if (nonTextInputs.includes(type)) {
      return false
    }

    // 可编辑的输入类型
    const editableInputs = [
      'text', 'search', 'password', 'number',
      'tel', 'email', 'url'
    ]

    return editableInputs.includes(type)
  }

  return isInput || isTextarea || isContentEditable
}

// 更新扫码状态
const changeScanStatus = (status: ScanStatus) => {
  scanStatus.value = status
  emits('scanStatusChange', status)

  if (config.value.debug) {
    console.log(`[扫码状态]: ${status}`)
  }
}

// 开始扫码
const startScan = () => {
  if (!isActive.value) return

  scanBuffer.value = ''
  isScanning = true
  scanStartTime = Date.now()
  scanError = null
  changeScanStatus('正在接收数据')
  emits('scanStart')

  if (config.value.debug) {
    console.log('[扫码开始] 时间:', new Date().toISOString())
  }

  // 清除之前的超时计时器
  if (timeoutTimer) {
    clearTimeout(timeoutTimer)
  }

  // 设置扫码超时
  timeoutTimer = window.setTimeout(() => {
    if (isScanning) {
      scanError = '扫码超时'
      changeScanStatus('扫码超时')
      emits('scanError', '扫码超时')
      resetScan(true)
    }
  }, config.value.maxDuration)
}

// 重置扫码状态
const resetScan = (force: boolean = false) => {
  if (force || scanBuffer.value.length === 0) {
    scanBuffer.value = ''
    isScanning = false
    scanStartTime = 0
    changeScanStatus('等待扫码')

    // 清除计时器
    if (timeoutTimer) {
      clearTimeout(timeoutTimer)
      timeoutTimer = null
    }

    if (resetTimer) {
      clearTimeout(resetTimer)
      resetTimer = null
    }
  }
}

// 处理扫码完成
const emitScanComplete = () => {
  const now = Date.now()
  const scanDuration = scanStartTime > 0 ? now - scanStartTime : 0

  // 验证扫码结果
  if (scanBuffer.value.length < config.value.minLength) {
    scanError = `扫码结果过短 (${scanBuffer.value.length}/${config.value.minLength})`
    changeScanStatus('扫码中断')
    emits('scanError', scanError)
    resetScan(true)
    return
  }

  if (scanBuffer.value.length > config.value.maxLength) {
    scanError = `扫码结果过长 (${scanBuffer.value.length}/${config.value.maxLength})`
    changeScanStatus('扫码中断')
    emits('scanError', scanError)
    resetScan(true)
    return
  }

  scanResult.value = {
    result: scanBuffer.value,
    lastScanTime: new Date().toLocaleTimeString(),
    scanDuration,
    charCount: scanBuffer.value.length
  }

  changeScanStatus('扫码完成')
  emits('scanCode', scanResult.value)

  if (config.value.debug) {
    console.log('[扫码结果]:', scanResult.value.result)
    console.log('[扫码耗时]:', scanDuration, 'ms')
  }

  // 自动重置
  if (config.value.autoReset) {
    if (resetTimer) clearTimeout(resetTimer)
    resetTimer = window.setTimeout(() => {
      resetScan(true)
    }, config.value.resetDelay)
  }
}

// 处理按键事件
const handleKeyDown = (event: KeyboardEvent) => {
  if (!isActive.value || isComposing) return

  // 检查是否在可编辑元素中
  const activeElement = document.activeElement as HTMLElement
  if (isEditableElement(activeElement)) {
    if (config.value.debug) {
      console.log('[跳过] 在可编辑元素中:', activeElement.tagName, activeElement.getAttribute('type'))
    }
    return
  }

  const now = Date.now()
  const key = event.key

  // 忽略的控制键
  const ignoredKeys = [
    'Shift', 'Control', 'Alt', 'AltGraph',
    'Meta', 'Escape', 'CapsLock', 'Fn',
    'FnLock', 'Hyper', 'NumLock', 'ScrollLock',
    'Super', 'Symbol', 'SymbolLock'
  ]

  if (ignoredKeys.includes(key)) return

  // 开始新的扫码
  if (now - lastKeyTime > config.value.timeout) {
    startScan()
  }

  lastKeyTime = now

  // 处理结束键
  if (config.value.endKeys.includes(key)) {
    if (isScanning && scanBuffer.value.length > 0) {
      emitScanComplete()
    }
    resetScan(true)

    // 防止触发默认行为
    if (key === 'Enter' || key === 'Tab') {
      event.preventDefault()
      event.stopPropagation()
    }
  }
  // 处理退格键
  else if (key === 'Backspace' && config.value.allowBackspace && isScanning) {
    scanBuffer.value = scanBuffer.value.slice(0, -1)
    if (config.value.debug) {
      console.log('[退格] 当前缓冲区:', scanBuffer.value)
    }
  }
  // 处理字符输入
  else if (key.length === 1 && isScanning) {
    // 检查字符是否可打印
    if (event.ctrlKey || event.altKey || event.metaKey) {
      return
    }

    scanBuffer.value += key

    if (config.value.debug) {
      console.log('[输入] 字符:', key, '缓冲区:', scanBuffer.value)
    }
  }
  // 其他按键处理
  else if (isScanning) {
    if (config.value.debug) {
      console.warn('[警告] 扫码过程中收到非字符按键:', key, event)
    }
  }
}

// 处理输入法开始
const handleCompositionStart = () => {
  isComposing = true
  if (compositionTimeout) clearTimeout(compositionTimeout)
  compositionTimeout = window.setTimeout(() => {
    isComposing = false
  }, 1000)

  if (config.value.debug) {
    console.log('[输入法] 开始')
  }
}

// 处理输入法结束
const handleCompositionEnd = () => {
  isComposing = false
  if (compositionTimeout) {
    clearTimeout(compositionTimeout)
    compositionTimeout = null
  }

  if (config.value.debug) {
    console.log('[输入法] 结束')
  }
}

// 处理全局点击事件，用于调试
const handleGlobalClick = (event: MouseEvent) => {
  if (!config.value.debug) return

  const target = event.target as HTMLElement
  const isEditable = isEditableElement(target)
  console.log('[点击] 目标:', target.tagName, '可编辑:', isEditable)
}

// 生命周期钩子
onMounted(() => {
  window.addEventListener('keydown', handleKeyDown)
  window.addEventListener('compositionstart', handleCompositionStart)
  window.addEventListener('compositionend', handleCompositionEnd)
  window.addEventListener('click', handleGlobalClick)

  if (config.value.debug) {
    console.log('扫码监听已启动，配置:', config.value)
  }
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeyDown)
  window.removeEventListener('compositionstart', handleCompositionStart)
  window.removeEventListener('compositionend', handleCompositionEnd)
  window.removeEventListener('click', handleGlobalClick)

  // 清理计时器
  if (timeoutTimer) clearTimeout(timeoutTimer)
  if (resetTimer) clearTimeout(resetTimer)
  if (compositionTimeout) clearTimeout(compositionTimeout)

  if (config.value.debug) {
    console.log('扫码监听已移除')
  }
})

// 暴露给父组件的方法
defineExpose({
  /** 当前扫码状态 */
  scanStatus,
  /** 最后一次扫码结果 */
  scanResult,
  /** 是否正在扫描中 */
  isScanning: () => isScanning,
  /** 当前缓冲区内容 */
  scanBuffer,
  /** 手动开始扫码 */
  startScan: () => {
    if (!isScanning) {
      startScan()
    }
  },
  /** 手动完成扫码 */
  completeScan: () => {
    if (isScanning && scanBuffer.value.length > 0) {
      emitScanComplete()
    }
  },
  /** 重置扫码状态 */
  resetScan: () => resetScan(true),
  /** 设置是否激活 */
  setActive: (active: boolean) => {
    isActive.value = active
    if (!active) resetScan(true)
  }
})
</script>

<style scoped>
</style>