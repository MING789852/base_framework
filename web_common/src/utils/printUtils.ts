/**
 * 打印与 HTML 序列化工具库
 * 核心功能：DOM 克隆、样式锁定、表单状态还原、Canvas 转换、
 * 关键功能：支持获取最终序列化 HTML 文本渲染后的真实宽高
 */

/**
 * 打印配置接口
 */
interface PrintOptions {
    filename?: string;        // 文件标题
    isSplit?: boolean;         // 是否开启自动分页 (.print-item)
    imagesToBase64?: boolean;  // 是否将图片转为 Base64（图片带权限建议开启）
    pageSetting?: {
        setting: boolean;        // 是否强制指定纸张大小
        pageSize: string;        // 纸张大小 (A0-A5, Legal, Letter 等)
    };
}

/**
 * 序列化返回结果接口
 */
interface SerializedResult {
    html: string;      // 完整的 HTML 静态文本字符串
    width: number;     // 该 HTML 文本在目标宽度下渲染后的像素宽度
    height: number;    // 该 HTML 文本在目标宽度下渲染后的像素总高度
}

/**
 * 核心方法：usePrint - 直接触发浏览器打印
 */
const usePrint = async (
    el: HTMLElement | null,
    options: PrintOptions = {}
) => {
    const {
        filename = 'document',
        isSplit = true,
        imagesToBase64 = false,
        pageSetting = { setting: false, pageSize: 'A4' }
    } = options;

    if (!el) return;

    // 获取序列化后的 HTML（内部已完成高度测量）
    const { html: fullHtml } = await getSerializedHtml(el, { imagesToBase64, isSplit, pageSetting });

    // 准备打印容器
    const originalTitle = document.title;
    document.title = filename;

    const iframe = document.createElement('iframe');
    Object.assign(iframe.style, {
        position: 'fixed', right: '0', bottom: '0', width: '0', height: '0', border: 'none', zIndex: '-1'
    });
    document.body.appendChild(iframe);

    const doc = iframe.contentWindow?.document;
    if (!doc) return;

    doc.open();
    doc.write(fullHtml);
    doc.close();

    // 等待资源加载
    const images = Array.from(doc.querySelectorAll('img'));
    const imagePromises = images.map(img => {
        return new Promise<void>((resolve) => {
            if (img.complete) return resolve();
            img.onload = () => resolve();
            img.onerror = () => resolve();
        });
    });

    try {
        await Promise.all(imagePromises);
        await new Promise(resolve => setTimeout(resolve, 500));
        iframe.contentWindow?.focus();
        iframe.contentWindow?.print();
    } catch (err) {
        console.error('打印预处理失败:', err);
    } finally {
        document.body.removeChild(iframe);
        document.title = originalTitle;
    }
};

/**
 * 核心方法：getSerializedHtml - 深度序列化 DOM 并返回渲染后的宽高
 */
