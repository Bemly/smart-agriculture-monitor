package moe.bemly.agriculture.iotservice.service;

import moe.bemly.agriculture.pojo.Role;
import com.baomidou.mybatisplus.extension.service.IService;
import moe.bemly.agriculture.vo.AddRoleVo;
import moe.bemly.agriculture.vo.UpdateRoleVo;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public interface RoleService extends IService<Role> {

    List<Role> listAllAndPerm(String roleName);

    void deleteById(Long roleId);

    void deleteByIds(String roleIds);

    void addRole(AddRoleVo addRoleVo);

    void updateRole(UpdateRoleVo updateRoleVo) throws InvocationTargetException, IllegalAccessException;
}
