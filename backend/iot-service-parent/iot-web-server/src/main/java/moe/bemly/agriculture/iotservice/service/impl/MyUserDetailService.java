package moe.bemly.agriculture.iotservice.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import moe.bemly.agriculture.bo.AccountBo;
import moe.bemly.agriculture.iotservice.mapper.TenantMapper;
import moe.bemly.agriculture.iotservice.mapper.UserMapper;
import moe.bemly.agriculture.pojo.Menu;
import moe.bemly.agriculture.pojo.Role;
import moe.bemly.agriculture.pojo.Tenant;
import moe.bemly.agriculture.pojo.User;
import moe.bemly.agriculture.security.entity.SecurityUser;
import moe.bemly.agriculture.security.entity.SecurityUserWithRoleNames;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.vo.LoginVo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class MyUserDetailService implements UserDetailsService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private TenantMapper tenantMapper;

    public UserDetails loadUserByUsername(String loginVoJsonStr) throws UsernameNotFoundException {
        if (StringUtils.isEmpty(loginVoJsonStr)) {
            throw new UsernameNotFoundException("用户名不对");
        }

        LoginVo loginVo = JSON.parseObject(loginVoJsonStr, LoginVo.class);

        Integer type = loginVo.getType();

        String username = loginVo.getUsername();
        if (StringUtils.isEmpty(username)) {
            throw new UsernameNotFoundException("用户名不对");
        }

        if (type == 0) {

            QueryWrapper<User> userQueryWrapper = new QueryWrapper<User>();
            userQueryWrapper.eq("user_name", username);
            User user = userMapper.selectOne(userQueryWrapper);
            if (null == user || !Integer.valueOf(1).equals(user.getEnable())) {
                throw new UsernameNotFoundException("用户名不对");
            }

            List<Role> roleList = userMapper.findRolesByUserId(user.getId());
            List<Menu> menuList = userMapper.findMenuByUserId(user.getId());

            SecurityUser securityUser = wrapSecurityUser(roleList, menuList, user);

            SecurityUserWithRoleNames securityUserWithRoleNames = wrapSecurityUserWithRoleNames(roleList,securityUser);
            return securityUserWithRoleNames;
        } else {

            QueryWrapper<Tenant> tenantQueryWrapper = new QueryWrapper<Tenant>();
            tenantQueryWrapper.eq("name", username);
            Tenant tenant = tenantMapper.selectOne(tenantQueryWrapper);
            if (null == tenant || !Integer.valueOf(1).equals(tenant.getEnable())
                    || !Integer.valueOf(1).equals(tenant.getAuditStatus())) {
                throw new UsernameNotFoundException("用户名不对");
            }

            SecurityUser securityUser = wrapSecurityUserByTenant(tenant);
            return securityUser;
        }
    }

    private SecurityUserWithRoleNames wrapSecurityUserWithRoleNames(List<Role> roleList, SecurityUser securityUser) {
        SecurityUserWithRoleNames securityUserWithRoleNames = new SecurityUserWithRoleNames();
        securityUserWithRoleNames.setAccountBo(securityUser.getAccountBo());
        securityUserWithRoleNames.setRoleAndPermList(securityUser.getRoleAndPermList());
        String roleNames = roleList.stream().map(Role::getName).collect(Collectors.joining(" | "));
        securityUserWithRoleNames.setRoleNames(roleNames);
        return securityUserWithRoleNames;
    }

    private SecurityUser wrapSecurityUserByTenant(Tenant tenant) {
        SecurityUser securityUser = new SecurityUser();

        List<String> roleAndMenuList = new ArrayList<String>();
        // 租户主体使用独立角色，业务层可限制其为自身租户数据。
        roleAndMenuList.add("ROLE_TENANT");
        securityUser.setRoleAndPermList(roleAndMenuList);
        AccountBo accountBo = new AccountBo();
        accountBo.setUsername(tenant.getName());
        accountBo.setPassword(tenant.getPwd());
        accountBo.setUserId(tenant.getId());
        securityUser.setAccountBo(accountBo);
        return securityUser;
    }

    private SecurityUser wrapSecurityUser(List<Role> roleList, List<Menu> menuList, User user) {

        SecurityUser securityUser = new SecurityUser();

        AccountBo accountBo = new AccountBo();
        accountBo.setUsername(user.getUserName());
        accountBo.setPassword(user.getPassword());
        accountBo.setUserId(String.valueOf(user.getId()));

        securityUser.setAccountBo(accountBo);

        List<String> roleAndMenuList = new ArrayList<String>();

        for (int i = 0; i < roleList.size(); i++) {
            Role role = roleList.get(i);
            roleAndMenuList.add("ROLE_" + role.getName());
        }

        for (int i = 0; i < menuList.size(); i++) {
            Menu menu = menuList.get(i);
            roleAndMenuList.add(menu.getPermVal());
        }

        securityUser.setRoleAndPermList(roleAndMenuList);
        return securityUser;
    }
}
