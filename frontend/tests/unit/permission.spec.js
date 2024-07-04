import { collectMenuIds, collectPermissions, filterMenuTree, hasPermission } from '@/utils/permission';

// 覆盖权限提取、树裁剪与多权限组合判断。
describe('权限工具', () => {
  const menuTree = [
    {
      menuId: '1',
      subs: [
        { menuId: '2', permVal: 'user:select' },
        { menuId: '3', permVal: 'user:add' }
      ]
    }
  ];

  it('递归收集菜单 ID 与权限值', () => {
    expect(collectMenuIds(menuTree)).toEqual(['1', '2', '3']);
    expect(collectPermissions(menuTree)).toEqual(['user:select', 'user:add']);
  });

  it('按当前账号授权节点裁剪菜单权限', () => {
    const filtered = filterMenuTree(menuTree, ['1', '2']);
    expect(collectPermissions(filtered)).toEqual(['user:select']);
    expect(filtered[0].subs).toHaveLength(1);
  });

  it('支持多权限同时校验与管理员通配符', () => {
    const permissions = ['user:select', 'user:add'];
    expect(hasPermission(permissions, ['user:select', 'user:add'])).toBe(true);
    expect(hasPermission(permissions, 'user:delete')).toBe(false);
    expect(hasPermission(['*'], 'role:update')).toBe(true);
  });
});
