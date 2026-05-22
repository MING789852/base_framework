<template>
    <card-container :show-footer="false">
      <template #header>
        <div style="display: flex;justify-content: space-between">
          <el-button-group>
            <el-button v-if="judgeComponent" class="font-bold" size="small" type="primary" @click="componentBack">{{$t('commonButtons.backFn')}}</el-button>
            <el-button v-if="judgeComponent" class="font-bold" size="small" type="primary" style="font-weight: bold" @click="check">{{$t('commonButtons.selectedFn')}}</el-button>
            <el-button class="font-bold" size="small" type="primary" @click="queryFn">{{$t('commonButtons.queryFn')}}</el-button>
            <el-button class="font-bold" size="small" type="primary" @click="refreshFn">{{$t('commonButtons.refreshFn')}}</el-button>
            <el-button class="font-bold" size="small" type="primary" @click="initFn">{{$t('deptManager.initDeptFn')}}</el-button>
          </el-button-group>

          <div style="display: flex;justify-content: flex-end;font-weight: bolder;color: red">
            {{$t('deptManager.currentViewDept')}} {{`【${currentDeptName}】`}}
          </div>
        </div>
      </template>
      <div class="w-full h-full flex gap-6">
        <div class="basis-1/2 h-full xm-card p-4">
          <flex-full-scroll-container>
            <el-scrollbar height="100%">
              <el-tree
                  ref="treeRef"
                  :data="treeData"
                  check-strictly
                  :show-checkbox="judgeComponent"
                  node-key="id"
                  :default-expanded-keys="expandedData"
                  :default-checked-keys="selectData"
                  :highlight-current="true"
                  :props="defaultProps"
                  :filter-node-method="filterNode"
              >
                <template #default="{ node, data }">
                  <div style="display: flex;justify-content: space-between;width: 100%">
                    <div>{{ node.label }}</div>
                    <div v-if="!judgeComponent">
                      <a v-if="data.level!==1" style="color: #409EFF" @click.stop="checkDept(node, data)">{{$t('deptManager.viewStaffFn')}}</a>
                      <a style="color: #409EFF;margin-left: 3px" @click.stop="syncUser(node, data)">{{$t('deptManager.syncDeptStaffFn')}}</a>
                      <a style="color: #409EFF;margin-left: 3px" @click.stop="assignRoleByDept(node, data)">{{$t('deptManager.assignDepartmentRolesFn')}}</a>
                      <a style="color: #409EFF;margin-left: 3px" @click.stop="assignRoleByDeptUser(node, data)">{{$t('deptManager.assignUserRolesFn')}}</a>
                    </div>
                  </div>
                </template>
              </el-tree>
            </el-scrollbar>
          </flex-full-scroll-container>
        </div>
        <div class="basis-1/2">
          <div class="flex flex-col h-full w-full gap-2">
            <div class="basis-1/2">
              <common-table ref="userCommonTableRef" :table-type="'action'"  :columns="userColumns"
                            :table-fn="userTableFn" :show-header="false"
                            :show-page="false" :show-selection="false">
                <template #column>
                  <el-table-column header-align="center" align="center" :label="$t('common.operation')" >
                    <template #default="scope">
                      <a style="cursor: pointer;color: #409EFF" @click="assignRoleByUser(scope.row)">{{$t('deptManager.assignUserRolesFn')}}</a>
                    </template>
                  </el-table-column>
                </template>
              </common-table>
            </div>
            <div class="basis-1/2">
              <common-table ref="roleCommonTableRef" :table-type="'action'" :columns="roleColumns"
                            :table-fn="roleTableFn" :show-header="false"
                            :show-page="false" :show-selection="false">
                <template #column>
                  <el-table-column header-align="center" align="center"  :label="$t('common.operation')" >
                    <template #default="scope">
                      <a style="cursor: pointer;color: #409EFF" @click="unRelDeptAndRole(scope.row)">{{$t('deptManager.unbindFn')}}</a>
                    </template>
                  </el-table-column>
                </template>
              </common-table>
            </div>
          </div>
        </div>
      </div>
    </card-container>
</template>

<script setup lang="tsx">
import {onMounted, ref, useTemplateRef} from "vue";
import systemDeptApi from "@/api/systemDeptApi";
import {ElTree} from "element-plus";
import ColumnTypeEnum from "@/enums/ColumnTypeEnum";
import QueryTypeEnum from "@/enums/QueryTypeEnum";
import common from "@/utils/common";
import CommonTable from "@/components/table/commonTable.vue";
import TableFnClass from "@/class/TableFnClass";
import systemRoleApi from "@/api/systemRoleApi";
import {isNullOrUnDef} from "@pureadmin/utils";
import CardContainer from "@/components/CardContainer/CardContainer.vue";
import FlexFullScrollContainer from "@/components/FlexFullScrollContainer/FlexFullScrollContainer.vue";
import systemAction from "@/views/system/util/systemAction"

