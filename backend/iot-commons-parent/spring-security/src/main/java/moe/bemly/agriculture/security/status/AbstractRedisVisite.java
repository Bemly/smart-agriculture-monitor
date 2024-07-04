package moe.bemly.agriculture.security.status;

public abstract class AbstractRedisVisite {

    public abstract void addRoleAndPermToRedis(String username, String roleAndPermsJsonStr);

    public abstract String getRoleAndPermsFromRedis(String username);

    public abstract void deleteRoleAndPermFromRedis(String username);

}
