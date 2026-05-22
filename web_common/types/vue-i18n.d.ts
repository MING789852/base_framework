import { VueI18n } from 'vue-i18n'

declare module 'vue' {
    interface ComponentCustomProperties {
        $t: VueI18n['global']['t']
    }
}

declare global{
    interface I18NLocale{
        zh?:string,
        en?:string
    }
}