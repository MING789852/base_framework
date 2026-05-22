<template>
  <div class="expand-collapse" :class="{ 'is-expanded': isExpanded, 'is-collapsed': !isExpanded }">
    <!-- 触发器插槽 -->
    <slot name="trigger" :is-expanded="isExpanded" :toggle="toggle">
      <!-- 默认触发器 -->
      <div class="expand-trigger" @click="toggle">
        <div class="trigger-content">
          <slot name="trigger-left" :is-expanded="isExpanded">
            <div v-if="title" class="trigger-title">
              <span class="trigger-title-text">{{ title }}</span>
            </div>
            <slot v-else name="trigger-icon">
              <div class="trigger-icon">
                <svg
                    :class="{ 'icon-rotated': isExpanded }"
                    viewBox="0 0 24 24"
                    width="16"
                    height="16"
                >
                  <path d="M7.41 8.59L12 13.17l4.59-4.58L18 10l-6 6-6-6z" />
                </svg>
              </div>
            </slot>
          </slot>
        </div>

        <div class="trigger-action">
          <slot name="trigger-right" :is-expanded="isExpanded">
            <span class="action-text">{{ isExpanded ? $t('expandCollapse.expand') : $t('expandCollapse.collapse') }}</span>
            <div class="toggle-icon" :class="{ 'icon-rotated': isExpanded }">
              <slot name="toggle-icon">
                <svg viewBox="0 0 24 24" width="12" height="12">
                  <path d="M7.41 8.59L12 13.17l4.59-4.58L18 10l-6 6-6-6z" />
                </svg>
              </slot>
            </div>
          </slot>
        </div>
      </div>
    </slot>

    <!-- 内容区域 -->
    <div
        ref="contentRef"
        class="expand-content"
        :class="{ 'has-transition': useTransition, 'is-expanded': isExpanded }"
        :style="contentStyle"
        @transitionend="onTransitionEnd"
    >
      <div class="content-inner">
        <slot></slot>

        <!-- 操作按钮插槽 -->
        <div v-if="$slots.actions" class="content-actions">
          <slot name="actions"></slot>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import {useI18n} from 'vue-i18n'

const {t} = useI18n()

const props = defineProps({
  // 展开状态
  modelValue: {
    type: Boolean,
    default: false
  },
  // 标题
  title: {
    type: String,
    default: ''
  },
  // 动画持续时间（毫秒）
  duration: {
    type: Number,
    default: 300
  },
  // 过渡缓动函数
  easing: {
    type: String,
    default: 'cubic-bezier(0.4, 0, 0.2, 1)'
  },
  // 是否使用动画
  animated: {
    type: Boolean,
    default: true
  },
  // 是否延迟渲染未展开的内容
  lazy: {
    type: Boolean,
    default: false
  },
  // 是否保持DOM不销毁
  keepAlive: {
    type: Boolean,
    default: false
  },
  // 触发器的CSS类
  triggerClass: {
    type: [String, Array, Object],
    default: ''
  },
  // 内容区域的CSS类
  contentClass: {
    type: [String, Array, Object],
    default: ''
  }
})

const emit = defineEmits([
  'update:modelValue',
  'expand',
  'collapse',
  'before-expand',
  'after-expand',
  'before-collapse',
  'after-collapse',
  'transition-end',
  'toggle'
])

// 响应式状态
const isExpanded = ref(props.modelValue)
const isTransitioning = ref(false)
const isMounted = ref(false)
const contentRef = ref(null)
const contentHeight = ref(0)

// 计算属性
const useTransition = computed(() => props.animated && isMounted.value)
const durationInSeconds = computed(() => `${props.duration / 1000}s`)

