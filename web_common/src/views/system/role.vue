<template>
  <common-table ref="commonTableRef"  :columns="columns"
                :queryColumns="queryColumns" :queryInHeader="false" :dictList="dictMapping"
                :api="systemRoleApi" :tableFn="tableFn" :table-button="tableButton">
    <template #column>
      <el-table-column header-align="center" align="center" :label="$t('common.operation')" >
        <template #default="scope">
          <a style="cursor: pointer;color: #409EFF" @click="assignedDept(scope.row)">{{$t('roleManager.deptFn')}}</a>
          <a style="cursor: pointer;color: #409EFF;margin-left: 5px" @click="assignedUser(scope.row)">{{$t('roleManager.userFn')}}</a>
          <a style="cursor: pointer;color: #409EFF;margin-left: 5px" @click="assignRouters(scope.row)">{{$t('roleManager.assignRouteFn')}}</a>
          <a style="cursor: pointer;color: #409EFF;margin-left: 5px" @click="assignRouterAction(scope.row)">{{$t('roleManager.assignRouteOperateFn')}}</a>
        </template>
      </el-table-column>
    </template>
    <template #dialog>
      <el-dialog v-model="assignRouterActionFlag" destroy-on-close fullscreen append-to-body title="角色分配用户操作">
        <router-action-ref :role="assignRouterActionData" @finish="finishAssignRouterActionData"/>
      </el-dialog>
      <el-dialog v-model="assignedUserDialogFlag" destroy-on-close fullscreen append-to-body>
        <common-table v-if="assignedUserDialogFlag" ref="assignedUserCommonTableRef" :table-type="'action'" :api="systemRoleApi" :columns="assignedUserColumns"
                      :table-button="assignedUserTableButton" :table-fn="assignedUserTableFn" :query-columns="assignedUserColumns"
                      :show-selection="false" :query-in-header="false">
          <template #button_end>
            <el-button  class="font-bold" size="small" type="primary" @click="roleAddUser">{{$t('roleManager.addUser')}}</el-button>
            <el-button  class="font-bold" size="small" type="primary" @click="unRelUserAndRoleAll">{{$t('roleManager.unbindAllFn')}}</el-button>
            <el-button  class="font-bold" size="small" type="primary" @click="exportRoleUsersExcel">{{$t('commonButtons.exportExcelFn')}}</el-button>
          </template>
          <template #column>
            <el-table-column header-align="center" align="center" :label="$t('common.operation')" >
              <template #default="scope">
                <a style="cursor: pointer;color: #409EFF" @click="unRelUserAndRole(scope.row)">{{$t('roleManager.unbindFn')}}</a>
              </template>
            </el-table-column>
          </template>
        </common-table>
      </el-dialog>
      <el-dialog v-model="assignedDeptDialogFlag" destroy-on-close fullscreen append-to-body>
        <common-table v-if="assignedDeptDialogFlag" ref="assignedDeptCommonTableRef" :table-type="'action'" :api="systemRoleApi" :columns="assignedDeptColumns"
                      :table-button="assignedDeptTableButton" :table-fn="assignedDeptTableFn" :query-columns="assignedDeptColumns"
                      :show-selection="false" :query-in-header="false">
          <template #button_end>
            <el-button  class="font-bold" size="small" type="primary" @click="roleAddDept">{{$t('roleManager.addDeptFn')}}</el-button>
            <el-button  class="font-bold" size="small" type="primary" @click="unRelDeptAndRoleAll">{{$t('roleManager.unbindAllFn')}}</el-button>
          </template>
          <template #column>
            <el-table-column header-align="center" align="center" :label="$t('common.operation')" >
              <template #default="scope">
                <a style="cursor: pointer;color: #409EFF" @click="unRelDeptAndRole(scope.row)">{{$t('roleManager.unbindFn')}}</a>
              </template>
            </el-table-column>
          </template>
        </common-table>
      </el-dialog>
    </template>
  </common-table>
</template>

<script setup lang="tsx">
import {ref, onMounted, useTemplateRef} from "vue";
import {addDialog, closeDialog, type DialogOptions,} from "@/components/ReDialog";
import common from '@/utils/common'
import menu from '@/views/system/menu.vue';
import systemRoleApi from "@/api/systemRoleApi";
import ColumnTypeEnum from "@/enums/ColumnTypeEnum";
import QueryTypeEnum from "@/enums/QueryTypeEnum";
import CommonTable from "@/components/table/commonTable.vue";
import TableFnClass from "@/class/TableFnClass";
import QueryConditionEnum from "@/enums/QueryConditionEnum";
import routerActionRef from '@/views/system/routerAction/routerActionRef.vue'
import systemUserApi from "@/api/systemUserApi";
import systemDeptApi from "@/api/systemDeptApi";

