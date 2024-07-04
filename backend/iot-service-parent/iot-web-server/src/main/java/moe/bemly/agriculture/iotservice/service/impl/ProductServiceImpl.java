package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.constance.ProductConstance;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.pojo.Product;
import moe.bemly.agriculture.iotservice.mapper.ProductMapper;
import moe.bemly.agriculture.iotservice.service.ProductService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import moe.bemly.agriculture.utils.RandomUtils;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.service.IJwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Resource
    private ProductMapper productMapper;

    @Resource
    private IJwtService jwtService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addProdcut(Product product, HttpServletRequest req) {

        if( null==product || StringUtils.isEmpty(product.getName())||product.getAreaCode()==null){
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(), ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        String productKey= ProductConstance.getKeyPrefix()+ RandomUtils.getStringRandom();
        product.setProductKey(productKey);

        product.setUsername(productKey);

        product.setPassword(RandomUtils.getStringRandom());

        String token = jwtService.getToken(req, "token");
        String tenantId = jwtService.getId(token);

        product.setTenantId(tenantId);

        productMapper.insert(product);
    }
}
