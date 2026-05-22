<template>
  <common-table ref="commonTableRef"  :columns="columns" save-or-update-type="onDialog"
                :queryColumns="queryColumns" :queryInHeader="false" :dictList="dictMapping"
                :api="systemUserApi" :tableFn="tableFn" :table-button="tableButton">
    <template #button_end>
      <el-button class="font-bold" size="small" type="primary" @click="changeEnableFn(0)">{{$t('userManager.disableFn')}}</el-button>
      <el-button class="font-bold" size="small" type="primary" @click="changeEnableFn(1)">{{$t('userManager.enableFn')}}</el-button>
      <el-button v-if="common.authActionCode('viewPassword')" class="font-bold" size="small" type="primary" @click="viewPassword">{{$t('userManager.viewPasswordFn')}}</el-button>
      <el-button v-if="common.authActionCode('currentLoginUser')" class="font-bold" size="small" type="primary" @click="currentLoginUser">{{$t('userManager.currentLoginUserFn')}}</el-button>
      <el-button v-if="common.authActionCode('resetLoginTry')" class="font-bold" size="small" type="primary" @click="resetLoginTry">{{$t('userManager.resetLoginAttemptsFn')}}</el-button>
    </template>
    <template #column>
      <el-table-column header-align="center" align="center" :label="$t('userManager.operationTitle')" >
        <template #default="scope">
          <a style="cursor: pointer;color: #409EFF" @click="assignRoleByUser(scope.row)">{{$t('userManager.assignUserRolesFn')}}</a>
        </template>
      </el-table-column>
    </template>
    <template #dialog>
      <el-dialog v-model="loginDetailFlag" destroy-on-close append-to-body fullscreen>
        <common-table ref="loginDetailCommonTableRef"
                      :columns="loginDetailColumns"
                      :query-columns="loginDetailQueryColumns"
                      :query-in-header="true"
                      height="76vh" :dictList="dictMapping" :show-page="false"
                      :tableFn="loginDetailTableFn" :table-button="loginDetailTableButton">
          <template #header_right>
            <div class="text-[20px] text-red-600">
              {{$t('common.total')}} {{`【${loginUserCount}】`}}
            </div>
          </template>
          <template #column>
            <el-table-column header-align="center" align="center" :label="$t('userManager.operationTitle')" >
              <template #default="scope">
                <div class="flex gap-2 w-full justify-center">
                  <el-link :underline="'never'" type="primary" style="font-size: 12px" class="text-nowrap" @click="viewRequestAction(scope.row)">{{$t('userManager.operationLogFn')}}</el-link>
                  <el-link :underline="'never'" type="danger" style="font-size: 12px" class="text-nowrap" @click="logout(scope.row)">{{$t('userManager.forceLogoutFn')}}</el-link>
                </div>
              </template>
            </el-table-column>
          </template>
          <template #dialog>
            <el-drawer v-model="requestActionFlag" size="50%" append-to-body>
              <template #header>
                <div class="flex justify-between items-center">
                  <div style="font-size: 18px;font-weight: bolder;color: black">{{$t('userManager.operationLogTitle')}}</div>
                </div>
              </template>
              <actual-table
                v-model:table-data="requestActionData"
                :border="false"
                :columns="requestActionColumns"/>
            </el-drawer>
          </template>
        </common-table>
      </el-dialog>
    </template>
  </common-table>
</template>

<script setup lang="tsx">
import {ref, useTemplateRef} from "vue";
import common from '@/utils/common'
import systemUserApi from "@/api/systemUserApi";
import ColumnTypeEnum from "@/enums/ColumnTypeEnum";
import QueryTypeEnum from "@/enums/QueryTypeEnum";
import QueryConditionEnum from "@/enums/QueryConditionEnum";
import commonTable from "@/components/table/commonTable.vue";
import TableFnClass from "@/class/TableFnClass";
import systemAction from "@/views/system/util/systemAction"

import ActualTable from "@/components/table/actualTable/actualTable.vue";

defineOptions({
  name: "system-user"
});

