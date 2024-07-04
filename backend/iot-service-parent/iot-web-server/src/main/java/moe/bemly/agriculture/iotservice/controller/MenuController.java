package moe.bemly.agriculture.iotservice.controller;

import moe.bemly.agriculture.iotservice.service.MenuService;
import moe.bemly.agriculture.pojo.Menu;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.vo.MenuVo;
import moe.bemly.agriculture.vo.UpdateRoleVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/iotservice/menu")
@Api(value = "菜单模块",description = "菜单模块",tags = "菜单模块")
public class MenuController {

    @Resource
    private MenuService menuService;

    @GetMapping("findMenuByToken")
    @ApiOperation(value = "通过token找到菜单")
    @ApiImplicitParam(name = "token",value = "用户令牌",required = true,
            dataType = "string",paramType = "header")
    public R  findMenuByToken(HttpServletRequest req){
        List<MenuVo> menuList=menuService.findMenuByToken(req);
        return R.ok().data("menuList",menuList);
    }

    @GetMapping("/listByRoleId/{roleId}")
    @ApiOperation("通过角色id查询权限")
    public R listByRoleId(@PathVariable("roleId") Long roleId){
       List<Menu> menuList=menuService.listByRoleId(roleId);
       return R.ok().data("menuList",menuList);
    }

    @GetMapping("listAllMenuAndPerms")
    @ApiOperation("查询所有的菜单和权限")
    @ApiImplicitParam(name = "token",value = "用户令牌",required = true,dataType = "string",paramType = "header")
    public R listAllMenuAndPerms(){
       List<MenuVo> menuVoList= menuService.listAllMenuAndPerms();
       return R.ok().data("menuList",menuVoList);
    }

    @GetMapping("listAllMenuAndPermsToTree")
    @ApiOperation("查询所有的菜单和权限")
    @ApiImplicitParam(name = "token",value = "用户令牌",required = true,dataType = "string",paramType = "header")
    public R listAllMenuAndPermsToTree(){
       List<Menu> menuList= menuService.listAllMenuAndPermsToTree();
       return R.ok().data("menuList",menuList);
    }

    @GetMapping("/ListMenuAndPermsByRoleId/{roleId}")
    @ApiOperation("查询所有的菜单和权限")
    @ApiImplicitParam(name = "token",value = "用户令牌",required = true,dataType = "string",paramType = "header")
    public R ListMenuAndPermsByRoleId(@PathVariable("roleId") Long roleId){
       Object[] menuVoList= menuService.ListMenuAndPermsByRoleId(roleId);
       return R.ok().data("menuList",menuVoList);
    }

    @PostMapping("addMenu")
    @Secured("ROLE_admin")
    @ApiOperation("添加权限菜单")
    public R addMenu(@RequestBody Menu menu){
        menuService.addMenu(menu);
        return R.ok();
    }

    @GetMapping("listAllMenu")
    @ApiOperation("获取所有的菜单")
    public R listAllMenu(){
       List<Menu> menuList= menuService.listAllMenu();
       return R.ok().data("menuList",menuList);
    }

    @DeleteMapping("deleteById")
    @Secured("ROLE_admin")
    @ApiOperation("通过id删除菜单")
    @ApiImplicitParam(name = "token",value = "用户令牌",required = true,dataType = "string",paramType = "header")
    public R deleteById(String permId){

        menuService.deleteById(permId);
        return R.ok();
    }

    @PutMapping("updateTitleById")
    @Secured("ROLE_admin")
    @ApiOperation("通过id更新名字")
    public R updateTitleById(String title,String permId){
        menuService.updateTitleById(title,permId);
        return R.ok();
    }
}
