package moe.bemly.agriculture.iotservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import moe.bemly.agriculture.pojo.Tenant;
import moe.bemly.agriculture.vo.TenantVo;
import com.baomidou.mybatisplus.extension.service.IService;

public interface TenantService extends IService<Tenant> {

    void register(Tenant tenant);

    IPage<TenantVo> listByPage(Integer currentPage, Integer pageSize, String name, String companyName,
                               Integer auditStatus);

    void audit(String id, Integer auditStatus);
}
