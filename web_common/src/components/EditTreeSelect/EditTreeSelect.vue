<script setup lang="ts">

import {ref} from "vue";
import {TreeOptionProps} from "element-plus/es/components/tree/src/tree.type";

interface Prop {
  multiple?: boolean,
  dict: any,
  placeholder?:string
}

withDefaults(defineProps<Prop>(), {
  multiple: () => false,
  dict: () => [],
  placeholder: () => ''
})
const modelValue = defineModel('modelValue',{required: true})

const defaultProps = ref<TreeOptionProps>({
  children: 'children',
  label: 'label',
  isLeaf: 'isLeaf'
})
const filterNodeMethod = (value, data) => data.label.includes(value)
</script>

<template>
  <el-tree-select
      v-model="modelValue"
      :props="defaultProps"
      :placeholder="placeholder"
      :filter-node-method="filterNodeMethod"
      filterable
      :multiple="multiple"
      :highlight-current="true"
      :data="dict"
      node-key="value"
      :check-strictly="true"
      show-checkbox
  />
</template>

<style scoped lang="scss">

</style>