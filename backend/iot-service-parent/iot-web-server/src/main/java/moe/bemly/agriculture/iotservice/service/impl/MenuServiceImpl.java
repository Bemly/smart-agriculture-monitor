package moe.bemly.agriculture.iotservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.mapper.RoleMenuMapper;
import moe.bemly.agriculture.iotservice.mapper.UserMapper;
import moe.bemly.agriculture.pojo.Menu;
import moe.bemly.agriculture.iotservice.mapper.MenuMapper;
import moe.bemly.agriculture.iotservice.service.MenuService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import moe.bemly.agriculture.pojo.RoleMenu;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.vo.MenuVo;
import moe.bemly.agriculture.service.IJwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    private static final String ROOT_MENU_ID = "-1";

    @Resource
    private IJwtService jwtService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private MenuMapper menuMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Override
    public List<MenuVo> findMenuByToken(HttpServletRequest req) {

        String token = jwtService.getToken(req, "token");

        String id = jwtService.getId(token);

        List<Menu> menuPerList = userMapper.findMenuById(Long.parseLong(id));

        List<MenuVo> menuVoList=convertObjToMenuVo(menuPerList);

        List<MenuVo> menuHandlerList=buildTree(menuVoList);
        return menuHandlerList;
    }

    @Override
    public List<Menu> listByRoleId(Long roleId) {
        if(null==roleId){
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        return menuMapper.listByRoleId(roleId);
    }

    @Override
    public List<MenuVo> listAllMenuAndPerms() {

        List<Menu> menuList = menuMapper.selectList(null);

        List<MenuVo> menuVoList=convertObjToMenuVo(menuList);

        List<MenuVo> menuHandlerList=buildTree(menuVoList);
        return menuHandlerList;
    }

    @Override
    public Object[] ListMenuAndPermsByRoleId(Long roleId) {
        if(null==roleId){
           throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                   ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        List<Menu> menuList=menuMapper.ListMenuAndPermsByRoleId(roleId);

        Object[] menuIdArray=new Object[menuList.size()];
        for (int i = 0; i <menuList.size() ; i++) {
            Menu menu = menuList.get(i);
            menuIdArray[i]=menu.getPermId();
        }

        return menuIdArray;
    }

    @Override
    public List<Menu> listAllMenuAndPermsToTree() {

        List<Menu> menuList = menuMapper.selectList(null);

        List<Menu> menuList1 = buildMenuTree(menuList);
        return menuList1;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addMenu(Menu menu) {

        paramCheck(menu);

        menuMapper.insert(menu);
    }

    @Override
    public List<Menu> listAllMenu() {
        QueryWrapper<Menu> menuQueryWrapper = new QueryWrapper<>();
        menuQueryWrapper.eq("type_level",1);
        return menuMapper.selectList(menuQueryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteById(String permId) {

        if(StringUtils.isEmpty(permId)){
           throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                   ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        List<String> ids=new ArrayList<>();

        List<Menu> menuList = menuMapper.selectList(null);

        getRequireDeleteIds(permId,ids,menuList);

        ids.add(permId);

        UpdateWrapper<RoleMenu> roleMenuUpdateWrapper = new UpdateWrapper<>();
        roleMenuUpdateWrapper.in("perm_id",ids);
        roleMenuMapper.delete(roleMenuUpdateWrapper);

        menuMapper.deleteBatchIds(ids);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateTitleById(String title, String permId) {
        if(StringUtils.isEmpty(title)||StringUtils.isEmpty(permId)){
          throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                  ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        Menu menu = menuMapper.selectById(permId);
        menu.setTitle(title);

        menuMapper.updateById(menu);
    }

    public String getRequireDeleteIds(String permId,List<String> ids,List<Menu> menuList) {

        for (int i = 0; i <menuList.size() ; i++) {
            Menu menu = menuList.get(i);
            if(menu.getParentId().equals(permId)){

                ids.add(getRequireDeleteIds(menu.getPermId(),ids,menuList));
            }
        }
        return permId;
    }

    public void paramCheck(Menu menu) {
        if(null==menu||null==menu.getTypeLevel()||StringUtils.isEmpty(menu.getTitle())||StringUtils.isEmpty(menu.getParentId())){
           throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                   ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        if(menu.getTypeLevel()==1){

            if(StringUtils.isEmpty(menu.getRouterIndex())){
                throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                        ResponseCode.PARAMETER_EXCEPTION.getMessage());
            }
        }
        if(menu.getTypeLevel()==2){

            if(StringUtils.isEmpty(menu.getPermVal())){
                throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                        ResponseCode.PARAMETER_EXCEPTION.getMessage());
            }
        }
    }

    public List<MenuVo> convertObjToMenuVo(List<Menu> menuPerList) {

        List<MenuVo> menuVoList=new ArrayList<>();
        menuPerList.stream().forEach(m->{
            MenuVo menuVo = new MenuVo();
            menuVo.setIcon(m.getIcon());
            menuVo.setTitle(m.getTitle());
            menuVo.setIndex(m.getRouterIndex());
            menuVo.setParentId(m.getParentId());
            menuVo.setMenuId(String.valueOf(m.getPermId()));
            menuVoList.add(menuVo);
        });
        return menuVoList;
    }

    public List<MenuVo> buildTree(List<MenuVo> menuPerList) {
        List<MenuVo> menuHandlerList = new ArrayList<>();

        for (MenuVo menu : menuPerList) {
            if (!ROOT_MENU_ID.equals(menu.getMenuId()) && ROOT_MENU_ID.equals(menu.getParentId())) {
                menuHandlerList.add(findChildMenu(menu, menuPerList, new HashSet<>()));
            }
        }
        return menuHandlerList;
    }

    public MenuVo findChildMenu(MenuVo menu, List<MenuVo> menuPerList) {
        return findChildMenu(menu, menuPerList, new HashSet<>());
    }

    private MenuVo findChildMenu(MenuVo menu, List<MenuVo> menuPerList, Set<String> visited) {
        menu.setSubs(new ArrayList<>());
        if (!visited.add(menu.getMenuId())) {
            return menu;
        }

        for (MenuVo child : menuPerList) {
            if (!ROOT_MENU_ID.equals(child.getMenuId())
                    && !visited.contains(child.getMenuId())
                    && menu.getMenuId().equals(child.getParentId())) {
                menu.getSubs().add(findChildMenu(child, menuPerList, visited));
            }
        }
        return menu;
    }

    public List<Menu> buildMenuTree(List<Menu> menuPerList) {
        List<Menu> menuHandlerList = new ArrayList<>();

        for (Menu menu : menuPerList) {
            if (!ROOT_MENU_ID.equals(menu.getPermId()) && ROOT_MENU_ID.equals(menu.getParentId())) {
                menuHandlerList.add(findChildMenuShow(menu, menuPerList, new HashSet<>()));
            }
        }
        return menuHandlerList;
    }

    public Menu findChildMenuShow(Menu menu, List<Menu> menuPerList) {
        return findChildMenuShow(menu, menuPerList, new HashSet<>());
    }

    private Menu findChildMenuShow(Menu menu, List<Menu> menuPerList, Set<String> visited) {
        menu.setSubs(new ArrayList<>());
        if (!visited.add(menu.getPermId())) {
            return menu;
        }

        for (Menu child : menuPerList) {
            if (!ROOT_MENU_ID.equals(child.getPermId())
                    && !visited.contains(child.getPermId())
                    && menu.getPermId().equals(child.getParentId())) {
                menu.getSubs().add(findChildMenuShow(child, menuPerList, visited));
            }
        }
        return menu;
    }

}
