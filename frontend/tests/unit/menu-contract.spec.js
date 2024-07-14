import fs from 'fs';
import path from 'path';
import router from '@/router';

const migrationDir = path.resolve(__dirname, '../../../db/migration');
const seedSql = fs.readFileSync(path.join(migrationDir, 'V3__demo_data.sql'), 'utf8');
const alignmentSql = fs.readFileSync(path.join(migrationDir, 'V4__menu_route_alignment.sql'), 'utf8');
const twinSql = fs.readFileSync(path.join(migrationDir, 'V5__digital_twin_menu.sql'), 'utf8');

function publishedMenuRoutes() {
  const routeById = new Map();
  const menuInserts = (seedSql + '\n' + twinSql).match(/INSERT INTO `?qf_menu`?[\s\S]*?;/g) || [];
  expect(menuInserts).toHaveLength(3);
  const rowPattern = /^\s*\('([^']+)',\s*'([^']+)',\s*(?:NULL|'[^']*'),\s*(NULL|'([^']*)')/;

  menuInserts.forEach((statement) => {
    statement.split('\n').forEach((line) => {
      const match = line.match(rowPattern);
      if (!match) return;
      const route = match[3] === 'NULL' ? '' : match[4];
      if (route && !/^\d+$/.test(route)) {
        routeById.set(match[1], route);
      }
    });
  });

  alignmentSql.split('\n').forEach((line) => {
    const route = line.match(/router_index = '([^']+)'/);
    const id = line.match(/perm_id = '([^']+)'/);
    if (route && id) {
      routeById.set(id[1], route[1]);
    }
  });

  const hiddenMatch = alignmentSql.match(/SET deleted = 1\s+WHERE perm_id IN \(([^)]+)\)/);
  const hiddenIds = new Set([...hiddenMatch[1].matchAll(/'([^']+)'/g)].map((match) => match[1]));
  expect(routeById.size).toBe(12);
  return [...routeById.entries()].filter(([id]) => !hiddenIds.has(id)).map(([, route]) => route);
}

describe('菜单与路由契约', () => {
  it('所有已发布业务菜单都能解析到真实页面', () => {
    const routes = publishedMenuRoutes();
    expect(routes.sort()).toEqual([
      'digitalTwin',
      'menuManager',
      'roleManager',
      'tenantAudit',
      'tenantList',
      'userManager'
    ]);

    routes.forEach((route) => {
      const resolved = router.resolve(`/${route}`);
      expect(resolved.name).not.toBe('catchAll');
      expect(resolved.name).not.toBe('notFound');
    });
  });

  it('旧菜单拼写通过别名进入正确页面', () => {
    const auditAlias = router.resolve('/tenantAuduit');
    const listAlias = router.resolve('/tennantList');
    expect(auditAlias.route.matched[0].components.default).toBe(
      router.resolve('/tenantAudit').route.matched[0].components.default
    );
    expect(listAlias.route.matched[0].components.default).toBe(
      router.resolve('/tenantList').route.matched[0].components.default
    );
  });
});
