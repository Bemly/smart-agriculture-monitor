import request from './request';

// 菜单接口区分导航树、完整权限树与维护操作。

export function findMenusByToken() {
  return request.get('/iotservice/menu/findMenuByToken');
}

export function listAllMenus() {
  return request.get('/iotservice/menu/listAllMenu');
}

export function listMenuTree() {
  return request.get('/iotservice/menu/listAllMenuAndPerms');
}

export function listMenuTableTree() {
  return request.get('/iotservice/menu/listAllMenuAndPermsToTree');
}

export function addMenu(data) {
  return request.post('/iotservice/menu/addMenu', data);
}

export function updateMenuTitle(title, permId) {
  return request.put('/iotservice/menu/updateTitleById', { params: { title, permId } });
}

export function deleteMenu(permId) {
  return request.delete('/iotservice/menu/deleteById', { params: { permId } });
}
