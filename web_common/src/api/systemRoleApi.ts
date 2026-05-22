import {http} from "@/utils/http";

class Api implements ApiBase {
    selectByPage = (data) => {
        return http.post("/role/selectByPage", {data: data})
    }

    deleteData = (data) => {
        return http.post("/role/deleteData", {data: data})
    }

    saveOrUpdateData = (data) => {
        return http.post("/role/saveOrUpdateData", {data: data})
    }

    getRoleList = () => {
        return http.get('/role/getRoleList')
    }

    getUserRoleInfo = (data) => {
        return http.get("/role/getUserRoleInfo?userId=" + data)
    }

    getRouterIdListByRole = (data) => {
        return http.post("/role/getRouterIdListByRole", {data: data})
    }


    saveUserRoleRel = (data) => {
        return http.post("/role/saveUserRoleRel", {data: data})
    }

    saveRoleRouterRel = (data) => {
        return http.post("/role/saveRoleRouterRel", {data: data})
    }

    selectUserPageByRoleId = (roleId, query) => {
        return http.post("/role/selectUserPageByRoleId?roleId=" + roleId, {data: query})
    }

    selectDeptPageByRoleId = (roleId, query) => {
        return http.post("/role/selectDeptPageByRoleId?roleId=" + roleId, {data: query})
    }

    exportRoleUsersExcel = (data) => {
        return http.post("/role/exportRoleUsersExcel", {data: data, responseType: "blob"})
    }

    unRelUserAndRoleAll = (roleId, query) => {
        return http.post("/role/unRelUserAndRoleAll?roleId=" + roleId, {data: query})
    }

    unRelUserAndRole = (roleId, userId) => {
        return http.get("/role/unRelUserAndRole?roleId=" + roleId + '&userId=' + userId)
    }

    unRelDeptAndRoleAll = (roleId, query) => {
        return http.post("/role/unRelDeptAndRoleAll?roleId=" + roleId, {data: query})
    }

    unRelDeptAndRole = (roleId, deptId) => {
        return http.get("/role/unRelDeptAndRole?roleId=" + roleId + '&deptId=' + deptId)
    }

    roleAddUser = (roleId, userIdList) => {
        return http.post("/role/roleAddUser?roleId=" + roleId, {data: userIdList})
    }

    roleAddDept = (roleId, deptIdList) => {
        return http.post("/role/roleAddDept?roleId=" + roleId, {data: deptIdList})
    }

    getDeptIdListByRole = (data) => {
        return http.post("/role/getDeptIdListByRole", {data: data})
    }
}

const api = new Api()
export default api
