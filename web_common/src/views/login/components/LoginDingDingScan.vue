<script setup lang="ts">
import {onMounted,onUnmounted} from "vue";
import {useUserStoreHook} from "@/store/modules/user";
import Motion from "@/views/login/utils/motion";
import {useI18n} from "vue-i18n";
const { t } = useI18n();
import { useScriptTag } from '@vueuse/core';

const scriptUrl = 'https://g.alicdn.com/dingding/h5-dingtalk-login/0.21.0/ddlogin.js';
const { scriptTag, load, unload } =useScriptTag(
    scriptUrl,
    () => {
      console.log('ddlogin script loaded');
    },
    { immediate: true,manual: true }
)


const refreshQRCode = async ()=>{
  await load();
  // 登录
  window['DTFrameLogin'](
      {
        id: 'self_defined_element',
        width: 360,
        height: 360,
      },
      {
        redirect_uri: encodeURIComponent(window.location.origin),
        client_id: 'dingpse9ewr1ctw4pudg',
        scope: 'openid',
        response_type: 'code',
        prompt: 'consent',
      },
      (loginResult) => {
        const {redirectUrl, authCode, state} = loginResult;
        // 这里可以直接进行重定向
        // console.log(redirectUrl)
        // 也可以在不跳转页面的情况下，使用code进行授权
        console.log(authCode);
        const timestamp = new Date().getTime();
        let authUrl = `${window.location.origin}/#/auth/authLogin?loginType=dingdingLogin&configKey=cimforceParams&scanAuthCode=`+authCode + '&t='+ timestamp;
        window.location.href = authUrl;
      },
      (errorMsg) => {
        // 这里一般需要展示登录失败的具体原因,可以使用toast等轻提示
        console.error(`errorMsg of errorCbk: ${errorMsg}`);
      },
  );
}

onMounted(() => {
  refreshQRCode()
});
onUnmounted(async ()=>{
  await unload()
})
</script>

<template>
  <Motion :delay="100">
    <div id="self_defined_element" class="self-defined-classname"></div>
  </Motion>
  <Motion :delay="100">
    <el-divider>
      <p class="text-gray-500 text-xs">{{t("login.dingTalkLogin")}}</p>
    </el-divider>
  </Motion>
  <Motion :delay="150">
<!--    <el-form-item>-->
<!--      <el-button-->
<!--          class="w-full mt-4!"-->
<!--          @click="refreshQRCode"-->
<!--      >-->
<!--          刷新-->
<!--      </el-button>-->
<!--    </el-form-item>-->
    <el-form-item>
      <el-button
          class="w-full mt-4!"
          @click="useUserStoreHook().SET_CURRENTPAGE('LoginWithUserNameAndPassword')"
      >
        {{ t("login.pureBack") }}
      </el-button>
    </el-form-item>
  </Motion>
</template>

<style scoped lang="scss">
.self-defined-classname {
  width: 300px;
  height: 300px;
}
</style>