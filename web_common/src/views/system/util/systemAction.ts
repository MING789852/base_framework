import {ref} from "vue";
import QueryTypeEnum from "@/enums/QueryTypeEnum";
import systemRoleApi from "@/api/systemRoleApi";
import {isNullOrUnDef} from "@pureadmin/utils";
import common from "@/utils/common";

const assignRoleByUser = async (userId,nickName) => {
    const assignRolesData = ref({})
    assignRolesData.value['nickName'] = nickName
    const assignRolesColumns:Array<DetailColumnDefine> = [
        {prop: "nickName", label: "姓名",i18nLocale:{en:'Nick Name'}, disabled: true, type: QueryTypeEnum.INPUT, placeholder: ''},
        {prop: "userRoleList", label: "用户角色列表", i18nLocale:{en:'User Role List'}, type: QueryTypeEnum.MULTIPLE_OPTION, placeholder: ''},
        {prop: "deptRoleList", label: "部门角色列表", i18nLocale:{en:'Department Role List'},disabled:true, type: QueryTypeEnum.MULTIPLE_OPTION, placeholder: ''},
    ];
    let assignRolesDict = {}

    let roleListRes: any = await common.handleRequestApi(systemRoleApi.getRoleList())
    let userRoleInfoRes: any = await common.handleRequestApi(systemRoleApi.getUserRoleInfo(userId))
    let deptRoleList:any[] = userRoleInfoRes.data.deptRoleList
    let userRoleList:any[] = userRoleInfoRes.data.userRoleList
    assignRolesData.value['deptRoleList'] = deptRoleList.map((item)=>item.id)
    assignRolesData.value['userRoleList'] = userRoleList.map((item)=>item.id)

    let roleList: Array<any> = roleListRes.data
    if (!isNullOrUnDef(roleList)) {
        let roleListDict = roleList.reduce((dict, item) => {
            dict[item.id] = item.roleName
            return dict
        }, {})
        assignRolesDict['deptRoleList'] = roleListDict
        assignRolesDict['userRoleList'] = roleListDict
    }
    let params:OpenInputDialogDefine = {
        columns: assignRolesColumns,
        dictMapping:assignRolesDict,
        defaultValue:assignRolesData,
        callBack: (result) => {
            let propData: any = result.data
            if (isNullOrUnDef(propData.roleList)) {
                propData.roleList = []
            }
            let data = {
                userId: userId,
                roleIdList: propData.userRoleList
            }
            common.handleRequestApi(systemRoleApi.saveUserRoleRel(data),{showSuccessMsg:true}).then(()=>{
                result.done()
            })
        }
    }
    common.openInputDialog(params)
}

export default {
    assignRoleByUser
}