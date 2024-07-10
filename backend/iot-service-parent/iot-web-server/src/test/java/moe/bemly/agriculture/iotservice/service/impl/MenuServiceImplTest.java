package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.pojo.Menu;
import moe.bemly.agriculture.vo.MenuVo;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuServiceImplTest {

    private final MenuServiceImpl menuService = new MenuServiceImpl();

    @Test
    void shouldExcludeSyntheticRootFromNavigationTree() {
        List<Menu> menus = Arrays.asList(
                menu("-1", "-1", "合成根"),
                menu("0001", "-1", "ACL管理"),
                menu("0002", "0001", "用户管理"),
                menu("0016", "0002", "用户查询")
        );

        List<Menu> tree = menuService.buildMenuTree(menus);

        assertEquals(1, tree.size());
        assertEquals("0001", tree.get(0).getPermId());
        assertEquals("0002", tree.get(0).getSubs().get(0).getPermId());
        assertEquals("0016", tree.get(0).getSubs().get(0).getSubs().get(0).getPermId());
        assertTrue(tree.stream().noneMatch(item -> "-1".equals(item.getPermId())));
    }

    @Test
    void shouldExcludeSyntheticRootFromPermissionTree() {
        List<Menu> menus = Arrays.asList(
                menu("-1", "-1", "合成根"),
                menu("0001", "-1", "ACL管理"),
                menu("0002", "0001", "用户管理")
        );
        List<MenuVo> permissions = menuService.convertObjToMenuVo(menus);

        List<MenuVo> tree = menuService.buildTree(permissions);

        assertEquals(1, tree.size());
        assertEquals("0001", tree.get(0).getMenuId());
        assertEquals("0002", tree.get(0).getSubs().get(0).getMenuId());
        assertNotEquals("-1", tree.get(0).getMenuId());
    }

    @Test
    void shouldStopTraversalWhenMenuDataContainsCycle() {
        List<Menu> cycle = Arrays.asList(
                menu("a", "b", "节点A"),
                menu("b", "a", "节点B")
        );

        Menu tree = menuService.findChildMenuShow(cycle.get(0), cycle);

        assertEquals("a", tree.getPermId());
        assertEquals("b", tree.getSubs().get(0).getPermId());
        assertTrue(tree.getSubs().get(0).getSubs().isEmpty());
    }

    @Test
    void shouldReturnEmptyTreeForSyntheticRootOnly() {
        List<Menu> tree = menuService.buildMenuTree(Collections.singletonList(menu("-1", "-1", "合成根")));
        assertTrue(tree.isEmpty());
    }

    private Menu menu(String id, String parentId, String title) {
        Menu menu = new Menu();
        menu.setPermId(id);
        menu.setParentId(parentId);
        menu.setTitle(title);
        return menu;
    }
}
