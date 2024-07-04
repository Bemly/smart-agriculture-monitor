import axios from 'axios';
import { Message } from 'element-ui';
import { getToken } from '../utils/auth';

let unauthorizedHandler = () => {};
let forbiddenHandler = () => {};

export function setRequestHandlers({ onUnauthorized, onForbidden }) {
  unauthorizedHandler = onUnauthorized || unauthorizedHandler;
  forbiddenHandler = onForbidden || forbiddenHandler;
}

const hasBusinessCode = (payload) =>
  payload && typeof payload === 'object' && Object.prototype.hasOwnProperty.call(payload, 'code');

const createRequestError = (message, code, response) => {
  const error = new Error(message || '请求失败');
  error.code = code;
  error.status = response?.status;
  error.response = response;
  error.isApiError = true;
  return error;
};

export function unwrapResponse(payload, response) {
  if (!hasBusinessCode(payload)) {
    return payload;
  }

  const code = Number(payload.code);
  if (code === 0) {
    return payload.dataMap ?? payload.data ?? payload;
  }

  if (code === 401) {
    unauthorizedHandler();
  } else if (code === 403) {
    forbiddenHandler();
    Message.warning(payload.message || '没有权限执行该操作');
  }

  throw createRequestError(payload.message || '请求失败', code, response);
}

const request = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || '/api',
  timeout: 10000
});

request.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.token = token;
  }
  return config;
});

request.interceptors.response.use(
  (response) => unwrapResponse(response.data, response),
  (error) => {
    const { response } = error;
    if (response && hasBusinessCode(response.data)) {
      return Promise.reject(unwrapResponse(response.data, response));
    }

    if (response?.status === 401) {
      unauthorizedHandler();
    } else if (response?.status === 403) {
      forbiddenHandler();
      Message.warning(response.data?.message || '没有权限执行该操作');
    }

    const message = error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : error.message || '网络异常，请稍后重试';
    return Promise.reject(createRequestError(message, error.code, response));
  }
);

export default request;
