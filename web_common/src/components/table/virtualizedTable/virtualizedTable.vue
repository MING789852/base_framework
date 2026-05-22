<script setup lang="tsx">
import {Column} from "element-plus/es/components/table-v2/src/types";
import TableFnClass from "@/class/TableFnClass";
import FormFnClass from "@/class/FormFnClass";
import {CommonTableProp, useTableData} from "@/components/table/action";
import {computed, FunctionalComponent, reactive, ref, watch} from "vue";
import common from "@/utils/common";
import {cloneDeep, isNullOrUnDef} from "@pureadmin/utils";
import VirtualizedMergeRow from "@/components/table/virtualizedTable/virtualizedMergeRow.vue";
import {SortBy, SortState, TableV2SortOrder} from 'element-plus'
import {TableV2CustomizedHeaderSlotParam} from "element-plus/lib/components";

const props = withDefaults(defineProps<CommonTableProp>(), {
  version: () => 'v1',
  saveOrUpdateType: () => 'onRow',
  tableHeightFitContent: () => false,
  //是否可编辑EditInput、EditOption、EditFile、EditDate
  // canOptEditComponentFn: undefined,
  //分页数量
  showPageSizeChange: () => false,
  pageSizeChangeList: () => [10, 15, 50, 100, 200],
  // 展示头部
  showHeader: () => true,
  // action: 操作表  report: 查询报表
  tableType: () => 'action',
  // 默认统计值
  summaryDefault: () => ({}),
  // 忽略统字段
  ignoreSummaryPropList: () => [],
  // 行尾统计方法
  // showSummaryFn: undefined,
  // 展示行尾统计
  showSummary: () => false,
  // 展示行项选择
  showSelection: () => true,
  // 展示序号
  showSequence: () => false,
  // 高亮选中行
  highlightCurrentRow: () => false,
  // 展示分页
  showPage: () => true,
  // 斑马表格
  stripe: () => false,
  // 边框
  border: () => false,
  // 按钮是否展示
  tableButtonShow: () => true,
  tableButton: () => {
    return {
      queryFn: true,
      addFn: true,
      editFn: true,
      saveFn: true,
      deleteFn: true,
      refreshFn: true,
      initQueryFn: true,
      exportExcelFn: false,
      fullscreenFn: true
    }
  },
  // 查询条件在弹窗，默认true
  queryWithCondition: () => true,
  // 查询条件在标头  默认false
  queryInHeaderWithCondition: () => false,
  // 查询模板
  queryTemplate: () => {
    return {
      current: 1,
      size: 10,
      total: 0,
      queryParams: {}
    }
  },
  //查询列定义
  queryColumns: () => [],
  //查询组件是否显示在表头
  queryInHeader: () => true,
  //字典表
  dictList: () => {
    return {}
  },
  dictTagMapping: () => {
    return {}
  },
  //表格方法const tableFn = new TableFnClass()
  tableFn: () => new TableFnClass(),
  formFn: () => new FormFnClass(),
  cellClassNameMap: () => {
    return {}
  },
  rowClassNameMap: () => {
    return {}
  },
  rowColumnSpanMap: () => {
    return {}
  },
  rowColumnSpanAutoZero: () => false
})

const columns = defineModel<ColumnDefine[]>('columns', {required: false, default: []})
const uploadMap = defineModel<Map<String, File>>('uploadMap', {required: false, default: new Map<String, File>()})
const deleteFileIdList = defineModel<string[]>('deleteFileIdList', {required: false, default: []})
const tableDataModel = defineModel<any []>('tableData', {
  required: false, default: () => reactive([])
})
const selectTableDataModel = defineModel<any[]>('selectTableData', {
  required: false, default: () => reactive([])
})
const queryModel = defineModel<QueryDefine>('query', {
  required: false,
  default: () => {
    return reactive({
      current: 1,
      size: 10,
      total: 0,
      queryParams: {},
      orderByParams: {}
    })
  }
})
const {
  tableData,
  rowClassNameFn,
  summaryMethod
} = useTableData(props, {
  selectTableData: selectTableDataModel,
  tableData: tableDataModel,
  query: queryModel,
  uploadMap: uploadMap,
  deleteFileIdList: deleteFileIdList,
  columns:columns
})

