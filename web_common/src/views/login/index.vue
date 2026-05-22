<script setup lang="ts">
import { useI18n } from "vue-i18n";
import Motion from "./utils/motion";
import { useRouter } from "vue-router";
import { message } from "@/utils/message";
import { loginRules } from "./utils/rule";
import { useNav } from "@/layout/hooks/useNav";
import type { FormInstance } from "element-plus";
import { $t, transformI18n } from "@/plugins/i18n";
import { useLayout } from "@/layout/hooks/useLayout";
import { useUserStoreHook } from "@/store/modules/user";
import { initRouter, getTopMenu } from "@/router/utils";
import { bg, illustration } from "./utils/static";
import { useRenderIcon } from "@/components/ReIcon/src/hooks";
import {ref, reactive, toRaw, onMounted, onBeforeUnmount, computed, watch} from "vue";
import { useTranslationLang } from "@/layout/hooks/useTranslationLang";
import { useDataThemeChange } from "@/layout/hooks/useDataThemeChange";
import {createCaptcha} from "@/api/user";

import dayIcon from "@/assets/svg/day.svg?component";
import darkIcon from "@/assets/svg/dark.svg?component";
import globalization from "@/assets/svg/globalization.svg?component";
import Lock from "@iconify-icons/ri/lock-fill";
import Check from "@iconify-icons/ep/check";
import User from "@iconify-icons/ri/user-3-fill";
import Info from "@iconify-icons/ri/information-line";
import LoginLogo from '@root/views/logo/LoginLogo.vue'
import LoginPhone from "@/views/login/components/LoginPhone.vue";
import LoginRegist from "@/views/login/components/LoginRegist.vue";
import LoginUpdate from "@/views/login/components/LoginUpdate.vue";
import LoginDingDingScan from "@/views/login/components/LoginDingDingScan.vue";
import {thirdParty,loginWithUserNameAndPassword} from '@/utils/moduleConfig'


defineOptions({
  name: "Login"
});
const captchaCodeBase64 = ref("");
const router = useRouter();
const loading = ref(false);
const ruleFormRef = ref<FormInstance>();
// const { initStorage } = useLayout();
// initStorage();

const { t } = useI18n();
const { dataTheme, dataThemeChange } = useDataThemeChange();
dataThemeChange();
const { title, getDropdownItemStyle, getDropdownItemClass } = useNav();
const { locale, translationCh, translationEn } = useTranslationLang();

const ruleForm = reactive({
  // username: "admin",
  // password: "admin123"
  username: "",
  password: "",
  captchaCode: ""
});
const computedTitle = computed(() => {
  let i18nTitle = t('login.title')
  if (i18nTitle){
    return i18nTitle
  }else {
    return title
  }
});

const onLogin = async (formEl: FormInstance | undefined) => {
  loading.value = true;
  if (!formEl) return;
  await formEl.validate((valid:boolean, fields:any) => {
    if (valid) {
      useUserStoreHook()
        .loginByUsername({ username: ruleForm.username, password: ruleForm.password,captchaCode: ruleForm.captchaCode})
        .then(res => {
          if (res.code === 200) {
            // 获取后端路由
            initRouter().then(() => {
              router.push(getTopMenu(true).path);
              message(t('login.pureLoginSuccess'), { type: "success" });
            });
          }
        }).catch(res => {
          if (res.code === 505){
            refreshCaptchaCode()
          }
        }).finally(() => {
          loading.value = false
        })
    } else {
      loading.value = false;
      return fields;
    }
  });
};

/** 使用公共函数，避免`removeEventListener`失效 */
function onkeypress({ code }: KeyboardEvent) {
  if (code === "Enter") {
    onLogin(ruleFormRef.value);
  }
}

const refreshCaptchaCode = async () => {
  let res = await createCaptcha()
  captchaCodeBase64.value = res.data.base64
}

onMounted( () => {
  window.document.addEventListener("keypress", onkeypress);
  refreshCaptchaCode()
});

onBeforeUnmount(() => {
  window.document.removeEventListener("keypress", onkeypress);
});

const currentPage = computed(() => {
  return useUserStoreHook().currentPage;
});