const tableFn = new TableFnClass()
const tableButton = ref<CommonTableButton>({
  queryFn: true,
  addFn: true,
  editFn: true,
  refreshFn: true,
  deleteFn: true,
  initQueryFn: false,
  exportExcelFn: false
})
let commonTableRef = useTemplateRef<InstanceType<typeof commonTable>>('commonTableRef')
const columns = ref<Array<ColumnDefine>>([
  {prop: "username", label: "账号",i18nLocale:{en:'User Name'}, width: 150, type: ColumnTypeEnum.EDIT_INPUT},
  {prop: "nickName", label: "姓名",i18nLocale:{en:'Nick Name'}, type: ColumnTypeEnum.EDIT_INPUT},
  {prop: "judgeEnable", label: "是否可用",i18nLocale:{en:'Available'}, width: 100, type: ColumnTypeEnum.EDIT_OPTION},
  {prop: "jobNumber", label: "工号",i18nLocale:{en:'Employee ID'}, width: 250, type: ColumnTypeEnum.EDIT_INPUT},
  {prop: "userType", label: "用户类型",i18nLocale:{en:'User Type'}, width: 250, type: ColumnTypeEnum.DICT_COMMON},
  {prop: "email", label: "邮箱",i18nLocale:{en:'Email'}, width: 250, type: ColumnTypeEnum.EDIT_INPUT}
]);
const queryColumns = ref<Array<ColumnDefine>>([
  {prop: "username", label: "账号",i18nLocale:{en:'User Name'}, width: 150, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "nickName", label: "姓名",i18nLocale:{en:'Nick Name'}, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "judgeEnable", label: "是否可用",i18nLocale:{en:'Available'}, width: 100, query: true, queryType: QueryTypeEnum.OPTION, queryCondition: QueryConditionEnum.IN},
  {prop: "jobNumber", label: "工号",i18nLocale:{en:'Employee ID'}, width: 250, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "userType", label: "用户类型",i18nLocale:{en:'User Type'}, width: 250, query: true, queryType: QueryTypeEnum.OPTION, queryCondition: QueryConditionEnum.IN},
  {prop: "email",label: "邮箱",i18nLocale:{en:'Email'}, width: 250, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE}
]);
const dictMapping = ref({
  judgeEnable: {
    1:'可用',
    0:'禁用'
  }
})

tableFn.initFn = async () => {
  let res = await common.handleRequestApi(systemUserApi.getUserTypeMapping())
  dictMapping.value['userType'] = res.data
  //加载数据
  commonTableRef.value.getData()
}

/**
   登录详情
 */
const loginDetailTableFn = new TableFnClass()
const loginDetailTableButton = ref<CommonTableButton>({
  queryFn: true,
  addFn: false,
  saveFn: false,
  refreshFn: false,
  deleteFn: false,
  initQueryFn: true,
  exportExcelFn: false
})
let loginDetailCommonTableRef = ref<CommonTableType>(null)
const loginDetailColumns = ref<Array<ColumnDefine>>([
  ...[{prop: "loginTime", label: "登录时间", i18nLocale:{en:'Login Time'}, type: ColumnTypeEnum.COMMON}],
    ...columns.value
]);
const loginDetailQueryColumns = ref<Array<ColumnDefine>>([
  {prop: "searchText", label: "搜索", i18nLocale:{en:'Search'},query:true,queryType: QueryTypeEnum.INPUT,queryCondition: QueryConditionEnum.LIKE}
]);
const loginDetailFlag = ref(false)
const loginUserCount = ref(0)

loginDetailTableFn.initFn = ()=>{
  loginDetailCommonTableRef.value.getData()
}
loginDetailTableFn.getData = ()=>{
  let searchText = loginDetailCommonTableRef.value.query?.queryParams?.searchText??''
  common.handleRequestApi(systemUserApi.getAllLoginUser(searchText)).then(res=>{
    loginDetailCommonTableRef.value.tableData = res.data
    loginUserCount.value = res.data.length
  })
}

const viewPassword = ()=>{
  let list = commonTableRef.value.selectTableData
  if (list.length !== 1){
    return common.showMsgTip('selectOneAction')
  }
  common.handleRequestApi(systemUserApi.viewPassword(list[0])).then(res=>{
    common.showMsgDialog(res.data)
  })
}

const currentLoginUser = ()=>{
  loginDetailFlag.value = true
}

const resetLoginTry = () => {
  let list = commonTableRef.value.selectTableData
  if (list.length === 0){
    return common.showMsgTip('selectAction')
  }
  common.handleRequestApi(systemUserApi.resetLoginTry(list),{showSuccessMsg:true})
}

const requestActionData = ref([])
const requestActionFlag = ref(false)
const requestActionColumns = ref<Array<ColumnDefine>>([
  {prop: "url", label: "操作详情", i18nLocale:{en:'Operation Log'}, type: ColumnTypeEnum.COMMON},
  {prop: "actionTime", label: "操作时间", i18nLocale:{en:'Operation Time'}, type: ColumnTypeEnum.COMMON}]);
const viewRequestAction = (row)=>{
  common.handleRequestApi(systemUserApi.getRequestAction(row)).then(res=>{
    requestActionData.value = res.data
    requestActionFlag.value = true
  })
}
const logout = (row)=>{
  common.handleRequestApi(systemUserApi.removeLoginUser([row]),{showSuccessMsg:true}).then(()=>{
    loginDetailCommonTableRef.value.getData()
  })
}

/**
 * 页面事件
 */
const assignRoleByUser = async (row) => {
  systemAction.assignRoleByUser(row['id'],row['nickName'])
}

const changeEnableFn = (judgeEnable) => {
  if(common.isEmptyArr(commonTableRef.value.selectTableData)){
    common.showMsgTip('selectAction')
  } else {
    let data = {
      judgeEnable: judgeEnable,
      tcUserList: commonTableRef.value.selectTableData
    }
    common.handleRequestApi(systemUserApi.changeEnable(data),{showSuccessMsg:true}).then(()=>{
      commonTableRef.value.getData()
    })
  }
}
</script>

<style scoped lang="scss">
</style>
