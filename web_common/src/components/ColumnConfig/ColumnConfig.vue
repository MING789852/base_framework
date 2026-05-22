<script setup lang="ts">

import {computed, onMounted, ref, watch} from "vue";
import { VueDraggable } from 'vue-draggable-plus'
import {cloneDeep, isNullOrUnDef} from "@pureadmin/utils";
import common from "@/utils/common";
import columnConfigApi from "@/api/columnConfigApi";
import {message} from "@/utils/message";
import {useI18n} from 'vue-i18n'
import i18nUtil from "@/utils/i18nUtil";
const { t } = useI18n();

interface ColumnConfig {
  //组名称
  // groupName: string,
  //是否可排序
  sortableEdit?: boolean,
  //初始化
  initFn?:()=>void,
  //标题
  title?:string,
  //初始化时是否自动从数据库读取列配置(自动加载列配置，适合列配置已固定，不适合动态列配置)
  initLoadDataBase?: boolean,
  //是否存储数据库
  saveDataBase?: boolean,
  //全局配置(全部用户共用一个配置,非一个用户一个配置)
  global?: boolean,
}
const props = withDefaults(defineProps<ColumnConfig>(), {
  sortableEdit: false,
  title: '',
  saveDataBase: true,
  global: true,
  initLoadDataBase: true
})
const titleLocale = computed(()=>{
  if (props.title){
    return props.title
  }
  return  t('columnConfig.title')
})

const groupName = defineModel<string>('groupName',{required: true})
const showFlag = defineModel<boolean>('showFlag',{required: true})
const defaultColumnsDataProp = defineModel<ColumnDefine[]>("defaultColumns",{required:false})
const columnsDataProp = defineModel<ColumnDefine[]>("columns",{required:true})
const columnsData = computed({
  get() {
    let cloneColumns:ColumnDefine[]=cloneDeep(columnsDataProp.value)
    cloneColumns.forEach((item)=>{
      if (isNullOrUnDef(item['show'])){
        item['show'] = true
      }
      if (isNullOrUnDef(item['fixed'])){
        item['fixed'] = false
      }
      if (isNullOrUnDef(item['sortable'])){
        item['sortable'] = false
      }
    })
    return cloneColumns
  },
  set(value) {
    columnsDataProp.value = value
  }
})
const emits=defineEmits(['save'])



const loadColumnsConfig = async (defaultColumns?:ColumnDefine[],groupNameParams?:string) => {
  //加载列配置
  let data = {
    defaultColumns: isNullOrUnDef(defaultColumns)?columnsData.value:defaultColumns,
    groupName: isNullOrUnDef(groupNameParams)?groupName.value:groupNameParams,
    global: props.global
  }
  let configRes = await common.handleRequestApi(columnConfigApi.getColumnPropsConfig(data))
  columnsData.value = configRes.data
  return configRes.data
}


onMounted(() => {
  if (!isNullOrUnDef(props.initFn)) {
    props.initFn()
  } else {
    if (props.initLoadDataBase){
      loadColumnsConfig()
    }
  }
})

watch([groupName], (newValue, oldValue) => {
  console.log(`列配置groupName变动${oldValue}->${newValue}`)
  loadColumnsConfig()
})

const reset = () => {
  common.showMsgDialog('是否还原默认列配置').then(()=>{
    let data = {
      groupName:groupName.value,
      global: props.global
    }
    common.handleRequestApi(columnConfigApi.resetColumnPropsConfig(data)).then(()=>{
      message('操作成功',{type:'success'})
      columnsData.value = defaultColumnsDataProp.value
      emits('save',defaultColumnsDataProp.value)
      showFlag.value = false
    })
  })
}
const save = ()=>{
  if (props.saveDataBase){
    let cloneConfig = cloneDeep(columnsData.value)
    let data = {
      defaultColumns:cloneConfig,
      groupName:groupName.value,
      global: props.global
    }
    common.handleRequestApi(columnConfigApi.saveColumnPropsConfig(data)).then(()=>{
      message('操作成功',{type:'success'})
      columnsData.value = cloneConfig
      emits('save',cloneConfig)
      showFlag.value = false
    })
  }else {
    emits('save',columnsData.value)
    showFlag.value = false
  }
}

