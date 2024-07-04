package moe.bemly.agriculture.iotservice.controller;

import moe.bemly.agriculture.iotservice.service.ProductService;
import moe.bemly.agriculture.pojo.Product;
import moe.bemly.agriculture.result.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/iotservice/product")
@Api(tags = "产品模块",description = "产品模块")
public class ProductController {

    @Resource
    private ProductService productService;

    @PostMapping("/api/addProduct")
    @Secured("ROLE_TENANT")
    @ApiOperation("添加产品")
    @ApiImplicitParam(name = "token",value = "用户令牌",required = true,dataType = "string",paramType = "header")
    public R addProduct(@RequestBody Product product, HttpServletRequest req){
        productService.addProdcut(product,req);
        return R.ok();
    }

}
