
<script setup lang="tsx">
import {ref} from "vue";
import commonTable from "@/components/table/commonTable.vue";
import {message} from "@/utils/message";
import {isNullOrUnDef} from "@pureadmin/utils";
import dictGroupApi from "@/api/dictGroupApi";
import dict from '@/views/system/dict/dict.vue'
import DialogOver from "@/components/DialogOver/dialogOver.vue";
import TableFnClass from "@/class/TableFnClass";
import ColumnTypeEnum from "@/enums/ColumnTypeEnum";
import QueryTypeEnum from "@/enums/QueryTypeEnum";
import QueryConditionEnum from "@/enums/QueryConditionEnum";

defineOptions({
  name: "system-dictGroup"
});

let commonTableRef = ref(null)
const tableFn = new TableFnClass()
const columns = ref<Array<ColumnDefine>>([
  {prop: "groupKey", label: "字典组编码",i18nLocale:{en:'Dictionary Group Code'}, type: ColumnTypeEnum.EDIT_INPUT},
  {prop: "groupName", label: "字典组名称",i18nLocale:{en:'Dictionary Group Name'}, type: ColumnTypeEnum.EDIT_INPUT}
]);
const queryColumns = ref<Array<ColumnDefine>>([
    {prop: "groupKey_$_like", label: "字典组编码",i18nLocale:{en:'Dictionary Group Code'},  queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
    {prop: "groupName_$_like", label: "字典组名称",i18nLocale:{en:'Dictionary Group Name'},  queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE}
]);
const dictList= ref({})
tableFn.queryFn = () => {
  commonTableRef.value.getData()
}
const tableButton = ref<CommonTableButton>({
  queryFn: true,
  addFn: true,
  saveFn: true,
  deleteFn: true,
  refreshFn: true,
  initQueryFn: true,
  exportExcelFn: false
})


/**
 * 页面事件
 */
const parentRow = ref({})
const itemFlag = ref(false)
const itemOpen = (row) => {
  parentRow.value = row
  itemFlag.value = true
}
const itemClose = () => {
  itemFlag.value = false
}

const importExcel = () => {
  message('功能暂未实现')
}
</script>

<template>
  <commonTable ref="commonTableRef"  :columns="columns" :queryColumns="queryColumns"
               :dictList="dictList" :api="dictGroupApi" :tableFn="tableFn"  :table-button="tableButton">
    <template #column>
      <el-table-column :label="$t('common.operation')"   header-align="center" align="center">
        <template #default="scope">
          <el-button v-if="isNullOrUnDef(scope.row.add)" size="small" @click="itemOpen(scope.row)">{{$t('commonButtons.viewFn')}}</el-button>
        </template>
      </el-table-column>
    </template>

    <template #dialog>
      <dialog-over :open-or-close-flag="itemFlag">
        <dict v-if="itemFlag"  :judgeComponent="true" :hasParentDict="false"  :parentDictGroupProp="parentRow"  @componentBack="itemClose"/>
      </dialog-over>
    </template>
  </commonTable>
</template>

<style scoped lang="scss">
</style>