// 内容区域样式
const contentStyle = computed(() => {
  const styles = {
    '--expand-duration': durationInSeconds.value,
    '--expand-easing': props.easing
  }

  if (isExpanded.value) {
    return {
      ...styles,
      'max-height': contentHeight.value > 0 ? `${contentHeight.value}px` : 'none',
      'opacity': '1',
      'visibility': 'visible',
      'transition-duration': durationInSeconds.value,
      'transition-timing-function': props.easing
    }
  } else {
    return {
      ...styles,
      'max-height': '0',
      'opacity': '0',
      'visibility': 'hidden',
      'transition-duration': durationInSeconds.value,
      'transition-timing-function': props.easing
    }
  }
})

// 测量内容高度
const measureContentHeight = () => {
  if (!contentRef.value) return 0

  const content = contentRef.value
  const innerContent = content.querySelector('.content-inner')
  if (!innerContent) return 0

  // 临时移除隐藏样式以测量实际高度
  const originalStyles = {
    position: content.style.position,
    visibility: content.style.visibility,
    display: content.style.display,
    maxHeight: content.style.maxHeight,
    opacity: content.style.opacity
  }

  // 临时设置为可见状态
  content.style.position = 'fixed'
  content.style.visibility = 'hidden'
  content.style.display = 'block'
  content.style.maxHeight = 'none'
  content.style.opacity = '1'

  // 测量高度
  const height = innerContent.getBoundingClientRect().height

  // 恢复原始样式
  Object.assign(content.style, originalStyles)

  return height
}

// 切换展开状态
const toggle = () => {
  if (isTransitioning.value) return

  const newValue = !isExpanded.value

  if (newValue) {
    // 展开前测量内容高度
    if (contentHeight.value === 0) {
      contentHeight.value = measureContentHeight()
    }
    emit('before-expand')
  } else {
    emit('before-collapse')
  }

  isExpanded.value = newValue
  emit('update:modelValue', newValue)
  emit('toggle', newValue)

  if (newValue) {
    emit('expand')
  } else {
    emit('collapse')
  }

  isTransitioning.value = true
}

// 展开
const expand = () => {
  if (!isExpanded.value && !isTransitioning.value) {
    if (contentHeight.value === 0) {
      contentHeight.value = measureContentHeight()
    }
    emit('before-expand')
    isExpanded.value = true
    emit('update:modelValue', true)
    emit('expand')
    isTransitioning.value = true
  }
}

// 收起
const collapse = () => {
  if (isExpanded.value && !isTransitioning.value) {
    emit('before-collapse')
    isExpanded.value = false
    emit('update:modelValue', false)
    emit('collapse')
    isTransitioning.value = true
  }
}

// 重置内容高度（当内容动态变化时调用）
const resetContentHeight = () => {
  if (isExpanded.value) {
    // 使用nextTick确保DOM更新完成
    nextTick(() => {
      contentHeight.value = measureContentHeight()
    })
  }
}

// 过渡结束处理
const onTransitionEnd = (event) => {
  if (event.target === contentRef.value &&
      (event.propertyName === 'max-height' || event.propertyName === 'opacity')) {
    isTransitioning.value = false
    emit('transition-end', isExpanded.value)

    if (isExpanded.value) {
      emit('after-expand')
    } else {
      emit('after-collapse')
    }
  }
}

// 监听内容变化
let resizeObserver = null

// 监听内容变化
const observeContentChanges = () => {
  if (typeof ResizeObserver !== 'undefined' && contentRef.value) {
    resizeObserver = new ResizeObserver(() => {
      if (isExpanded.value) {
        // 防抖处理，避免频繁触发
        clearTimeout(resizeObserver._timer)
        resizeObserver._timer = setTimeout(() => {
          contentHeight.value = measureContentHeight()
        }, 50)
      }
    })

    const innerContent = contentRef.value.querySelector('.content-inner')
    if (innerContent) {
      resizeObserver.observe(innerContent)
    }
  }
}