import {useI18n} from 'vue-i18n'
const {t} = useI18n()

const treeRef = ref<InstanceType<typeof ElTree>>()
const defaultProps = {
  children: 'children',
  label: 'name',
  isLeaf: 'isLeaf'
}

defineOptions({
  name: "system-dept"
});

const props=defineProps({
  judgeComponent: {type: Boolean, default: false},
  checkList: {type: Array<any>, default: []},
  multiCheck: {type: Boolean, default: false}
})
const emits = defineEmits(['componentBack', 'check'])
const selectData = ref([])
const expandedData = ref([])
const judgeComponent = ref(props.judgeComponent)

onMounted(() => {
  if (judgeComponent.value === true){
    expandedData.value = ['1',...props.checkList]
    selectData.value = props.checkList
  } else {
    expandedData.value = ['1']
    selectData.value = []
  }
  //加载数据
  getData()
})


//部门用户查询
const userCommonTableRef = useTemplateRef<InstanceType<typeof CommonTable>>('userCommonTableRef')
const userColumns = ref<Array<ColumnDefine>>([
  {fixed: true, label: "账号", prop: "userName",i18nLocale:{en:'User Name'}, type: ColumnTypeEnum.COMMON},
  {fixed: true, label: "部门用户", prop: "nickName",i18nLocale:{en:'Nick Name'}, type: ColumnTypeEnum.COMMON},
  {fixed: true, label: "所属部门", prop: "deptName",i18nLocale:{en:'Department'}, type: ColumnTypeEnum.COMMON}
])
const userTableFn = new TableFnClass()
userTableFn.initFn = () => {}


//部门角色查询
const roleCommonTableRef = useTemplateRef<InstanceType<typeof CommonTable>>('roleCommonTableRef')
const roleColumns = ref<Array<ColumnDefine>>([
  {fixed: true, label: "部门角色编码", prop: "roleCode",i18nLocale:{en:'Department Role Code'}, type: ColumnTypeEnum.COMMON},
  {fixed: true, label: "部门角色名称", prop: "roleName",i18nLocale:{en:'Department Role Name'}, type: ColumnTypeEnum.COMMON},
  {fixed: true, label: "所属部门", prop: "deptName",i18nLocale:{en:'Department'}, type: ColumnTypeEnum.COMMON}
])
const roleTableFn = new TableFnClass()
roleTableFn.initFn = () => {}

//查看部门用户和角色
let currentCheckDeptId=''
const getDeptInfo = () => {
  if (!common.isStrBlank(currentCheckDeptId)){
    common.handleRequestApi(systemDeptApi.findInfoByDeptId(currentCheckDeptId)).then((res:HttpResult)=>{
      userCommonTableRef.value.tableData = res.data.deptAndUserVoList
      roleCommonTableRef.value.tableData = res.data.deptAndRoleVoList
    })
  }
}
const checkDeptByDeptId = (deptId) => {
  currentCheckDeptId = deptId
  getDeptInfo()
}

