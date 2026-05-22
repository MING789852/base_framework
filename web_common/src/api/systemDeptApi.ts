import {http} from "@/utils/http";

class Api implements ApiBase {
    deleteData(p0) {
        console.log(p0)
    }

    exportExcel(p0) {
        console.log(p0)
    }

    saveOrUpdateData(p0) {
        console.log(p0)
    }

    selectByPage(p0) {
        console.log(p0)
    }

    selectByList = (data) => {
        return http.post("/dept/selectByList", {data: data})
    }


    findInfoByDeptId = (data) => {
        return http.get("/dept/findInfoByDeptId?deptId=" + data)
    }

    initDept = () => {
        return http.get("/dept/initDept")
    }

    createTcUserWithDeptId = (data) => {
        return http.post("/dept/createTcUserWithDeptId", {data: data})
    }

    getDeptRoleByDeptId = (deptId) => {
        return http.get("/dept/getDeptRoleByDeptId?deptId=" + deptId)
    }

    allocateRoleToDept = (deptId, roleCodeList) => {
        return http.post("/dept/allocateRoleToDept?deptId=" + deptId, {data: roleCodeList})
    }

    allocateRoleToDeptUser = (deptId, roleCodeList) => {
        return http.post("/dept/allocateRoleToDeptUser?deptId=" + deptId, {data: roleCodeList})
    }

    unRelDeptAndRole = (deptId, roleId) => {
        return http.get("/dept/unRelDeptAndRole?deptId=" + deptId + '&roleId='+roleId)
    }

    getDeptTree = () => {
        return http.get("/dept/getDeptTree")
    }
}

const api = new Api()
export default api