const showChange = (value:any,row:any)=>{
  let children=row['children'] as ColumnDefine[]
  if (!isNullOrUnDef(children)){
    children.forEach((item)=>{
      item.show = value
      //递归调用子项
      showChange(value,item)
    })
  }
}
const fixedChange = (value:any,row:any) => {
  let children=row['children'] as ColumnDefine[]
  if (!isNullOrUnDef(children)){
    children.forEach((item)=>{
      item.fixed = value
      //递归调用子项
      fixedChange(value,item)
    })
  }
}

//子项列配置
const childrenColumnConfigFlag = ref(false)
const childrenColumn = ref([])
const childrenTitle = ref('')
const childrenColumnConfigRef = ref()
let saveChildrenColumnConfig: (children:ColumnDefine[]) => void = ()=>{}
const childrenColumnConfig = (row:any)=>{
  childrenTitle.value = row['label'] + titleLocale.value
  childrenColumn.value = row['children']
  childrenColumnConfigFlag.value = true
  saveChildrenColumnConfig = (childrenList:ColumnDefine[])=>{
    //判断子项是否有显示,有一个或一个以上的子项显示则显示父项
    let parentShow = false
    for (let i = 0;i<childrenList.length;i++){
      if (childrenList[i].show){
        parentShow = true
        break
      }
    }
    row['children'] = childrenList
    row['show'] = parentShow
  }
}

const getLabelName=(item:ColumnDefine)=>{
  return i18nUtil.getI18NLocaleValue(item.label,item.i18nLocale)
}

defineExpose({
  loadColumnsConfig,
  columnsData
})
</script>

<template>
  <div>
    <ColumnConfig v-if="childrenColumnConfigFlag" ref="childrenColumnConfigRef"
                  v-model:show-flag="childrenColumnConfigFlag"
                  v-model:columns="childrenColumn" :title="childrenTitle"
                  group-name="childrenList"
                  :init-load-data-base="false"
                  :save-data-base="false"
                  @save="saveChildrenColumnConfig"/>

    <el-dialog v-model="showFlag" style="font-size: 12px;" destroy-on-close :title="titleLocale" append-to-body width="800" top="5vh">
      <template #default>
        <VueDraggable v-model="columnsData" :animation="150" target="tbody">
          <el-table
              element-loading-text="加载中..."
              :data="columnsData"
              height="600"
              :border="false">
            <el-table-column header-align="center" align="center" :label="$t('columnConfig.columns.columnName')">
              <template #default="scope">
                {{getLabelName(scope.row)}}
              </template>
            </el-table-column>
            <el-table-column header-align="center" align="center" :label="$t('columnConfig.columns.columnWidth')" width="120">
              <template #default="scope">
                <el-input v-model="scope.row['width']"/>
              </template>
            </el-table-column>
            <el-table-column header-align="center" align="center" :label="$t('columnConfig.columns.judgeShow')" width="120">
              <template #default="scope">
                <el-checkbox v-model="scope.row['show']" @change="(checkboxValue)=>{showChange(checkboxValue,scope.row)}"/>
              </template>
            </el-table-column>
            <el-table-column header-align="center" align="center" :label="$t('columnConfig.columns.judgeFixed')" width="120">
              <template #default="scope">
                <el-checkbox v-model="scope.row['fixed']" @change="(checkboxValue)=>{fixedChange(checkboxValue,scope.row)}"/>
              </template>
            </el-table-column>
            <el-table-column v-if="sortableEdit" header-align="center" align="center" :label="$t('columnConfig.columns.judgeSort')" width="120">
              <template #default="scope">
                <el-checkbox v-model="scope.row['sortable']"/>
              </template>
            </el-table-column>
            <el-table-column header-align="center" align="center" :label="$t('columnConfig.columns.subItem')" width="120">
              <template #default="scope">
                <div v-if="!isNullOrUnDef(scope.row['children'])">
                  <el-button size="small" @click="childrenColumnConfig(scope.row)">{{$t('columnConfig.buttons.config')}}</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </VueDraggable>
      </template>

      <template #footer>
        <div class="dialog-footer">
          <el-button  @click="showFlag = false">{{$t('columnConfig.buttons.cancel')}}</el-button>
          <el-button  v-if="!isNullOrUnDef(defaultColumnsDataProp)" type="warning" @click="reset">
            {{$t('columnConfig.buttons.reset')}}
          </el-button>
          <el-button  type="primary" @click="save">
            {{$t('columnConfig.buttons.save')}}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">

</style>