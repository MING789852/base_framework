import {
    type AxiosRequestConfig,
    type CustomParamsSerializer
} from "axios";
import {stringify} from "qs";
import PureHttp from "@/class/PureHttp";

// 相关配置请参考：www.axios-js.com/zh-cn/docs/#axios-request-config-1
const env = import.meta.env
const defaultConfig: AxiosRequestConfig = {
    baseURL: env.VITE_API_PATH,
    // 请求超时时间
    timeout: 60000,
    headers: {
        Accept: "application/json, text/plain, */*",
        "Content-Type": "application/json",
        "X-Requested-With": "XMLHttpRequest"
    },
    // 数组格式参数序列化（https://github.com/axios/axios/issues/5142）
    paramsSerializer: {
        serialize: stringify as unknown as CustomParamsSerializer
    }
};

export const http = new PureHttp(defaultConfig);
