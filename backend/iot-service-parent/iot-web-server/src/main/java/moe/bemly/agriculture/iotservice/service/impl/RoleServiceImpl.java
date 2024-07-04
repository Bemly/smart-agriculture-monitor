package moe.bemly.agriculture.iotservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.mapper.MenuMapper;
import moe.bemly.agriculture.iotservice.mapper.RoleMenuMapper;
import moe.bemly.agriculture.iotservice.mapper.UserMapper;
import moe.bemly.agriculture.pojo.Menu;
import moe.bemly.agriculture.pojo.Role;
import moe.bemly.agriculture.pojo.User;
import moe.bemly.agriculture.security.status.AbstractRedisVisite;
import moe.bemly.agriculture.iotservice.mapper.RoleMapper;
import moe.bemly.agriculture.iotservice.service.RoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import moe.bemly.agriculture.pojo.RoleMenu;
import moe.bemly.agriculture.pojo.UserRole;
import moe.bemly.agriculture.iotservice.mapper.UserRoleMapper;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.vo.AddRoleVo;
import moe.bemly.agriculture.vo.UpdateRoleVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

@Service
@Slf4j
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private MenuMapper menuMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private AbstractRedisVisite abstractRedisVisite;

    @Override
    public List<Role> listAllAndPerm(String roleName) {
        QueryWrapper<Role> roleQueryWrapper = new QueryWrapper<>();
        if(!StringUtils.isEmpty(roleName)){
            roleQueryWrapper.like("name",roleName);
        }
        List<Role> roleList = roleMapper.selectList(roleQueryWrapper);
        for (int i = 0; i < roleList.size(); i++) {
            Role role = roleList.get(i);

            String perms="";
            List<Menu> menuList = menuMapper.listByRoleId(role.getId());
            for (int j = 0; j <menuList.size() ; j++) {
                Menu menu = menuList.get(j);
                perms+=menu.getTitle()+" | ";
            }

            if(!StringUtils.isEmpty(perms)){
                perms=perms.trim().substring(0,perms.trim().length()-1);
            }
            role.setPerms(perms);
        }
        return roleList;
    }

    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    @Override
    public void deleteById(Long roleId) {
        if(null==roleId){
          throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                  ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        Role role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }
        if ("admin".equals(role.getName())) {

            throw new BusinessException(ResponseCode.ADMIN_DELETE_EXCEPTION.getCode(),
                    ResponseCode.ADMIN_DELETE_EXCEPTION.getMessage());
        }

        invalidateRolePermissions(roleId);

        QueryWrapper<RoleMenu> roleMenuQueryWrapper = new QueryWrapper<>();
        roleMenuQueryWrapper.eq("role_id",roleId);

        roleMenuMapper.delete(roleMenuQueryWrapper);
        log.info("删除角色菜单中间表数据成功");

        // 用户角色关联必须先清理，避免删除后留下悬空授权。
        QueryWrapper<UserRole> userRoleQueryWrapper = new QueryWrapper<>();
        userRoleQueryWrapper.eq("role_id", roleId);
        userRoleMapper.delete(userRoleQueryWrapper);

        roleMapper.deleteById(roleId);
    }

    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    @Override
    public void deleteByIds(String roleIds) {
        if(StringUtils.isEmpty(roleIds)){
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        String[] roleIdArray = roleIds.split("[,\\s]+");
        for (int i = 0; i < roleIdArray.length; i++) {
            String roleIdStr = roleIdArray[i];

            long roleIdLong = Long.parseLong(roleIdStr);

            deleteById(roleIdLong);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addRole(AddRoleVo addRoleVo) {

        if(null==addRoleVo){
           throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                   ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        Role role = new Role();
        role.setName(addRoleVo.getName());
        roleMapper.insert(role);

        addRoleMenu(addRoleVo, role);
    }

    public void addRoleMenu(AddRoleVo addRoleVo, Role role) {

        if(addRoleVo.getMenuChecked()!=null&& addRoleVo.getMenuChecked().length!=0){

            String[] menuChecked = addRoleVo.getMenuChecked();
            for (int i = 0; i <menuChecked.length ; i++) {
                RoleMenu roleMenu = new RoleMenu();
                String menuId = menuChecked[i];
                roleMenu.setPermId(menuId);
                roleMenu.setRoleId(role.getId());

                roleMenuMapper.insert(roleMenu);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateRole(UpdateRoleVo updateRoleVo) throws InvocationTargetException, IllegalAccessException {
        if(null==updateRoleVo||StringUtils.isEmpty(updateRoleVo.getName())||null==updateRoleVo.getId()){
          throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                  ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        Role role = new Role();
        role.setName(updateRoleVo.getName());
        role.setId(updateRoleVo.getId());

        roleMapper.updateById(role);
        log.info("修改role表数据成功....");

        UpdateWrapper<RoleMenu> roleMenuUpdateWrapper = new UpdateWrapper<>();
        roleMenuUpdateWrapper.eq("role_id",updateRoleVo.getId());
        roleMenuMapper.delete(roleMenuUpdateWrapper);

        addRoleMenu(updateRoleVo,role);
        invalidateRolePermissions(updateRoleVo.getId());
    }

    private void invalidateRolePermissions(Long roleId) {
        QueryWrapper<UserRole> userRoleQueryWrapper = new QueryWrapper<>();
        userRoleQueryWrapper.eq("role_id", roleId);
        List<UserRole> userRoles = userRoleMapper.selectList(userRoleQueryWrapper);
        for (UserRole userRole : userRoles) {
            User user = userMapper.selectById(userRole.getUserId());
            if (user != null) {
                // 权限变更后立即失效缓存，旧令牌下次请求会按空权限重新鉴权。
                abstractRedisVisite.deleteRoleAndPermFromRedis(user.getUserName());
            }
        }
    }
}
