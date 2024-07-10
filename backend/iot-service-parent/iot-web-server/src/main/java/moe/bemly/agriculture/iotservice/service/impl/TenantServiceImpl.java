package moe.bemly.agriculture.iotservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.pojo.Tenant;
import moe.bemly.agriculture.vo.TenantVo;
import moe.bemly.agriculture.iotservice.mapper.TenantMapper;
import moe.bemly.agriculture.iotservice.service.TenantService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import moe.bemly.agriculture.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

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
        tenant.setAccessKey(UUID.randomUUID().toString());
        tenant.setAccessSecurit(UUID.randomUUID().toString());
        tenant.setAuditStatus(0);
        tenant.setEnable(2);
        tenant.setPwd(passwordEncoder.encode(tenant.getPwd()));

        tenantMapper.insert(tenant);
    }

    public IPage<TenantVo> listByPage(Integer currentPage, Integer pageSize, String name, String companyName,
                                      Integer auditStatus) {
        if (null == currentPage || null == pageSize) {
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        QueryWrapper<Tenant> query = new QueryWrapper<>();
        query.like(!StringUtils.isEmpty(name), "name", name)
                .like(!StringUtils.isEmpty(companyName), "company_name", companyName)
                .eq(auditStatus != null, "audit_status", auditStatus)
                .orderByDesc("create_time");

        Page<Tenant> tenantPage = new Page<>();
        tenantPage.setCurrent(currentPage);
        tenantPage.setSize(pageSize);
        IPage<Tenant> result = tenantMapper.selectPage(tenantPage, query);

        Page<TenantVo> tenantVoPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        tenantVoPage.setRecords(result.getRecords().stream().map(this::toVo).collect(Collectors.toList()));
        return tenantVoPage;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void audit(String id, Integer auditStatus) {
        if (StringUtils.isEmpty(id) || (!Integer.valueOf(1).equals(auditStatus)
                && !Integer.valueOf(2).equals(auditStatus))) {
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        Tenant tenant = tenantMapper.selectById(id);
        if (tenant == null || !Integer.valueOf(0).equals(tenant.getAuditStatus())) {
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(), "租户不存在或已审核");
        }

        tenant.setAuditStatus(auditStatus);
        tenant.setEnable(Integer.valueOf(1).equals(auditStatus) ? 1 : 2);
        if (tenantMapper.updateById(tenant) == 0) {
            throw new BusinessException(ResponseCode.SYSTEM_EXCEPTION.getCode(), "租户状态已变更，请刷新后重试");
        }
    }

    private TenantVo toVo(Tenant tenant) {
        TenantVo vo = new TenantVo();
        vo.setId(tenant.getId());
        vo.setName(tenant.getName());
        vo.setCompanyName(tenant.getCompanyName());
        vo.setCompanyCode(tenant.getCompanyCode());
        vo.setEnable(tenant.getEnable());
        vo.setDescription(tenant.getDescription());
        vo.setCreateTime(tenant.getCreateTime());
        vo.setAuditStatus(tenant.getAuditStatus());
        vo.setPhone(tenant.getPhone());
        return vo;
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