// 修复element plus组件样式
const fixElementPlusStyles = () => {
  if (!contentRef.value) return

  // 等待DOM更新完成
  nextTick(() => {
    // 查找所有的el-select组件
    const elSelects = contentRef.value.querySelectorAll('.el-select')
    elSelects.forEach(select => {
      // 确保el-select的dropdown不被隐藏
      const dropdown = select.querySelector('.el-select__dropdown')
      if (dropdown) {
        // 防止dropdown被overflow: hidden影响
        dropdown.style.position = 'fixed'
        dropdown.style.zIndex = '9999'
      }
    })

    // 查找所有的el-popper（用于下拉框、气泡框等）
    const poppers = contentRef.value.querySelectorAll('.el-popper')
    poppers.forEach(popper => {
      popper.style.position = 'fixed'
      popper.style.zIndex = '9999'
    })
  })
}

// 生命周期
onMounted(() => {
  isMounted.value = true

  // 初始测量内容高度
  if (isExpanded.value) {
    setTimeout(() => {
      contentHeight.value = measureContentHeight()
      observeContentChanges()
      fixElementPlusStyles()
    }, 0)
  } else if (!props.lazy) {
    // 如果非懒加载，先测量高度但不显示
    setTimeout(() => {
      contentHeight.value = measureContentHeight()
      observeContentChanges()
    }, 0)
  }

  // 监听全局点击事件，修复element plus下拉框
  document.addEventListener('click', fixElementPlusStyles)
  document.addEventListener('mousedown', fixElementPlusStyles)
})

onUnmounted(() => {
  if (resizeObserver) {
    resizeObserver.disconnect()
  }
  document.removeEventListener('click', fixElementPlusStyles)
  document.removeEventListener('mousedown', fixElementPlusStyles)
})

// 监听props变化
watch(() => props.modelValue, (newVal) => {
  if (newVal !== isExpanded.value && !isTransitioning.value) {
    if (newVal) {
      expand()
    } else {
      collapse()
    }
  }
})

// 监听lazy prop变化
watch(() => props.lazy, (newVal, oldVal) => {
  if (!oldVal && newVal && contentHeight.value === 0 && !isExpanded.value) {
    // 从非懒加载切换到懒加载，清除已测量的高度
    contentHeight.value = 0
  } else if (oldVal && !newVal && contentHeight.value === 0) {
    // 从懒加载切换到非懒加载，测量高度
    contentHeight.value = measureContentHeight()
  }
})

// 监听展开状态变化，修复element plus组件
watch(() => isExpanded.value, () => {
  if (isExpanded.value) {
    // 展开后修复样式
    setTimeout(fixElementPlusStyles, props.duration + 50)
  }
})

// 暴露方法
defineExpose({
  expand,
  collapse,
  toggle,
  resetContentHeight,
  isExpanded,
  isTransitioning
})
</script>

<style scoped>
.expand-collapse {
  width: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  /* 防止创建新的层叠上下文，影响内部组件定位 */
  isolation: isolate;
  position: relative;
}

/* 触发器样式 */
.expand-trigger {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  cursor: pointer;
  user-select: none;
  background-color: var(--el-bg-color);
  transition: all 0.2s ease;
  min-height: 20px;
  /* 确保触发器在上层 */
  position: relative;
  z-index: 1;
}

.expand-trigger:hover {
  background-color: #f5f7fa;
  border-color: #c0c4cc;
}

.is-expanded .expand-trigger {
  border-bottom-left-radius: 0;
  border-bottom-right-radius: 0;
  border-bottom-color: transparent;
}

.is-collapsed .expand-trigger {
  border-radius: 6px;
}

.trigger-content {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  font-size: 14px;
}

.trigger-title {
  .trigger-title-text{
    font-weight: 600;
    font-size: 15px;
    position: relative;
    padding-left: 12px;
    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 3px;
      height: 16px;
      background: linear-gradient(to bottom, #409eff, #337ecc);
      border-radius: 2px;
    }
  }
}

.trigger-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 4px;
  background-color: #f5f7fa;
  color: #606266;
  transition: all 0.2s ease;
}

.expand-trigger:hover .trigger-icon {
  background-color: #e4e7ed;
  color: #303133;
}