const treeData = ref<Array<any>>([]);
const currentDeptName = ref('')
const checkDept = (node, data) => {
  currentDeptName.value = data.name
  checkDeptByDeptId(data.id)
}
const syncUser = (node, data) => {
  common.handleRequestApi(systemDeptApi.createTcUserWithDeptId([data.id]),{showSuccessMsg:true}).then(()=>{
    checkDeptByDeptId(data.id)
  })
}
const assignRoleByUser = async (row) => {
  systemAction.assignRoleByUser(row['userId'],row['nickName'])
}
const assignRoleByDept = async (node, data) => {
  let assignRoleByDeptDict = {}
  const assignRoleByDeptData = ref({})
  assignRoleByDeptData.value['deptName'] = data.name
  const assignRoleByDeptColumns:Array<DetailColumnDefine> = [
    {prop: "deptName", label: "部门名称",i18nLocale:{en:'Department'}, disabled: true, type: QueryTypeEnum.INPUT, placeholder: ''},
    {prop: "roleList", label: "角色列表",i18nLocale:{en:'Role List'}, type: QueryTypeEnum.MULTIPLE_OPTION, placeholder: ''}
  ];
  //获取角色列表
  let roleListRes: HttpResult = await common.handleRequestApi(systemRoleApi.getRoleList())
  let roleList: Array<any> = roleListRes.data
  if (!isNullOrUnDef(roleList)) {
    assignRoleByDeptDict['roleList'] = roleList.reduce((dict, item) => {
      dict[item.id] = item.roleName
      return dict
    }, {})
  }
  //获取部门已有角色
  let deptRoleListRes: HttpResult = await common.handleRequestApi(systemDeptApi.getDeptRoleByDeptId(data.id))
  let deptRoleList: Array<any> = deptRoleListRes.data
  if (!isNullOrUnDef(deptRoleList)) {
    assignRoleByDeptData['roleList'] = deptRoleList.map((item) => item.id)
  }
  let params:OpenInputDialogDefine = {
    columns: assignRoleByDeptColumns,
    dictMapping:assignRoleByDeptDict,
    defaultValue:assignRoleByDeptData,
    callBack: (result) => {
      let propData: any = result.data
      if (isNullOrUnDef(propData.roleList)) {
        propData.roleList = []
      }
      common.handleRequestApi(systemDeptApi.allocateRoleToDept(data.id,propData.roleList),{showSuccessMsg:true}).then(()=>{
        getDeptInfo()
        result.done()
      })
    }
  }
  common.openInputDialog(params)
}
const assignRoleByDeptUser = async (node, data) => {
  let assignRoleByDeptDict = {}
  const assignRoleByDeptData = ref({})
  assignRoleByDeptData.value['deptName'] = data.name
  const assignRoleByDeptColumns:Array<DetailColumnDefine> = [
    {prop: "deptName", label: "部门名称",i18nLocale:{en:'Department'}, disabled: true, type: QueryTypeEnum.INPUT, placeholder: ''},
    {prop: "roleList", label: "角色列表",i18nLocale:{en:'Role List'}, type: QueryTypeEnum.MULTIPLE_OPTION, placeholder: ''}
  ];
  //获取角色列表
  let roleListRes: HttpResult = await common.handleRequestApi(systemRoleApi.getRoleList())
  let roleList: Array<any> = roleListRes.data
  if (!isNullOrUnDef(roleList)) {
    assignRoleByDeptDict['roleList'] = roleList.reduce((dict, item) => {
      dict[item.id] = item.roleName
      return dict
    }, {})
  }
  let params:OpenInputDialogDefine = {
    columns: assignRoleByDeptColumns,
    dictMapping:assignRoleByDeptDict,
    defaultValue:assignRoleByDeptData,
    callBack: (result) => {
      let propData: any = result.data
      if (isNullOrUnDef(propData.roleList)) {
        propData.roleList = []
      }
      common.handleRequestApi(systemDeptApi.allocateRoleToDeptUser(data.id,propData.roleList),{showSuccessMsg:true}).then(()=>{
        result.done()
      })
    }
  }
  common.openInputDialog(params)
}
const unRelDeptAndRole = (row) => {
  let roleId = row['roleId']
  let deptId = row['deptId']
  common.handleRequestApi(systemDeptApi.unRelDeptAndRole(deptId,roleId),{showSuccessMsg:true}).then(()=>{
    getDeptInfo()
  })
}

const getData = () => {
  common.handleRequestApi(systemDeptApi.selectByList({})).then(res=>{
    treeData.value = res.data
  })
}

const filterNode = (value: string, data: any) => {
  let reg = new RegExp('.*'+value+'.*','i')
  return reg.test(data.name)
}
const check = () => {
  let data = treeRef.value.getCheckedNodes(false)
  if (data.length===0){
    return common.showMsgTip('selectAction')
  }
  if (props.multiCheck===false){
    if (data.length !== 1) {
      return common.showMsgTip('selectOneAction')
    }
  }
  emits('check',data)
}
const componentBack = () => {
  emits('componentBack')
}
let deptQueryData = ref({name: ""})
const queryFn = () => {
  const columnDefines:Array<DetailColumnDefine> = [
    {prop: "name", label: "部门名称", type: QueryTypeEnum.INPUT}
  ];
  let params:OpenInputDialogDefine = {
    columns: columnDefines,
    defaultValue: deptQueryData,
    footerButtons: [
      {
        label: t('commonButtons.initQueryFn'),
        text: true,
        bg: true,
        type: "warning",
        btnClick: () => {
          deptQueryData.value.name = ''
        }
      }
    ],
    callBack: (result) => {
      let searchText = result.data.name
      if (!common.isStrBlank(searchText)){
        treeRef.value.filter(searchText)
      }else {
        getData()
      }
      result.done()
    }
  }
  common.openInputDialog(params)
}
const refreshFn = () => {
  deptQueryData.value.name=''
  getData()
}
const initFn = () => {
  common.handleRequestApi(systemDeptApi.initDept(),{showSuccessMsg:true}).then(()=>{
    refreshFn()
  })
}
</script>

<style scoped lang="scss">
</style>
