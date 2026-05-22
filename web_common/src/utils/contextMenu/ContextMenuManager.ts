/**
 * ContextMenuManager.ts
 * 核心逻辑：高性能手动渲染与单例管理
 */
import { h, render, markRaw } from 'vue';
import ContextMenuComponent from './ContextMenu.vue';

let container: HTMLDivElement | null = null;

/**
 * 弹出右键菜单
 */
export function showContextMenu(menu: MenuItem[], x: number, y: number) {
    // 1. 清理旧实例 (高可用：确保页面永远只有一个菜单)
    if (container) {
        render(null, container);
        container.remove();
        container = null;
    }

    // 2. 边缘检测 (高可用：防止菜单跳出屏幕)
    const MENU_WIDTH = 160;
    const ESTIMATED_HEIGHT = menu.length * 36;
    const { innerWidth, innerHeight } = window;

    let finalX = x;
    let finalY = y;

    if (x + MENU_WIDTH > innerWidth) finalX = x - MENU_WIDTH;
    if (y + ESTIMATED_HEIGHT > innerHeight) finalY = y - ESTIMATED_HEIGHT;

    // 3. 创建挂载容器
    container = document.createElement('div');
    document.body.appendChild(container);

    // 4. 渲染
    const vnode = h(ContextMenuComponent, {
        // 使用 markRaw 提升性能，避免对静态菜单配置进行响应式追踪
        menu: markRaw(menu),
        x: finalX,
        y: finalY,
        remove: () => {
            if (container) {
                render(null, container);
                container.remove();
                container = null;
            }
        }
    });

    render(vnode, container);
}