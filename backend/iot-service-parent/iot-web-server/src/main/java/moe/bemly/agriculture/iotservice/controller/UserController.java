package moe.bemly.agriculture.iotservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import moe.bemly.agriculture.iotservice.annotation.BehaviorRecord;
import moe.bemly.agriculture.iotservice.service.UserService;
import moe.bemly.agriculture.pojo.User;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.vo.LoginVo;
import moe.bemly.agriculture.vo.UserConditionVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping("/iotservice/user")
@Api(tags = "用户模块",description = "用户模块")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("login")
    @ApiOperation(value = "用户登陆")
    public void login(@RequestBody LoginVo loginVo){}

    @GetMapping("/listByPage/{currentPage}/{pageSize}")
    @ApiOperation("分页查询所有的用户")
    @BehaviorRecord(methodName = "分页查询所有的用户",modelName = "用户模块")
    public R listByPage(@PathVariable("currentPage") Integer currentPage,@PathVariable("pageSize") Integer pageSize){
        IPage<User> userIPage=userService.listByPage(currentPage,pageSize);
        return R.ok().data("total",userIPage.getTotal()).data("userList",userIPage.getRecords());
    }

    @PostMapping("listByCondition")
    @ApiOperation("通过组合条件查询用户对象")
    @BehaviorRecord(methodName = "组合条件查询用户信息",modelName = "用户模块")
    public R listByCondition(@RequestBody UserConditionVo userConditionVo){
        IPage<User> userIPage=userService.listByCondition(userConditionVo);
        return R.ok().data("total",userIPage.getTotal()).data("userList",userIPage.getRecords());
    }

    @DeleteMapping("/deleteById/{id}")
    @ApiOperation("通过id删除用户数据")
    @Secured("ROLE_admin")
    public R deleteById(@PathVariable("id") Long id, HttpServletRequest req){
        userService.deleteById(id,req);
        return R.ok();
    }

    @DeleteMapping("/deleteByIds/{ids}")
    @ApiOperation("通过id批量删除数据")
    @Secured("ROLE_admin")
    public R deleteByIds(@PathVariable("ids") String ids,HttpServletRequest req){
        userService.deleteByIds(ids,req);
        return R.ok();
    }

    @PostMapping("addUser")
    @Secured("ROLE_admin")
    @ApiOperation("添加用户的接口")
    public R addUser(User user, @RequestParam("file") MultipartFile file) throws IOException {
        userService.addUser(user,file);
        return R.ok();
    }

    @PostMapping("updateById")
    @Secured("ROLE_admin")
    @ApiOperation("通过id更新数据")
    public R updateById(@RequestBody User user){

        userService.updateByUserId(user);
        return R.ok();
    }

}
