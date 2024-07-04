package moe.bemly.agriculture.iotservice.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import moe.bemly.agriculture.iotservice.service.RoleService;
import moe.bemly.agriculture.pojo.Role;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.vo.AddRoleVo;
import moe.bemly.agriculture.vo.UpdateRoleVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

@RestController
@RequestMapping("/iotservice/role")
@Api(tags = "角色模块",description = "角色模块")
public class RoleController {

    @Resource
    private RoleService roleService;

    @GetMapping("list")
    @ApiOperation("查询所有角色接口")
    public R list(){
        List<Role> list = roleService.list(new QueryWrapper<Role>());
        return R.ok().data("roleList",list);
    }

    @GetMapping("/listAllAndPerm")
    @ApiOperation("查询所有的角色和拥有的权限")
    public R listAllAndPerm(String roleName){
        List<Role> roleList=roleService.listAllAndPerm(roleName);
        return R.ok().data("roleList",roleList);
    }

    @DeleteMapping("deleteById")
    @Secured("ROLE_admin")
    @ApiOperation("通过id删除角色")
    public R deleteById(Long roleId){
        roleService.deleteById(roleId);
        return R.ok();
    }

    @DeleteMapping("deleteByIds")
    @Secured("ROLE_admin")
    @ApiOperation("批量删除角色")
    public R deleteByIds(String roleIds){
        roleService.deleteByIds(roleIds);
        return R.ok();
    }

    @PostMapping("addRole")
    @Secured("ROLE_admin")
    @ApiOperation("添加角色")
    public R addRole(AddRoleVo addRoleVo){
        roleService.addRole(addRoleVo);
        return R.ok();
    }

    @PostMapping("updateRole")
    @Secured("ROLE_admin")
    @ApiOperation("通过角色id更新角色信息")
    public R updateRole(UpdateRoleVo updateRoleVo) throws InvocationTargetException, IllegalAccessException {
       roleService.updateRole(updateRoleVo);
       return R.ok();
    }

}
