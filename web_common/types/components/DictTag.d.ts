declare interface TagStyle  {
  color?:string,
  backgroundColor?:string
}

declare interface DictTag  {
  // 类型
  type?: 'primary' | 'success' | 'info' | 'warning' | 'danger',
  // 样式
  style?: TagStyle,
}

declare type DictTagMapping = Record<string,Record<string, 'primary' | 'success' | 'info' | 'warning' | 'danger'| TagStyle>>