.trigger-icon svg {
  fill: currentColor;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.trigger-icon.icon-rotated svg {
  transform: rotate(180deg);
}

.trigger-action {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #409eff;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.expand-trigger:hover .trigger-action {
  color: #66b1ff;
}

.toggle-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.toggle-icon svg {
  fill: currentColor;
}

.toggle-icon.icon-rotated {
  transform: rotate(180deg);
}

.action-text {
  line-height: 1;
  white-space: nowrap;
}

/* 内容区域样式 - 关键修复 */
.expand-content {
  /* 移除overflow: hidden，使用visibility控制显示 */
  background-color: #ffffff;
  border: 1px solid #e4e7ed;
  border-top: none;
  border-radius: 0 0 6px 6px;
  box-sizing: border-box;
  /* 移除will-change，避免创建新的层叠上下文 */
  /* 使用transform提升性能，但要注意层叠上下文问题 */
  transform: translateZ(0);
  /* 防止内部定位元素被裁剪 */
  contain: layout style;
  position: relative;
  /* 确保内容区域在下层，不影响内部弹窗 */
  z-index: 0;
}

/* 展开状态 */
.expand-content.is-expanded {
  /* 展开时设置overflow为visible，允许下拉框等弹出 */
  overflow: visible;
  border-color: #e4e7ed;
}

/* 收起状态 */
.expand-content:not(.is-expanded) {
  /* 收起时限制高度但不隐藏overflow，避免影响内部元素计算 */
  overflow: visible;
  /* 通过max-height和opacity控制收起效果 */
  max-height: 0;
  opacity: 0;
  visibility: hidden;
  /* 收起时隐藏边框 */
  border-color: transparent;
  border-top-color: transparent;
}

/* 有过渡动画时的样式 */
.expand-content.has-transition {
  transition-property: max-height, opacity, visibility, border-color;
  transition-timing-function: var(--expand-easing, cubic-bezier(0.4, 0, 0.2, 1));
  transition-duration: var(--expand-duration, 0.3s);
}

/* 无过渡动画时的样式 */
.expand-content:not(.has-transition) {
  transition: none;
}

.content-inner {
  padding: 8px 8px;
  box-sizing: border-box;
  /* 防止内部元素溢出被裁剪 */
  overflow: visible;
  position: relative;
  background-color: var(--el-bg-color);
}

.content-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

/* 性能优化相关 - 移除全局transform，避免影响内部组件 */
/* 改为只对内容区域自身应用 */

/* 减少重绘区域 */
@media (prefers-reduced-motion: reduce) {
  .expand-content,
  .expand-trigger,
  .toggle-icon,
  .trigger-icon svg {
    transition-duration: 0.01ms !important;
  }
}

/* 无障碍支持 */
.expand-trigger:focus-visible {
  outline: 2px solid #409eff;
  outline-offset: 2px;
}

.expand-trigger:focus:not(:focus-visible) {
  outline: none;
}
</style>

<style>
/* 全局样式修复，用于处理element plus组件在折叠组件内部的问题 */
/* 注意：这不是scoped样式，会全局生效，但只针对.expand-content内部的element plus组件 */

/* 修复el-select下拉框在折叠组件内部的定位问题 */
.expand-content .el-select__dropdown {
  /* 确保下拉框在折叠组件上方显示 */
  z-index: 9999 !important;
  /* 防止被overflow: hidden裁剪 */
  position: fixed !important;
}

/* 修复el-popper相关组件（下拉框、气泡框等） */
.expand-content .el-popper {
  z-index: 9999 !important;
  position: fixed !important;
}

/* 修复el-tooltip等弹出层 */
.expand-content .el-tooltip__popper,
.expand-content .el-popover {
  z-index: 9999 !important;
  position: fixed !important;
}

/* 修复el-date-picker等日期组件 */
.expand-content .el-picker__popper {
  z-index: 9999 !important;
  position: fixed !important;
}

/* 确保内部元素的弹出层不被裁剪 */
.expand-content [role="tooltip"],
.expand-content [role="dialog"],
.expand-content [role="menu"] {
  z-index: 9999 !important;
  position: fixed !important;
}
</style>