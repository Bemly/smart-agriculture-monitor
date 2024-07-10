import request from './request';

export function listTenants(pageIndex, pageSize, params = {}) {
  return request.get(`/iotservice/tenant/listByPage/${pageIndex}/${pageSize}`, { params });
}

export function auditTenant(id, auditStatus) {
  return request.put('/iotservice/tenant/audit', { params: { id, auditStatus } });
}
