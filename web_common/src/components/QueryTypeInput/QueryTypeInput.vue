<script setup lang="ts">

import QueryTypeEnum from "@/enums/QueryTypeEnum";
import {CSSProperties, ref} from "vue";


interface Props {
  item: ColumnDefine,
  size?: 'large' | 'default' | 'small',
  dictMapping?: any,
  queryInHeaderWithCondition?: boolean,
  getStyle?: (item:ColumnDefine) => CSSProperties,
  queryAction?: QueryAction
}
const  props= withDefaults(defineProps<Props>(),{
  size: ()=>'default',
  dictMapping: ()=>({}),
  queryInHeaderWithCondition: ()=> false,
  getStyle: ()=> ({}),
  queryAction: ()=>({})
})
const query = defineModel<QueryDefine>('query', {required:false})
const clearOption = (prop) => {
  delete query.value.queryParams[prop]
}
const getProp = (columnDefine:ColumnDefine) => {
  return props.queryInHeaderWithCondition?columnDefine.prop+'_$_'+columnDefine.queryCondition:columnDefine.prop
}

const judgeRemoteFn = (row:any,prop:string)=>{
  return props.queryAction?.optionAction?.judgeRemoteFn?.(row,prop)??false
}
const remoteOptionLoading = ref(false)
const remoteFn = (row:any,prop:string,query:string)=>{
  props.queryAction?.optionAction?.remoteFn?.(row,prop,query,remoteOptionLoading)
}
const optionChangeFn = (row:any,prop:string,val:any)=>{
  props.queryAction?.optionAction?.optionChangeFn?.(row,prop,val)
}
</script>

<template>
  <div>
    <template v-if="item.queryType === QueryTypeEnum.INPUT">
      <el-input v-model="query.queryParams[getProp(item)]" :style="getStyle(item)" :size="size"/>
    </template>
    <template v-else-if="[QueryTypeEnum.OPTION,QueryTypeEnum.MULTIPLE_OPTION].includes(item.queryType)">
      <el-select v-model="query.queryParams[getProp(item)]" :style="getStyle(item)" :size="size" collapse-tags
                 :multiple="item.queryType === QueryTypeEnum.MULTIPLE_OPTION"
                 filterable :placeholder="$t('placeholder.select')" clearable
                 @clear="clearOption(item.prop)"
                 :loading="remoteOptionLoading"
                 :remote="judgeRemoteFn(query.queryParams,getProp(item))"
                 :remote-method="val=> remoteFn(query.queryParams,getProp(item),val)"
                 @change="val=>optionChangeFn(query.queryParams.row,getProp(item),val)">
        <el-option
            v-for="(value,key) in dictMapping[item.prop]"
            :key="key"
            :label="value"
            :value="key"
        />
      </el-select>
    </template>
    <template v-else-if="item.queryType === QueryTypeEnum.OPTION_LIKE">
      <el-select v-model="query.queryParams[getProp(item)]" :style="getStyle(item)" :size="size" multiple
                 collapse-tags-tooltip collapse-tags default-first-option :reserve-keyword="false"
                 filterable allow-create :placeholder="$t('placeholder.select')" clearable @clear="clearOption(item.prop)"/>
    </template>
    <template v-else-if="item.queryType === QueryTypeEnum.DATE_TIME_RANGE">
      <el-date-picker
          v-model="query.queryParams[getProp(item)]"
          :style="getStyle(item)"
          clearable
          :size="size"
          type="datetimerange"
          value-format="YYYY-MM-DD HH:mm:ss"
          range-separator="-"
      />
    </template>
    <template v-else-if="item.queryType === QueryTypeEnum.DATE_RANGE">
      <el-date-picker
          v-model="query.queryParams[getProp(item)]"
          :style="getStyle(item)"
          clearable
          :size="size"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
          range-separator="-"
      />
    </template>
    <template v-else-if="item.queryType === QueryTypeEnum.MONTH_RANGE">
      <el-date-picker
          v-model="query.queryParams[getProp(item)]"
          :style="getStyle(item)"
          clearable
          :size="size"
          type="monthrange"
          value-format="YYYY-MM-DD HH:mm:ss"
          range-separator="-"
      />
    </template>
    <template v-else-if="item.queryType === QueryTypeEnum.MONTH">
      <el-date-picker
          v-model="query.queryParams[getProp(item)]"
          :style="getStyle(item)"
          :size="size"
          class="date"
          type="month"
          value-format="YYYY-MM-DD HH:mm:ss"
      />
    </template>
    <template v-else-if="item.queryType === QueryTypeEnum.WEEK">
      <el-date-picker
          v-model="query.queryParams[getProp(item)]"
          :style="getStyle(item)"
          :size="size"
          class="date"
          type="week"
          value-format="YYYY-MM-DD HH:mm:ss"
      />
    </template>
    <template v-else-if="item.queryType === QueryTypeEnum.YEAR">
      <el-date-picker
          v-model="query.queryParams[getProp(item)]"
          :style="getStyle(item)"
          :size="size"
          class="date"
          type="year"
          value-format="YYYY-MM-DD HH:mm:ss"
      />
    </template>
    <template v-else-if="item.queryType === QueryTypeEnum.DATE">
      <el-date-picker
          v-model="query.queryParams[getProp(item)]"
          :style="getStyle(item)"
          :size="size"
          class="date"
          type="date"
          value-format="YYYY-MM-DD HH:mm:ss"
      />
    </template>
    <template v-else-if="item.queryType === QueryTypeEnum.DATE_TIME">
      <el-date-picker
          v-model="query.queryParams[getProp(item)]"
          :style="getStyle(item)"
          :size="size"
          class="date"
          type="datetime"
          value-format="YYYY-MM-DD HH:mm:ss"
      />
    </template>
  </div>
</template>

<style scoped lang="scss">

</style>