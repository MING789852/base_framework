import {$t} from "@/plugins/i18n";

const loginConfigImport:Record<string, any> = import.meta.glob(
    ["@root/config/loginTypeConfig"],
    {
        eager: true
    }
);
let loginTypeConfig:LoginTypeConfig = Object.values(loginConfigImport)?.[0]?.default??{}

// const thirdParty = [
//   // {
//   //   title: $t("login.pureWeChatLogin"),
//   //   icon: "ri:wechat-fill"
//   // },
//   // {
//   //   title: $t("login.pureAlipayLogin"),
//   //   icon: "ri:alipay-fill"
//   // },
//   // {
//   //   title: $t("login.pureQQLogin"),
//   //   icon: "ri:qq-fill"
//   // },
//   // {
//   //   title: $t("login.pureWeiBoLogin"),
//   //   icon: "ri:weibo-fill"
//   // },
//   {
//     title: $t("login.pureDingTalkLogin"),
//     icon: "ant-design:dingtalk-square-filled"
//   }
// ];
let thirdPartyLoginTypeList:string[] =['LoginDingDingScan']
const thirdParty = loginTypeConfig?.loginTypeList?.filter(item=>thirdPartyLoginTypeList.includes(item))
    .map((item)=>{
    if (item==='LoginDingDingScan'){
        return {
            title: $t("login.dingTalkLogin"),
            icon: "ant-design:dingtalk-square-filled"
        }
    }
})??[]
const loginWithUserNameAndPassword = loginTypeConfig?.loginTypeList?.some(item=>item==='LoginWithUserNameAndPassword')??true
const defaultLoginType = loginTypeConfig?.defaultLoginType??'LoginWithUserNameAndPassword'
export {
    loginTypeConfig,
    thirdParty,
    loginWithUserNameAndPassword,
    defaultLoginType
}