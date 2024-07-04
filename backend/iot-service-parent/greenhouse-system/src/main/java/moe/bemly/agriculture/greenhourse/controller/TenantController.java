package moe.bemly.agriculture.greenhourse.controller;

import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.vo.LoginVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/greenhouse/api")
@Api(tags = "租户模块",description = "租户模块")
public class TenantController {

    @PostMapping("login")
    @ApiOperation(value = "租户登陆",notes = "用户名密码还有type必须传递")
    public R login(@RequestBody LoginVo loginVo) {
        return R.ok();
    }

}