//行尾统计
const summaryList = computed(() => {
  return summaryMethod({columns: columns.value, data: tableData.value})
})
//把level类型都拍成一级
const indexColumns = computed(() => {
  return common.columnsToIndexColumn(columns.value)
})
const convertV2Columns = ref([])
const defaultColumWidth = computed(()=>{
  return Math.max(props.tableWidth/indexColumns.value.length,100)
})
const getColumnWidth = (columnData:ColumnDefine) => {
  if (props.tableWidth === 0) {
    return 0
  }
  let colWidth = columnData.width??defaultColumWidth.value
  return parseInt(colWidth)
}
const getRowHeight = () => {
  return props.tableType === 'action' ? 50 : 25
}
const rowHeight = getRowHeight()
watch(() => [props.tableHeight, props.tableWidth,columns.value], () => {
  if (props.tableHeight !== 0 && props.tableWidth !== 0) {
    convertV2Columns.value = []
    indexColumns.value.forEach((value, index) => {
      let columnData = cloneDeep(value)
      columnData.width=getColumnWidth(columnData)
      columnData.minWidth=parseInt(value.minWidth ?? 0)
      columnData.align = value.align ?? 'center'
      columnData.key = value.prop
      columnData.dataKey = value.prop
      columnData.title = value.label
      columnData.sortable = value.sortable
      convertV2Columns.value.push(columnData)
    })
  }
})
const rowClassNameV2Fn = (data: { row: any, rowIndex: number, columns?: Column[] }) => {
  let rowIndex = data.rowIndex
  let defaultClassName = ''
  if (props.stripe) {
    if (rowIndex % 2 === 0) {
      defaultClassName = 'stripe_v2'
    }
  }
  return defaultClassName + ' ' + rowClassNameFn(data)
}
const parentClass = () => {
  return 'parent'
}
const mergeZeroMap = {
  rowSpanMap:{},
  colSpanMap:{}
}


const sortState = ref<SortState>({
  '': TableV2SortOrder.ASC,
})
const onSort = (sortBy: SortBy) => {
  let orderBy = isNullOrUnDef(sortBy.order)?TableV2SortOrder.ASC:sortBy.order
  sortState.value = {
    [sortBy.key]: orderBy,
  }
  let data = {
    column: sortBy['column'],
    prop: sortBy.key.toString(),
    order: (orderBy===TableV2SortOrder.ASC?'ascending':'descending') as 'ascending' | 'descending'
  }
  //ascending
  //descending
  props.tableFn.sortChange?.(data)
}




interface LevelDataProp{
  maxLevelDeep:number //深度 0开始
  levelColumnMap: Record<number,ColumnDefine[]> //key是深度 0 开始
}
const headerLevelData = (columns:ColumnDefine[], level:number,result:LevelDataProp) => {
  if (!result.levelColumnMap[level]) {
    result.levelColumnMap[level] = []
  }
  columns.forEach(col => {
    result.levelColumnMap[level].push(col)
    if (col.children && col.children.length > 0) {
      headerLevelData(col.children, level + 1, result)
    }
  })
  // 更新最大深度
  if (level > result.maxLevelDeep) {
    result.maxLevelDeep = level
  }
}
const levelData = computed<LevelDataProp>(() => {
  const result: LevelDataProp = {
    maxLevelDeep: 0,
    levelColumnMap: {}
  }
  if (columns.value && columns.value.length > 0) {
    headerLevelData(columns.value, 0, result)
  }
  return result
})
const headerHeight = computed<number|number[]>(()=>{
  let maxLevelDeep = levelData.value.maxLevelDeep
  if (maxLevelDeep === 0) {
    return getRowHeight()
  }else {
    return Array(maxLevelDeep+1).fill(getRowHeight())
  }
})
const CustomizedHeader: FunctionalComponent<
    TableV2CustomizedHeaderSlotParam