const getSerializedHtml = async (
    originalEl: HTMLElement,
    { imagesToBase64 = true, isSplit = true, pageSetting = { setting: false, pageSize: 'A4' } } = {}
): Promise<SerializedResult> => {
    // 1. 深度克隆 DOM
    const clone = originalEl.cloneNode(true) as HTMLElement;

    // 2. 锁定计算样式（同步宽高）
    syncComputedStyles(originalEl, clone);

    // 3. 表单状态同步（还原 Input, Checkbox 等）
    syncFormState(originalEl, clone);

    // 4. 处理 Canvas 转换图片
    convertCanvasesToImages(originalEl, clone);

    // 5. 展开滚动容器
    expandContainer(clone);

    // 6. 图片处理
    if (imagesToBase64) {
        await processImagesToBase64(clone);
    } else {
        ensureAbsoluteImageUrls(clone);
    }

    // 7. 提取页面所有已加载的样式规则
    const styles = extractAllStyles();

    // 8. 构建最终打印样式补丁
    const pageSizeStyle = pageSetting.setting
        ? `@page { size: ${pageSetting.pageSize}; margin: 1cm; }`
        : '';

    // 生成最终的 HTML 字符串
    const finalHtml = `
    <!DOCTYPE html>
    <html lang="zh-CN">
      <head>
        <meta charset="utf-8">
        <style>
          ${styles}
          /* --- 打印核心修正补丁 --- */
          body { margin: 0; padding: 0; background: white; -webkit-print-color-adjust: exact !important; print-color-adjust: exact !important; }
          .print-wrapper { width: 100% !important; max-width: 100% !important; height: auto !important; overflow: visible !important; }
          table, .el-table { width: 100% !important; table-layout: fixed !important; border-collapse: collapse !important; }
          ${pageSizeStyle}
          @media print {
            .print-item { page-break-after: ${isSplit ? 'always' : 'auto'}; }
            img { max-width: 100% !important; height: auto !important; display: inline-block; }
          }
          /* 复选框还原样式 */
          .fake-checked-inner {
            background-color: #409eff !important; border: 1px solid #409eff !important;
            border-radius: 2px; width: 14px; height: 14px; position: relative; display: inline-block; vertical-align: middle;
          }
          .fake-checked-inner::after {
            content: ""; position: absolute; left: 4px; top: 1px; width: 3px; height: 7px; border: 2px solid #fff; border-left: 0; border-top: 0; transform: rotate(45deg);
          }
        </style>
      </head>
      <body>
        <div id="render-target" class="print-wrapper">${clone.outerHTML}</div>
      </body>
    </html>
    `;

    // 9. 核心：通过沙盒 iframe 测量最终生成的 HTML 文本的渲染宽高
    const { width, height } = await measureHtmlRenderSize(finalHtml, originalEl.offsetWidth);

    return {
        html: finalHtml,
        width,
        height
    };
};

/** --- 内部私有工具方法 --- **/

/**
 * 测量 HTML 文本字符串在浏览器中的真实渲染尺寸
 * @param html 完整的 HTML 字符串
 * @param targetWidth 渲染的目标宽度（通常为原元素的 offsetWidth）
 */
const measureHtmlRenderSize = (html: string, targetWidth: number): Promise<{ width: number, height: number }> => {
    return new Promise((resolve) => {
        const iframe = document.createElement('iframe');
        // 隐藏测量容器
        Object.assign(iframe.style, {
            position: 'absolute',
            left: '-10000px',
            top: '0',
            width: `${targetWidth}px`, // 必须锁定宽度测量高度才有意义
            height: '1px',
            visibility: 'hidden'
        });
        document.body.appendChild(iframe);

        const doc = iframe.contentWindow?.document;
        if (!doc) {
            document.body.removeChild(iframe);
            resolve({ width: 0, height: 0 });
            return;
        }

        doc.open();
        doc.write(html);
        doc.close();

        // 等待内容加载及渲染引擎重排
        iframe.onload = () => {
            requestAnimationFrame(() => {
                const target = doc.getElementById('render-target');
                const result = {
                    width: target?.scrollWidth || 0,
                    // 使用 scrollHeight 获取被撑开的完整高度
                    height: target?.scrollHeight || doc.documentElement.scrollHeight || 0
                };
                document.body.removeChild(iframe);
                resolve(result);
            });
        };

        // 超时降级处理
        setTimeout(() => {
            if (document.body.contains(iframe)) {
                const h = doc.documentElement.scrollHeight || 0;
                document.body.removeChild(iframe);
                resolve({ width: targetWidth, height: h });
            }
        }, 2000);
    });
};

