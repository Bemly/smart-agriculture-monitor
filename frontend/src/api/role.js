import request from './request';

// 角色接口统一使用 JSON 提交权限数组，避免表单绑定歧义。

export function listRoles(roleName = '') {
  return request.get('/iotservice/role/listAllAndPerm', { params: { roleName } });
}

export function listAllRoles() {
  return request.get('/iotservice/role/list');
}

export function addRole(data) {
  return request.post('/iotservice/role/addRole', data);
}

export function updateRole(data) {
  return request.post('/iotservice/role/updateRole', data);
}

export function deleteRole(roleId) {
  return request.delete('/iotservice/role/deleteById', { params: { roleId } });
}

export function deleteRoles(roleIds) {
  return request.delete('/iotservice/role/deleteByIds', { params: { roleIds: roleIds.join(',') } });
}

export function listRoleMenus(roleId) {
  return request.get(`/iotservice/menu/ListMenuAndPermsByRoleId/${roleId}`);
}
