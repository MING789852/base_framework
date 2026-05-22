import type { RouteRecordName } from "vue-router";

export type cacheType = {
  mode: string;
  name?: RouteRecordName;
};

export type positionType = {
  startIndex?: number;
  length?: number;
};

export type appType = {
  sidebar: {
    opened: boolean;
    withoutAnimation: boolean;
    // 判断是否手动点击Collapse
    isClickCollapse: boolean;
  };
  layout: string;
  device: string;
};

export type multiType = {
  path: string;
  name: string;
  meta: any;
  query?: object;
  params?: object;
};

export type setType = {
  title: string;
  fixedHeader: boolean;
  hiddenSideBar: boolean;
};

export type userType = {
  userId?: string;
  username?: string;
  nickName?: string;
  roles?: Array<string>;
  routerActionMapping?:Record<string, Record<string,string>>;
  isRemembered?: boolean;
  currentPage?: LoginTypeList;
  loginDay?: number;
  loginType?: number;
};

export type commonType = {
  loading?: boolean
}
