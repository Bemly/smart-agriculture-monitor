package moe.bemly.agriculture.iotservice.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.pojo.Tenant;
import moe.bemly.agriculture.iotservice.mapper.TenantMapper;
import moe.bemly.agriculture.iotservice.service.TenantService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import moe.bemly.agriculture.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
public class TenantServiceImpl extends ServiceImpl<TenantMapper, Tenant> implements TenantService {

    @Resource
    private TenantMapper tenantMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void register(Tenant tenant) {

        checkParames(tenant);

        // 访问凭证使用独立随机值，登录口令使用 BCrypt，二者不互相派生。
        tenant.setAccessKey(java.util.UUID.randomUUID().toString());
        tenant.setAccessSecurit(java.util.UUID.randomUUID().toString());
        tenant.setAuditStatus(0);
        tenant.setEnable(2);
        tenant.setPwd(passwordEncoder.encode(tenant.getPwd()));

        tenantMapper.insert(tenant);
    }

    public IPage<Tenant> listByPage(Integer currentPage, Integer pageSize) {
        if(null==currentPage||null==pageSize){
          throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(), ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        Page<Tenant> tenantPage = new Page<Tenant>();
        tenantPage.setCurrent(currentPage);
        tenantPage.setSize(pageSize);
       return tenantMapper.selectPage(tenantPage,null);
    }

    public void checkParames(Tenant tenant) {
        if(null==tenant||
                StringUtils.isEmpty(tenant.getName())||StringUtils.isEmpty(tenant.getPwd())||
         StringUtils.isEmpty(tenant.getCompanyName())||StringUtils.isEmpty(tenant.getCompanyCode())||
          StringUtils.isEmpty(tenant.getPhone())||StringUtils.isEmpty(tenant.getDescription())){
          throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(), ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }
    }
}
