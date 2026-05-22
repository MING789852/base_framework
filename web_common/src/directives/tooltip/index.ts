import { DirectiveBinding, VNode, h, render } from 'vue';
import { ElTooltip } from 'element-plus';


interface TooltipElement extends HTMLElement {
    __tooltip_vnode__?: VNode;
    __tooltip_container__?: HTMLDivElement;
}

/**
 * 检测文本是否真正溢出
 * @param el 目标元素
 */
const isTextOverflow = (el: HTMLElement): boolean => {
    // 核心：使用 Range 对象计算精确的文字内容宽度，不受 padding 影响
    const range = document.createRange();
    range.setStart(el, 0);
    range.setEnd(el, el.childNodes.length);
    const rangeWidth = range.getBoundingClientRect().width;

    // 考虑 padding 的实际可用宽度
    const style = window.getComputedStyle(el);
    const paddingSpace = parseFloat(style.paddingLeft) + parseFloat(style.paddingRight);
    const horizontalPadding = isNaN(paddingSpace) ? 0 : paddingSpace;

    return rangeWidth > el.clientWidth - horizontalPadding || el.scrollWidth > el.clientWidth;
};

/**
 * 销毁 Tooltip 实例
 */
const destroyTooltip = (el: TooltipElement) => {
    if (el.__tooltip_container__) {
        render(null, el.__tooltip_container__); // 卸载 Vue 组件
        el.__tooltip_container__.remove();
        delete el.__tooltip_container__;
        delete el.__tooltip_vnode__;
    }
};

export const ellipsisTooltip = {
    mounted(el: TooltipElement, binding: DirectiveBinding) {
        // 1. 初始化基础样式，保证性能排版
        el.style.overflow = 'hidden';
        el.style.textOverflow = 'ellipsis';
        el.style.whiteSpace = 'nowrap';
        el.style.display = 'inline-block'; // 确保宽度计算准确
        el.style.maxWidth = '100%';

        const handleMouseEnter = () => {
            // 2. 仅在溢出时触发 Tooltip 创建逻辑
            if (isTextOverflow(el)) {
                const content = binding.value || el.innerText;

                // 创建容器
                const container = document.createElement('div');
                el.__tooltip_container__ = container;

                // 3. 使用 vnode 渲染。注意：此处不替换 DOM，而是作为独立的浮层
                const vnode = h(
                    ElTooltip,
                    {
                        // 继承 Element Plus Tooltip 属性
                        content: content,
                        virtualRef: el, // 关键：将 Tooltip 绑定到当前 el 元素
                        virtualTriggering: true, // 开启虚拟触发
                        visible: true, // 强制显示
                        placement: 'top',
                        effect: 'dark',
                        // 传递其他可能需要的 Props
                        ...binding.modifiers
                    }
                );

                render(vnode, container);
                document.body.appendChild(container);
                el.__tooltip_vnode__ = vnode;
            }
        };

        const handleMouseLeave = () => {
            destroyTooltip(el);
        };

        // 绑定事件
        el.addEventListener('mouseenter', handleMouseEnter);
        el.addEventListener('mouseleave', handleMouseLeave);

        // 存储引用以便卸载
        (el as any)._handleMouseEnter = handleMouseEnter;
        (el as any)._handleMouseLeave = handleMouseLeave;
    },

    unmounted(el: TooltipElement) {
        // 移除事件监听与销毁实例，防止内存泄漏
        el.removeEventListener('mouseenter', (el as any)._handleMouseEnter);
        el.removeEventListener('mouseleave', (el as any)._handleMouseLeave);
        destroyTooltip(el);
    }
};

export default ellipsisTooltip;