// 同步计算样式
const syncComputedStyles = (source: HTMLElement, target: HTMLElement) => {
    const sEls = source.querySelectorAll('*');
    const tEls = target.querySelectorAll('*');
    sEls.forEach((el, i) => {
        const sNode = el as HTMLElement;
        const tNode = tEls[i] as HTMLElement;
        if (['IMG', 'CANVAS'].includes(sNode.tagName) || sNode.classList.contains('el-image')) {
            const style = window.getComputedStyle(sNode);
            tNode.style.width = style.width;
            tNode.style.height = style.height;
            tNode.style.minWidth = style.width;
        }
    });
};

// 表单状态同步
const syncFormState = (source: HTMLElement, target: HTMLElement) => {
    const sInputs = source.querySelectorAll('input, textarea');
    const tInputs = target.querySelectorAll('input, textarea');
    sInputs.forEach((el: any, i: number) => {
        const t = tInputs[i] as any;
        t.setAttribute('value', el.value);
        if (el.tagName.toLowerCase() === 'textarea') t.innerHTML = el.value;
        if ((el.type === 'checkbox' || el.type === 'radio') && el.checked) t.setAttribute('checked', 'checked');
    });

    const sElCheck = source.querySelectorAll('.el-checkbox');
    const tElCheck = target.querySelectorAll('.el-checkbox');
    sElCheck.forEach((el: any, i: number) => {
        if (el.classList.contains('is-checked')) {
            const inner = tElCheck[i].querySelector('.el-checkbox__inner');
            if (inner) inner.innerHTML = '<div class="fake-checked-inner"></div>';
        }
    });
};

// Canvas 静态化
const convertCanvasesToImages = (source: HTMLElement, target: HTMLElement) => {
    const sCans = source.querySelectorAll('canvas');
    const tCans = target.querySelectorAll('canvas');
    sCans.forEach((can: HTMLCanvasElement, i: number) => {
        try {
            const img = document.createElement('img');
            img.src = can.toDataURL('image/png');
            const style = window.getComputedStyle(can);
            img.style.width = style.width;
            img.style.height = style.height;
            tCans[i].replaceWith(img);
        } catch (e) { }
    });
};

// 提取样式表
const extractAllStyles = () => {
    let styles = '';
    for (const sheet of Array.from(document.styleSheets)) {
        try {
            const rules = Array.from(sheet.cssRules || []);
            styles += rules.map(rule => rule.cssText).join('\n');
        } catch (e) {
            if (sheet.ownerNode instanceof HTMLElement && sheet.ownerNode.tagName === 'STYLE') {
                styles += sheet.ownerNode.innerHTML;
            }
        }
    }
    return styles;
};

// 展开滚动容器
const expandContainer = (el: HTMLElement) => {
    el.style.height = 'auto';
    el.style.overflow = 'visible';
    el.querySelectorAll('*').forEach((child: any) => {
        const style = window.getComputedStyle(child);
        if (style.overflow?.includes('hidden') || style.overflow?.includes('auto')) {
            child.style.overflow = 'visible';
            child.style.height = 'auto';
        }
    });
};

// 图片转 Base64
const processImagesToBase64 = async (container: HTMLElement) => {
    const imgs = Array.from(container.querySelectorAll('img'));
    const promises = imgs.map(async (img) => {
        if (img.src && !img.src.startsWith('data:')) {
            try {
                const response = await fetch(img.src);
                const blob = await response.blob();
                return new Promise((resolve) => {
                    const reader = new FileReader();
                    reader.onloadend = () => { img.src = reader.result as string; resolve(true); };
                    reader.readAsDataURL(blob);
                });
            } catch (e) { }
        }
    });
    await Promise.all(promises);
};

// 路径补全
const ensureAbsoluteImageUrls = (container: HTMLElement) => {
    const imgs = container.querySelectorAll('img');
    imgs.forEach(img => {
        if (img.src && !img.src.startsWith('data:') && !img.src.startsWith('http')) {
            const a = document.createElement('a');
            a.href = img.src;
            img.src = a.href;
        }
    });
};

export default {
    usePrint,
    getSerializedHtml
};