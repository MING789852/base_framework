<template>
  <div
      ref="menuRef"
      class="v-context-menu"
      :style="menuStyle"
      @click.stop
      @contextmenu.prevent
  >
    <template v-for="(item, index) in menu" :key="index">
      <div v-if="item.divider" class="v-context-menu-divider"></div>

      <div
          v-else
          class="v-context-menu-item"
          :class="{ 'is-disabled': item.disabled }"
          @click="handleItemClick(item)"
      >
        <span v-if="item.icon" class="v-context-menu-icon">{{ item.icon }}</span>
        <span class="v-context-menu-label">{{ item.name }}</span>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';

const props = defineProps<{
  menu: MenuItem[];
  x: number;
  y: number;
  remove: () => void;
}>();

const menuRef = ref<HTMLElement | null>(null);

// 动态位置计算，确保 z-index 足够高
const menuStyle = computed(() => ({
  left: `${props.x}px`,
  top: `${props.y}px`
}));

// 处理点击
const handleItemClick = (item: MenuItem) => {
  if (item.disabled) return;
  item.action?.();
  props.remove(); // 执行后销毁
};

// 全局监听关闭
const close = () => props.remove();

onMounted(() => {
  // 延迟绑定，防止当前右键事件冒泡触发关闭
  setTimeout(() => {
    window.addEventListener('click', close);
    window.addEventListener('contextmenu', close);
    window.addEventListener('resize', close);
  }, 10);
});

onUnmounted(() => {
  window.removeEventListener('click', close);
  window.removeEventListener('contextmenu', close);
  window.removeEventListener('resize', close);
});
</script>

<style scoped>
.v-context-menu {
  position: fixed;
  z-index: 999999;
  background: #ffffff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 4px 0;
  min-width: 160px;
  user-select: none;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
}

.v-context-menu-item {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  font-size: 14px;
  color: #303133;
  cursor: pointer;
  transition: all 0.2s;
}

.v-context-menu-item:hover:not(.is-disabled) {
  background-color: #f5f7fa;
  color: #409eff;
}

.v-context-menu-item.is-disabled {
  color: #c0c4cc;
  cursor: not-allowed;
}

.v-context-menu-divider {
  height: 1px;
  background-color: #ebeef5;
  margin: 4px 0;
}

.v-context-menu-icon {
  margin-right: 8px;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.v-context-menu-label {
  flex: 1;
}
</style>