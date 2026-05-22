<script setup lang="ts">
import QueryTypeEnum from "@/enums/QueryTypeEnum";
import {computed} from 'vue';
import {isNullOrUnDef} from "@pureadmin/utils";
import QueryTypeInput from "@/components/QueryTypeInput/QueryTypeInput.vue";
import i18nUtil from "@/utils/i18nUtil";

interface Props {
  queryColumns?: Array<ColumnDefine>,
  dictMapping?: Object,
  queryInHeaderWithCondition?: boolean,
  labelWidth?: number,
  multiple?: boolean,
  queryAction?: QueryAction;
}
const query = defineModel<QueryDefine>('query', {required:false})
const props = withDefaults(defineProps<Props>(),{
  queryColumns: ()=>([]),
  dictMapping: ()=>{return {}},
  queryInHeaderWithCondition: ()=> false,
  multiple: ()=> false,
  labelWidth: ()=> 80,
  queryAction: ()=>({})
})


const labelWidthPx = computed(() => {
  return props.labelWidth + 'px';
})

/*
多查询条件
 */
// 定义每行列数
const columnNumPerRow = computed(() => {
  // 根据表单项数量动态调整列数
  const visibleItems = props.queryColumns.filter(item => isNullOrUnDef(item.query) || item.query === true);
  return Math.min(Math.max(visibleItems.length, 2), 7); // 最少2列，最多7列
});
// 获取表单项占用的列数
const getItemSpan = (item: ColumnDefine): number => {
  // 日期范围占2列
  const wideComponents = [
    QueryTypeEnum.DATE_RANGE
  ];
  return wideComponents.includes(item.queryType) ? 2 : 1;
}
// 紧凑的输入框样式
const compactInputStyle = () => {
  return { height: '24px' };
}


/*
少查询条件
 */
const getStyle = (item:ColumnDefine) => {
  if (item.queryType === QueryTypeEnum.INPUT) {
    return {width: '150px', height: '24px'}
  }else if (item.queryType === QueryTypeEnum.OPTION){
    return {width: '150px', height: '24px'}
  }else if (item.queryType === QueryTypeEnum.OPTION_LIKE){
    return {width: '150px', height: '24px'}
  }else if (item.queryType === QueryTypeEnum.MULTIPLE_OPTION){
    return {width: '150px', height: '24px'}
  }else {
    return {}
  }
}

const getLabelName = (item:ColumnDefine) => {
  return i18nUtil.getI18NLocaleValue(item.label,item.i18nLocale)
}
</script>

<template>
  <div v-if="multiple" class="compact-query-form">
    <template v-for="item in queryColumns" :key="item.prop">
      <div
          v-if="isNullOrUnDef(item.query)||item.query===true"
          class="compact-form-item"
          :class="{ 'double-width': getItemSpan(item) === 2 }"
      >
        <div class="compact-form-label" ><span class="w-full" v-ellipsisTooltip>{{getLabelName(item)}}</span></div>
        <div class="compact-input-wrapper">
          <QueryTypeInput
              :item="item"
              :dict-mapping="dictMapping"
              size="small" :query-action="queryAction"
              :query-in-header-with-condition="queryInHeaderWithCondition"
              :get-style="compactInputStyle"
              v-model:query="query"/>
        </div>
      </div>
    </template>
  </div>

  <template v-else>
    <template  v-for="item in queryColumns" :key="item.prop">
      <div v-if="isNullOrUnDef(item.query)||item.query===true"  class="flex flex-row content-center">
        <div class="text-nowrap text-xs flex items-center" style="min-width: 40px;height: 24px;margin-right: 6px"><span class="w-full" v-ellipsisTooltip>{{getLabelName(item)}}</span></div>
        <QueryTypeInput
            :item="item"
            :dict-mapping="dictMapping"
            size="small" :query-action="queryAction"
            :query-in-header-with-condition="queryInHeaderWithCondition"
            :get-style="getStyle"
            v-model:query="query"/>
      </div>
    </template>
  </template>
</template>

<style scoped lang="scss">
.compact-query-form {
  display: grid;
  grid-template-columns: repeat(v-bind(columnNumPerRow), 1fr); /* n列布局，更紧凑 */
  gap: 4px 8px; /* 更小的间隙 */
  align-items: center;
  font-size: 12px;
  line-height: 1.2;

  .compact-form-item {
    display: flex;
    align-items: center;
    height: 28px;
    min-width: 0; /* 防止溢出 */

    &.double-width {
      grid-column: span 2;
    }

    .compact-form-label {
      width: v-bind(labelWidthPx); /* 固定标签宽度 */
      text-align: right;
      color: var(--el-text-color-primary);
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      margin-right: 6px;
      flex-shrink: 0;
      font-weight: 400;
    }

    .compact-input-wrapper {
      flex: 1;
      min-width: 0;

      /* 超紧凑的输入框样式 */
      :deep(.el-input),
      :deep(.el-select),
      :deep(.el-date-editor) {
        width: 100%;

        /* 输入框内部样式 */
        .el-input__wrapper {
          height: 24px;
          min-height: 24px;
          padding: 0 8px;
          border-radius: 3px;
          box-shadow: 0 0 0 1px #dcdfe6 inset;

          &:hover {
            box-shadow: 0 0 0 1px #c0c4cc inset;
          }

          &.is-focus {
            box-shadow: 0 0 0 1px var(--el-color-primary) inset;
          }
        }

        .el-input__inner {
          height: 22px;
          line-height: 22px;
          font-size: 12px;
        }

        /* 选择器样式 */
        .el-select__wrapper {
          height: 24px;
          min-height: 24px;
        }

        /* 日期范围样式 */
        &.el-date-editor--daterange {
          .el-range-input {
            font-size: 12px;
            height: 22px;
            line-height: 22px;
          }

          .el-range-separator {
            line-height: 22px;
            font-size: 12px;
            padding: 0 4px;
          }
        }
      }

      /* 选择器下拉框 */
      :deep(.el-select) {
        .el-input {
          .el-input__wrapper {
            padding-right: 24px; /* 为下拉箭头留空间 */
          }
        }
      }
    }
  }

  /* 响应式调整 */
  @media (max-width: 1400px) {
    grid-template-columns: repeat(5, 1fr);
  }

  @media (max-width: 1200px) {
    grid-template-columns: repeat(4, 1fr);
  }

  @media (max-width: 768px) {
    grid-template-columns: repeat(3, 1fr);
  }

  @media (max-width: 480px) {
    grid-template-columns: 1fr;
  }
}
</style>