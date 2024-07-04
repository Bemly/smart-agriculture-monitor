import request from './request';

// 认证接口统一委托请求实例，确保令牌与错误策略一致。

export function login(data) {
  return request.post('/iotservice/user/login', data);
}

export function logout() {
  return request.get('/user/logout');
}
