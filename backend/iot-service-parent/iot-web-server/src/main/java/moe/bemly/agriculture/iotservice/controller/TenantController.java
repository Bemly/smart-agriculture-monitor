package moe.bemly.agriculture.iotservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import moe.bemly.agriculture.iotservice.service.TenantService;
import moe.bemly.agriculture.pojo.Tenant;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.vo.TenantVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/iotservice/tenant")
@Api(tags = "租户模块", description = "租户模块")
public class TenantController {

    @Resource
    private TenantService tenantService;

    @PostMapping("/api/register")
    @ApiOperation("租户注册")
    public R register(@RequestBody Tenant tenant) {
        tenantService.register(tenant);
        return R.ok();
    }

    @GetMapping("/listByPage/{currentPage}/{pageSize}")
    @Secured("ROLE_admin")
    @ApiOperation("分页查询租户数据")
    @ApiImplicitParams(
            {
                    @ApiImplicitParam(name = "token", value = "用户令牌", required = true, dataType = "string", paramType = "header"),
                    @ApiImplicitParam(name = "currentPage", value = "当前页", required = true, dataType = "int", paramType = "path"),
                    @ApiImplicitParam(name = "pageSize", value = "每页查询的数据量", required = true, dataType = "int", paramType = "path")
            }
    )
    public R listByPage(@PathVariable("currentPage") Integer currentPage,
                        @PathVariable("pageSize") Integer pageSize,
                        @RequestParam(value = "name", required = false) String name,
                        @RequestParam(value = "companyName", required = false) String companyName,
                        @RequestParam(value = "auditStatus", required = false) Integer auditStatus) {
        IPage<TenantVo> tenantPage = tenantService.listByPage(currentPage, pageSize, name, companyName, auditStatus);
        return R.ok().data("total", tenantPage.getTotal()).data("tenantList", tenantPage.getRecords());
    }

    @PutMapping("/audit")
    @Secured("ROLE_admin")
    @ApiOperation("审核租户")
    public R audit(@RequestParam("id") String id, @RequestParam("auditStatus") Integer auditStatus) {
        tenantService.audit(id, auditStatus);
        return R.ok();
    }

}
