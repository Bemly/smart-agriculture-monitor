package moe.bemly.agriculture.iotservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import moe.bemly.agriculture.pojo.Tenant;
import com.baomidou.mybatisplus.extension.service.IService;

public interface TenantService extends IService<Tenant> {

    void register(Tenant tenant);

    IPage<Tenant> listByPage(Integer currentPage, Integer pageSize);
}