const operates = [
  {
    title: $t("login.purePhoneLogin")
  },
  {
    title: $t("login.pureQRCodeLogin")
  },
  {
    title: $t("login.pureRegister")
  }
];
const thirdPartyLogin= (title:string)=>{
  if (title===$t("login.dingTalkLogin")){
    useUserStoreHook().SET_CURRENTPAGE('LoginDingDingScan')
  }
}
const loginDay = ref(7);
const checked = ref(false);
watch(checked, bool => {
  useUserStoreHook().SET_ISREMEMBERED(bool);
});
</script>

<template>
  <div class="select-none">
    <img :src="bg" class="wave" />
    <div class="flex-c absolute right-5 top-3">
      <!-- 主题 -->
      <el-switch
        v-model="dataTheme"
        inline-prompt
        :active-icon="dayIcon"
        :inactive-icon="darkIcon"
        @change="dataThemeChange"
      />
      <!-- 国际化 -->
      <el-dropdown trigger="click">
        <globalization
          class="hover:text-primary hover:!bg-[transparent] w-[20px] h-[20px] ml-1.5 cursor-pointer outline-none duration-300"
        />
        <template #dropdown>
          <el-dropdown-menu class="translation">
            <el-dropdown-item
              :style="getDropdownItemStyle(locale, 'zh')"
              :class="['dark:!text-white', getDropdownItemClass(locale, 'zh')]"
              @click="translationCh"
            >
              <IconifyIconOffline
                v-show="locale === 'zh'"
                class="check-zh"
                :icon="Check"
              />
              简体中文
            </el-dropdown-item>
            <el-dropdown-item
              :style="getDropdownItemStyle(locale, 'en')"
              :class="['dark:!text-white', getDropdownItemClass(locale, 'en')]"
              @click="translationEn"
            >
              <span v-show="locale === 'en'" class="check-en">
                <IconifyIconOffline :icon="Check" />
              </span>
              English
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
    <div class="login-container">
      <div class="img">
        <component :is="toRaw(illustration)" />
      </div>
      <div class="login-box">
        <div class="login-form">
<!--          <avatar class="avatar" />-->
<!--          <img  :src="getLogo()" alt="logo"/>-->
          <LoginLogo/>
          <Motion>
            <h2 class="outline-none">{{ computedTitle }}</h2>
          </Motion>

          <el-form
              v-if="currentPage === 'LoginWithUserNameAndPassword'&&loginWithUserNameAndPassword"
            ref="ruleFormRef"
            :model="ruleForm"
            :rules="loginRules"
            size="large"
          >
            <Motion :delay="100">
              <el-form-item
                :rules="[
                  {
                    required: true,
                    message: transformI18n($t('login.pureUsernameReg')),
                    trigger: 'blur'
                  }
                ]"
                prop="username"
              >
                <el-input
                  v-model="ruleForm.username"
                  clearable
                  :placeholder="t('login.pureUsername')"
                  :prefix-icon="useRenderIcon(User)"
                />
              </el-form-item>
            </Motion>

            <Motion :delay="150">
              <el-form-item prop="password">
                <el-input
                  v-model="ruleForm.password"
                  clearable
                  show-password
                  :placeholder="t('login.purePassword')"
                  :prefix-icon="useRenderIcon(Lock)"
                />
              </el-form-item>
            </Motion>

            <Motion :delay="200">
              <el-form-item prop="verifyCode">
                <el-input
                    v-model="ruleForm.captchaCode"
                    clearable
                    :placeholder="t('login.pureVerifyCode')"
                    :prefix-icon="useRenderIcon('ri:shield-keyhole-line')"
                >
                  <template v-slot:append>
                    <img id="verificationCodeImg" :src="captchaCodeBase64"
                         @click="refreshCaptchaCode"
                         style="cursor: pointer;width: 120px;height: 40px" title="看不清？换一张"   alt=""/>
<!--                    <ReImageVerify v-model:code="imgCode" />-->
                  </template>
                </el-input>
              </el-form-item>
            </Motion>

            <Motion :delay="250">
              <el-form-item>
                <!--免登录、忘记密码-->
