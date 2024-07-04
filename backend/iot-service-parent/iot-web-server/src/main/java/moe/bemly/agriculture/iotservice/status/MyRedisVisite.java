package moe.bemly.agriculture.iotservice.status;

import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.security.status.AbstractRedisVisite;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
public class MyRedisVisite extends AbstractRedisVisite {

    private static final String PERMISSION_PREFIX = "auth:permissions:";

    @Resource
    private RedisManager redisManager;

    @Value("${jwt.config.expire}")
    private Long expire;

    @Override
    public void addRoleAndPermToRedis(String username, String roleAndPermsJsonStr) {
        redisManager.addString(PERMISSION_PREFIX + username, roleAndPermsJsonStr, expire, TimeUnit.SECONDS);
    }

    @Override
    public String getRoleAndPermsFromRedis(String username) {
        return redisManager.getString(PERMISSION_PREFIX + username);
    }

    @Override
    public void deleteRoleAndPermFromRedis(String username) {
        redisManager.delete(PERMISSION_PREFIX + username);
    }
}
