package moe.bemly.agriculture.security.entity;

import moe.bemly.agriculture.bo.AccountBo;
import moe.bemly.agriculture.pojo.User;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.List;

public class SecurityUser extends org.springframework.security.core.userdetails.User {

    private AccountBo accountBo;

    private boolean enabled = true;

    public SecurityUser() {
        // Spring Security 拒绝空用户名；初始化后再由 AccountBo 提供真实主体。
        super("uninitialized", "", new ArrayList<GrantedAuthority>());
    }

    @Override
    public String getUsername() {
        return accountBo.getUsername();
    }

    @Override
    public String getPassword() {
        return accountBo.getPassword();
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    public void setAccountBo(AccountBo accountBo) {
        this.accountBo = accountBo;
    }

    public AccountBo getAccountBo() {
        return accountBo;
    }

    private List<String> roleAndPermList;

    public List<String> getRoleAndPermList() {
        return roleAndPermList;
    }

    public void setRoleAndPermList(List<String> roleAndPermList) {
        this.roleAndPermList = roleAndPermList;
    }

}
