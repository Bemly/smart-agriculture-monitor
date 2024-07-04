package moe.bemly.agriculture.iotservice.status;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import moe.bemly.agriculture.iotservice.mapper.UserMapper;
import moe.bemly.agriculture.iotservice.mapper.TenantMapper;
import moe.bemly.agriculture.pojo.Tenant;
import moe.bemly.agriculture.pojo.User;
import moe.bemly.agriculture.security.status.AbstractUserStatus;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class MyUserStatus extends AbstractUserStatus {

    @Resource
    private UserMapper userMapper;

    @Resource
    private TenantMapper tenantMapper;

    @Override
    public boolean getUserStatus(String username) {
        // 每次请求重新检查启用状态，确保停用账号的旧令牌立即失效。
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("user_name", username);
        User user = userMapper.selectOne(userQueryWrapper);
        if (user != null) {
            return Integer.valueOf(1).equals(user.getEnable());
        }

        QueryWrapper<Tenant> tenantQueryWrapper = new QueryWrapper<>();
        tenantQueryWrapper.eq("name", username);
        Tenant tenant = tenantMapper.selectOne(tenantQueryWrapper);
        return tenant != null && Integer.valueOf(1).equals(tenant.getEnable())
                && Integer.valueOf(1).equals(tenant.getAuditStatus());
    }

}
