import request from './request';

// 用户接口集中维护后端路径与 multipart 上传约束。

export function listUsers(query) {
  return request.post('/iotservice/user/listByCondition', query);
}

export function addUser(formData) {
  return request.post('/iotservice/user/addUser', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  });
}

export function updateUser(data) {
  return request.post('/iotservice/user/updateById', data);
}

export function deleteUser(id) {
  return request.delete(`/iotservice/user/deleteById/${id}`);
}

export function deleteUsers(ids) {
  return request.delete(`/iotservice/user/deleteByIds/${ids.join(',')}`);
}