> = ({ cells, columns, headerIndex }) => {
  let maxLevelDeep = levelData.value.maxLevelDeep
  if (headerIndex === maxLevelDeep){
    if (cells){
      cells.forEach((cell)=>{
        cell.props.style.backgroundColor = 'var(--el-fill-color-light)';
      })
    }
    return cells
  }
  const groupCells = [] as typeof cells
  let levelColumns=levelData.value.levelColumnMap[headerIndex]??[]
  levelColumns.forEach((column, columnIndex) => {
    let children = column.children
    let width = 0
    let hasChildren = children && children.length > 0
    let label = ''
    if (hasChildren){
       children.forEach((child, childIndex) => {
         width = width+getColumnWidth(child)
       })
      label = column.label
    }else {
      width = getColumnWidth(column)
      label = ''
    }
    groupCells.push(
        <div
            class="flex items-center justify-center custom-header-cell bg-[#c0c0c3] text-white"
            role="columnheader"
            style={{
              width: `${width}px`
            }}
        >
          {label}
        </div>
    )
  })
  return groupCells
}
</script>

<template>
  <el-table-v2
      v-model:sort-state="sortState"
      :class="parentClass()"
      :columns="convertV2Columns"
      :data="tableData"
      :width="tableWidth"
      :height="tableHeight"
      :row-class="(data)=>rowClassNameV2Fn({row:data.rowData,rowIndex:data.rowIndex,columns:data.columns})"
      :row-height="rowHeight"
      :header-height="headerHeight"
      @column-sort="onSort"
      fixed>
    <template #header="props">
      <customized-header v-bind="props" />
    </template>
    <template #footer v-if="showSummary">
      <div :class="`w-full min-h-[${rowHeight}px] bg-[#409eff] flex flex-row`">
        <div
            v-for="(col, index) in convertV2Columns"
            :key="index"
            class="footer-cell"
            :style="{
              width: col.width + 'px',
              textAlign: col.align || 'left'
            }"
        >
          {{ summaryList[index] }}
        </div>
      </div>
    </template>
    <template #row="rowProps">
      <VirtualizedMergeRow
          :tableHeight="tableHeight"
          :tableWidth="tableWidth"
          :columns="convertV2Columns"
          :row-index="rowProps.rowIndex"
          :row-data="rowProps.rowData"
          :dict-list="dictList"
          :dictTagMapping="dictTagMapping"
          :row-height="rowHeight"
          :table-fn="tableFn"
          :border="border"
          :row-column-span-map="rowColumnSpanMap"
          v-model:upload-map="uploadMap"
          v-model:delete-file-id-list="deleteFileIdList"
          v-model:mergeZeroMap="mergeZeroMap"
      />
    </template>
  </el-table-v2>
</template>

<style scoped lang="scss">
.parent {
  :deep(.stripe_v2) {
    background-color: #f5f7fa;
  }
  :deep(.el-table-v2__row) {
    border-bottom: none;
  }

  .footer-cell {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 8px;
    border-right: 1px solid #e8e8e8;
    border-left: 1px solid #e8e8e8;
    font-size: 14px;
    color: white;
    font-weight: 600;

    &:first-child {
      border-left: none;
    }

    &:last-child {
      border-right: none;
    }
  }
  :deep(.el-table-v2__header-cell){
    border-right: 1px solid var(--el-border-color);
  }
  :deep(.el-table-v2__header-cell:last-child){
    border-right: none;
  }
  :deep(.custom-header-cell){
    border-right: 1px solid var(--el-border-color);
  }
  :deep(.custom-header-cell:last-child) {
    border-right: none;
  }
}
</style>