defineOptions({
  name: "system-role"
});
const tableFn = new TableFnClass()
const tableButton = ref<CommonTableButton>({
  queryFn: true,
  addFn: true,
  saveFn: true,
  deleteFn: true,
  refreshFn: true,
  initQueryFn: false,
  exportExcelFn: false
})
let commonTableRef = ref<CommonTableType>(null)
const columns = ref<Array<ColumnDefine>>([
  {prop: "roleCode", label: "角色编码",i18nLocale:{en:'Role Code'}, width: 200, type: ColumnTypeEnum.EDIT_INPUT},
  {prop: "roleName", label: "角色名称",i18nLocale:{en:'Role Name'}, type: ColumnTypeEnum.EDIT_INPUT}
])
const queryColumns = ref<Array<ColumnDefine>>([
  {prop: "roleCode", label: "角色编码",i18nLocale:{en:'Role Code'}, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "roleName", label: "角色名称",i18nLocale:{en:'Role Name'}, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE}
])
const dictMapping = ref({
  judgeEnable: {
    1:'可用',
    0:'禁用'
  }
})
onMounted(() => {
  //加载数据
  commonTableRef.value.getData()
})


const assignedRoleId = ref('')
/*
角色关联用户
 */
const assignedUserDialogFlag = ref(false)
const assignedUser = (row) => {
  assignedRoleId.value = row.id
  assignedUserDialogFlag.value = true
}
const assignedUserCommonTableRef = useTemplateRef<InstanceType<typeof CommonTable>>('assignedUserCommonTableRef')
const assignedUserTableFn = new TableFnClass()
const assignedUserTableButton = ref<CommonTableButton>({
  queryFn: true,
  addFn: false,
  saveFn: false,
  deleteFn: false,
  refreshFn: false,
  initQueryFn: true,
  exportExcelFn: false
})
const assignedUserColumns = ref<Array<ColumnDefine>>([
  {label: "用户名称", prop: "nickName",i18nLocale:{en:'Nick Name'}, type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {label: "用户账号", prop: "userName",i18nLocale:{en:'User Name'},type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {label: "工号", prop: "jobNumber",i18nLocale:{en:'Employee ID'},type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE}
])
assignedUserTableFn.getData = () => {
  common.handleRequestApi(systemRoleApi.selectUserPageByRoleId(assignedRoleId.value,assignedUserCommonTableRef.value.query))
    .then((res:HttpResult)=>{
      common.handleResponsePage(assignedUserCommonTableRef.value,res.data)
    })
}
const roleAddUser = async () => {
  let userIdAndNickNameRes = await common.handleRequestApi(systemUserApi.getUserIdAndNickNameMapping())
  let columns: Array<DetailColumnDefine> = [
    {prop: 'userIdList', label: '用户列表',i18nLocale:{en:'User List'}, type: QueryTypeEnum.MULTIPLE_OPTION, disabled: false},
  ]
  let dictMapping = ref({
    userIdList: userIdAndNickNameRes.data
  })
  let params:OpenInputDialogDefine = {
    columns: columns,
    dictMapping: dictMapping,
    callBack: (result) => {
      common.handleRequestApi(systemRoleApi.roleAddUser(assignedRoleId.value,result.data.userIdList),{showSuccessMsg:true}).then(() => {
        assignedUserCommonTableRef.value.getData()
        result.done()
      })
    }
  }
  common.openInputDialog(params)
}
const unRelUserAndRole = (row) => {
  common.showMsgDialog('是否确认解除').then(()=>{
    common.handleRequestApi(systemRoleApi.unRelUserAndRole(assignedRoleId.value,row.userId),{showSuccessMsg:true})
        .then(()=>{
          assignedUserCommonTableRef.value.getData()
        })
  })
}
const unRelUserAndRoleAll = () => {
  common.showMsgDialog('是否确认解除').then(()=>{
    common.handleRequestApi(systemRoleApi.unRelUserAndRoleAll(assignedRoleId.value,assignedUserCommonTableRef.value.query),{showSuccessMsg:true})
        .then(()=>{
          assignedUserCommonTableRef.value.getData()
        })
  })
}
const exportRoleUsersExcel = () => {
  let data = {
    roleId:assignedRoleId.value,
    queryData: assignedUserCommonTableRef.value.query,
    columnPropsList:assignedUserColumns.value
  }
  common.handleExportExcel(systemRoleApi.exportRoleUsersExcel(data))
}

/*
角色关联部门
 */
const assignedDeptDialogFlag = ref(false)
const assignedDept = (row)=>{
  assignedRoleId.value = row.id
  assignedDeptDialogFlag.value = true
}
const assignedDeptCommonTableRef = useTemplateRef<InstanceType<typeof CommonTable>>('assignedDeptCommonTableRef')
const assignedDeptTableFn = new TableFnClass()
const assignedDeptTableButton = ref<CommonTableButton>({
  queryFn: true,
  addFn: false,
  saveFn: false,
  deleteFn: false,
  refreshFn: false,
  initQueryFn: true,
  exportExcelFn: false
})
const assignedDeptColumns = ref<Array<ColumnDefine>>([
  {label: "部门ID", prop: "deptId",i18nLocale:{en:'Department ID'},type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {label: "部门名称", prop: "deptName",i18nLocale:{en:'Department Name'}, type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {label: "父部门名称", prop: "parentDeptName",i18nLocale:{en:'Parent Department Name'}, type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE}
])
assignedDeptTableFn.getData = () => {
  common.handleRequestApi(systemRoleApi.selectDeptPageByRoleId(assignedRoleId.value,assignedDeptCommonTableRef.value.query))
      .then((res:HttpResult)=>{
        common.handleResponsePage(assignedDeptCommonTableRef.value,res.data)
      })
}
const roleAddDept = async () => {
  let deptTreeRes = await common.handleRequestApi(systemDeptApi.getDeptTree())
  let columns: Array<DetailColumnDefine> = [
    {prop: 'deptIdList', label: '部门列表',i18nLocale:{en:'Department List'}, type: QueryTypeEnum.TREE_SELECT}
  ]
  let dictMapping = ref({
    deptIdList: deptTreeRes.data
  })
  let defaultValue = ref({})
  let params:OpenInputDialogDefine = {
    columns: columns,
    dictMapping: dictMapping,
    defaultValue: defaultValue,
    callBack: (result) => {
      common.handleRequestApi(systemRoleApi.roleAddDept(assignedRoleId.value,result.data.deptIdList),{showSuccessMsg:true}).then(() => {
        assignedDeptCommonTableRef.value.getData()
        result.done()
      })
    }
  }
  common.openInputDialog(params)
}
const unRelDeptAndRole = (row) => {
  common.showMsgDialog('是否确认解除').then(()=>{
    common.handleRequestApi(systemRoleApi.unRelDeptAndRole(assignedRoleId.value,row.deptId),{showSuccessMsg:true})
        .then(()=>{
          assignedDeptCommonTableRef.value.getData()
        })
  })
}
const unRelDeptAndRoleAll = () => {
  common.showMsgDialog('是否确认解除').then(()=>{
    common.handleRequestApi(systemRoleApi.unRelDeptAndRoleAll(assignedRoleId.value,assignedDeptCommonTableRef.value.query),{showSuccessMsg:true})
        .then(()=>{
          assignedDeptCommonTableRef.value.getData()
        })
  })
}
/*
角色分配菜单
 */
const assignRouterData = ref([])
const assignRouters = async (row) => {
  let res: HttpResult = await common.handleRequestApi(systemRoleApi.getRouterIdListByRole(row))
  assignRouterData.value = res.data
  let options: DialogOptions = {
    fullscreen: true,
    title: "分配菜单",
    hideFooter: true,
    props: {
      judgeComponent: true,
      checkList: assignRouterData,
      multiCheck: true,
      closeDialogFn: () => {
        closeDialog(options, 0)
      },
      receiveFn:  (checkData) => {
        let data = {
          tcRole: row,
          routerList: checkData
        }
        common.handleRequestApi(systemRoleApi.saveRoleRouterRel(data),{showSuccessMsg:true}).then(()=>{
          closeDialog(options, 0)
        })
      }
    },
    contentRenderer: () => menu
  }
  addDialog(options)
}
/*
角色分配菜单操作
 */
const assignRouterActionData = ref({})
const assignRouterActionFlag = ref(false)
const assignRouterAction = (row)=>{
  assignRouterActionData.value = row
  assignRouterActionFlag.value = true
}
const finishAssignRouterActionData = () => {
  assignRouterActionFlag.value = false
}
</script>

<style scoped lang="scss">
</style>
