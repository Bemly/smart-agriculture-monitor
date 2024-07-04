import Cookies from 'js-cookie';

// 登录态统一由 Cookie 持久化，便于刷新后恢复基础会话信息。
const AUTH_KEYS = {
  token: 'token',
  id: 'id',
  username: 'username',
  roleNames: 'roleNames'
};

const cookieOptions = () => ({
  path: '/',
  sameSite: 'lax',
  secure: window.location.protocol === 'https:'
});

export function getToken() {
  return Cookies.get(AUTH_KEYS.token) || '';
}

export function getAuthState() {
  return {
    token: getToken(),
    id: Cookies.get(AUTH_KEYS.id) || '',
    username: Cookies.get(AUTH_KEYS.username) || '',
    roleNames: Cookies.get(AUTH_KEYS.roleNames) || ''
  };
}

export function setAuthState(session) {
  Object.keys(AUTH_KEYS).forEach((key) => {
    const value = session[key];
    if (value !== undefined && value !== null && value !== '') {
      const storedValue = Array.isArray(value) ? value.join(',') : String(value);
      Cookies.set(AUTH_KEYS[key], storedValue, cookieOptions());
    }
  });
}

export function clearAuthState() {
  Object.values(AUTH_KEYS).forEach((key) => Cookies.remove(key, { path: '/' }));
  localStorage.removeItem('app.auth');
  sessionStorage.removeItem('app.auth');
}

export function normalizeList(value) {
  if (Array.isArray(value)) {
    return value.filter(Boolean).map(String);
  }
  if (typeof value === 'string') {
    return value
      .split(',')
      .map((item) => item.trim())
      .filter(Boolean);
  }
  return [];
}
