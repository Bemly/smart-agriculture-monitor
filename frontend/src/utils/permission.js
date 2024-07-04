// 菜单树同时承担导航与权限来源，抽取时只保留当前用户已授权的节点。
export function collectMenuIds(menuList = []) {
  const ids = [];
  const walk = (items) => {
    items.forEach((item) => {
      if (item.menuId !== undefined && item.menuId !== null) {
        ids.push(String(item.menuId));
      }
      if (Array.isArray(item.subs)) {
        walk(item.subs);
      }
    });
  };
  walk(menuList);
  return ids;
}

export function collectPermissions(menuList = []) {
  const permissions = [];
  const walk = (items) => {
    items.forEach((item) => {
      if (item.permVal) {
        permissions.push(String(item.permVal));
      }
      if (Array.isArray(item.subs)) {
        walk(item.subs);
      }
    });
  };
  walk(menuList);
  return [...new Set(permissions)];
}

export function filterMenuTree(menuList, allowedIds) {
  const idSet = new Set(allowedIds.map(String));
  const walk = (items) =>
    items.reduce((result, item) => {
      const children = Array.isArray(item.subs) ? walk(item.subs) : [];
      const allowed = idSet.has(String(item.menuId ?? item.permId));
      if (allowed || children.length) {
        result.push({ ...item, ...(children.length ? { subs: children } : {}) });
      }
      return result;
    }, []);
  return walk(menuList);
}

export function hasPermission(permissions, required) {
  if (!required || (Array.isArray(required) && required.length === 0)) {
    return true;
  }
  const granted = new Set(permissions || []);
  if (granted.has('*') || granted.has('*:*:*')) {
    return true;
  }
  const values = Array.isArray(required) ? required : [required];
  return values.every((value) => granted.has(value));
}
