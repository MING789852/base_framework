import { i18n } from "@/plugins/i18n";
import type {WritableComputedRef} from "vue";


const getI18NLocaleValue = (label:string,i18NLocale:I18NLocale)=>{
    if (i18NLocale){
        let locale:WritableComputedRef<string,string>=  i18n.global.locale as WritableComputedRef<string,string>
        return i18NLocale[locale.value]??label
    }else {
        return label
    }
}

export default {
    getI18NLocaleValue
}