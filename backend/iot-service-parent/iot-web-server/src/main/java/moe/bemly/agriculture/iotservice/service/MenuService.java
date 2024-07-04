package moe.bemly.agriculture.iotservice.service;

import moe.bemly.agriculture.pojo.Menu;
import com.baomidou.mybatisplus.extension.service.IService;
import moe.bemly.agriculture.vo.MenuVo;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface MenuService extends IService<Menu> {

    List<MenuVo> findMenuByToken(HttpServletRequest req);

    List<Menu> listByRoleId(Long roleId);

    List<MenuVo> listAllMenuAndPerms();

    Object[] ListMenuAndPermsByRoleId(Long roleId);

    List<Menu> listAllMenuAndPermsToTree();

    void addMenu(Menu menu);

    List<Menu> listAllMenu();

    void deleteById(String permId);

    void updateTitleById(String title, String permId);
}