<!--                <div class="w-full h-5 flex-bc">-->
<!--                  <el-checkbox v-model="checked">-->
<!--                    <span class="flex">-->
<!--                      <select-->
<!--                          v-model="loginDay"-->
<!--                          :style="{-->
<!--                          width: loginDay < 10 ? '10px' : '16px',-->
<!--                          outline: 'none',-->
<!--                          background: 'none',-->
<!--                          appearance: 'none',-->
<!--                          border: 'none'-->
<!--                        }"-->
<!--                      >-->
<!--                        <option value="1">1</option>-->
<!--                        <option value="7">7</option>-->
<!--                        <option value="30">30</option>-->
<!--                      </select>-->
<!--                      {{ t("login.pureRemember") }}-->
<!--                      <IconifyIconOffline-->
<!--                          v-tippy="{-->
<!--                          content: t('login.pureRememberInfo'),-->
<!--                          placement: 'top'-->
<!--                        }"-->
<!--                          :icon="Info"-->
<!--                          class="ml-1"-->
<!--                      />-->
<!--                    </span>-->
<!--                  </el-checkbox>-->
<!--                  <el-button-->
<!--                      link-->
<!--                      type="primary"-->
<!--                      @click="useUserStoreHook().SET_CURRENTPAGE(4)"-->
<!--                  >-->
<!--                    {{ t("login.pureForget") }}-->
<!--                  </el-button>-->
<!--                </div>-->
                <!--登录按钮-->
                <el-button
                  class="w-full mt-4"
                  size="default"
                  type="primary"
                  :loading="loading"
                  @click="onLogin(ruleFormRef)"
                >
                  {{ t("login.pureLogin") }}
                </el-button>
              </el-form-item>
            </Motion>
            <!--手机登录、二维码登录、注册-->
<!--            <Motion :delay="300">-->
<!--              <el-form-item>-->
<!--                <div class="w-full h-5 flex-bc">-->
<!--                  <el-button-->
<!--                      v-for="(item, index) in operates"-->
<!--                      :key="index"-->
<!--                      class="w-full mt-4!"-->
<!--                      size="default"-->
<!--                      @click="useUserStoreHook().SET_CURRENTPAGE(index + 1)"-->
<!--                  >-->
<!--                    {{ t(item.title) }}-->
<!--                  </el-button>-->
<!--                </div>-->
<!--              </el-form-item>-->
<!--            </Motion>-->
          </el-form>
          <!--第三方登录-->
          <Motion v-if="thirdParty.length>0" :delay="350">
            <el-form-item>
              <el-divider>
                <p class="text-gray-500 text-xs">
                  {{ t("login.pureThirdLogin") }}
                </p>
              </el-divider>
              <div class="w-full flex justify-evenly">
                <span
                    v-for="(item, index) in thirdParty"
                    :key="index"
                    :title="t(item.title)"
                    @click="thirdPartyLogin(item.title)"
                >
                  <IconifyIconOnline
                      :icon="`${item.icon}`"
                      width="30"
                      class="cursor-pointer text-gray-500 hover:text-blue-400"
                  />
                </span>
              </div>
            </el-form-item>
          </Motion>
<!--          &lt;!&ndash; 手机号登录 &ndash;&gt;-->
<!--          <LoginPhone v-if="currentPage === 'LoginPhone'" />-->
<!--          &lt;!&ndash; 注册 &ndash;&gt;-->
<!--          <LoginRegist v-if="currentPage === 'LoginRegister'" />-->
<!--          &lt;!&ndash; 忘记密码 &ndash;&gt;-->
<!--          <LoginUpdate v-if="currentPage === 'LoginUpdate'" />-->

          <LoginDingDingScan v-if="currentPage === 'LoginDingDingScan'"/>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
@import url("@/style/login.css");
</style>

<style lang="scss" scoped>
:deep(.el-input-group__append, .el-input-group__prepend) {
  padding: 0;
}

.translation {
  ::v-deep(.el-dropdown-menu__item) {
    padding: 5px 40px;
  }

  .check-zh {
    position: absolute;
    left: 20px;
  }

  .check-en {
    position: absolute;
    left: 20px;
  }
}
</style>
