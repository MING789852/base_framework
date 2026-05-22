<template>
  <common-table ref="commonTableRef"  :columns="columns"
                :queryColumns="columns" save-or-update-type="onDialog"
                :queryInHeader="false"
                :query-with-condition="true"
                :dictList="dictMapping" :dict-tag-mapping="dictTagMapping"
                :tableFn="tableFn"
                :table-button="tableButton">
    <template #button_end>
      <el-button type="primary" size="small" @click="viewFile">查看文件</el-button>
      <el-button type="primary" size="small" @click="downloadFile">下载文件</el-button>
      <el-button type="primary" size="small" @click="viewPublicFileUrl">文件链接</el-button>
    </template>
  </common-table>
</template>

<script setup lang="tsx">
import {ref, useTemplateRef} from "vue";
import {message} from "@/utils/message";
import common from '@/utils/common'
import fileApi from "@/api/fileApi";
import ColumnTypeEnum from "@/enums/ColumnTypeEnum";
import QueryTypeEnum from "@/enums/QueryTypeEnum";
import QueryConditionEnum from "@/enums/QueryConditionEnum";
import commonTable from "@/components/table/commonTable.vue";
import TableFnClass from "@/class/TableFnClass";

defineOptions({
  name: "system-file"
});

const tableFn = new TableFnClass()
const tableButton = ref<CommonTableButton>({
  queryFn: true,
  addFn: true,
  saveFn: false,
  refreshFn: true,
  deleteFn: false,
  initQueryFn: true,
  exportExcelFn: false
})
let commonTableRef = useTemplateRef<InstanceType<typeof commonTable>>('commonTableRef')
const columns = ref<Array<ColumnDefine>>([
  {prop: "id", label: "文件ID", width: 120, type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "permission", label: "文件权限", width: 100, type: ColumnTypeEnum.DICT_TAG, query: true, queryType: QueryTypeEnum.OPTION, queryCondition: QueryConditionEnum.IN},
  {prop: "status", label: "文件状态", width: 100, type: ColumnTypeEnum.DICT_TAG, query: true, queryType: QueryTypeEnum.OPTION, queryCondition: QueryConditionEnum.IN},
  {prop: "originalFileName", label: "文件原名",width: 250, type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "extName", label: "文件后缀", width: 100, type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "fileSize", label: "文件大小", width: 100, type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "path", label: "路径", width: 250, type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "createUser", label: "创建人员",width: 100, type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "createDate", label: "创建时间",width: 120, type: ColumnTypeEnum.DATE_COMMON, query: true,sortable: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
  {prop: "md5", label: "文件MD5", type: ColumnTypeEnum.COMMON, query: true, queryType: QueryTypeEnum.INPUT, queryCondition: QueryConditionEnum.LIKE},
]);
const dictMapping = ref({
  status: {
    1:'可用',
    0:'不可用'
  },
  permission: {
    'public':'公开',
    'private':'私有'
  }
})

const dictTagMapping = ref<DictTagMapping>({
  status: {
    '1': "success",
    '0': "info"
  },
  permission: {
    'public': "success",
    'private': "info"
  }
})

tableFn.getData = ()=>{
  common.handleRequestApi(fileApi.selectByPage(commonTableRef.value.query)).then(res=>{
    common.handleResponsePage(commonTableRef.value,res.data)
  })
}

const viewFile = ()=>{
  let selectTableData =  commonTableRef.value.selectTableData
  if (selectTableData.length !== 1){
    return message('请中一条数据后操作',{type:'error'})
  }
  let fileData = selectTableData[0]
  common.viewFileById(fileData.id,fileData.originalFileName)
}

const downloadFile = ()=>{
  let selectTableData:any[] =  commonTableRef.value.selectTableData
  if (selectTableData.length === 0){
    return message('请中数据后操作',{type:'error'})
  }
  selectTableData.forEach((fileData) => {
    common.downLoadFileById(fileData.id)
  })
}

const viewPublicFileUrl = ()=>{
  let selectTableData:any[] =  commonTableRef.value.selectTableData
  if (selectTableData.length === 0){
    return message('请中数据后操作',{type:'error'})
  }
  let viewStrList= []
  selectTableData.forEach((fileData) => {
    viewStrList.push(`===============================${fileData.originalFileName}===============================`)
    viewStrList.push("")
    viewStrList.push(`查看\n ${fileData.permission==='public'?common.getViewPublicUrlByFileId(fileData.id):common.getViewUrlByFileId(fileData.id)}`)
    viewStrList.push(`下载\n ${fileData.permission==='public'?common.getDownLoadPublicUrlByFileId(fileData.id):common.getDownLoadUrlByFileId(fileData.id)}`)
    viewStrList.push("")
  })
  common.showMsgDialog(viewStrList.join('\n'))
}

const detailData = ref({})
const detailColumns:Array<DetailColumnDefine> = [
  {prop: "permission", label: "权限", type: QueryTypeEnum.OPTION},
  {prop: "fileList", label: "文件上传", type: QueryTypeEnum.FILE, placeholder: ''}
];
tableFn.addFn = () => {
  const uploadMap = new Map<string,File>()
  let params:OpenInputDialogDefine = {
    columns:detailColumns,
    dictMapping: dictMapping,
    defaultValue:detailData,
    uploadMap: uploadMap,
    callBack: (result) => {
      common.uploadFileMap(uploadMap,result.data.permission).then(()=>{
        message('上传成功',{type:'success'})
        commonTableRef.value.getData()
        result.done()
      })
    }
  }
  common.openInputDialog(params)
}

</script>

<style scoped lang="scss">
</style>
