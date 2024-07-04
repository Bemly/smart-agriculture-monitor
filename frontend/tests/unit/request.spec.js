jest.mock('element-ui', () => ({ Message: { warning: jest.fn() } }));

import { setRequestHandlers, unwrapResponse } from '@/api/request';

// 验证业务封套解包与认证失败处理，不依赖真实网络。
describe('统一请求响应处理', () => {
  it('解包业务成功响应', () => {
    expect(unwrapResponse({ code: 0, dataMap: { total: 2 } })).toEqual({ total: 2 });
    expect(unwrapResponse({ list: [] })).toEqual({ list: [] });
  });

  it('将业务失败转换为携带业务码的错误', () => {
    expect(() => unwrapResponse({ code: -1, message: '请求失败' })).toThrow('请求失败');
    try {
      unwrapResponse({ code: 104, message: '认证信息不匹配' });
    } catch (error) {
      expect(error.code).toBe(104);
      expect(error.isApiError).toBe(true);
    }
  });

  it('业务 401 触发统一登录态清理', () => {
    const onUnauthorized = jest.fn();
    setRequestHandlers({ onUnauthorized });
    expect(() => unwrapResponse({ code: 401, message: '认证已过期' })).toThrow();
    expect(onUnauthorized).toHaveBeenCalledTimes(1);
  });
});
