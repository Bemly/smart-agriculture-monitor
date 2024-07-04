package moe.bemly.agriculture.iotservice.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import moe.bemly.agriculture.iotservice.mapper.UserMapper;
import moe.bemly.agriculture.iotservice.mapper.UserRoleMapper;
import moe.bemly.agriculture.pojo.User;
import moe.bemly.agriculture.pojo.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

@Component
public class AdminBootstrap implements ApplicationRunner {

    @Value("${BOOTSTRAP_ADMIN_USERNAME:}")
    private String adminUsername;

    @Value("${BOOTSTRAP_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Value("${BOOTSTRAP_ADMIN_ROLE_ID:1}")
    private Long adminRoleId;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        if (adminUsername == null || adminUsername.trim().isEmpty()
                || adminPassword == null || adminPassword.trim().isEmpty()) {
            return;
        }

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", adminUsername.trim());
        if (userMapper.selectCount(queryWrapper) > 0) {
            return;
        }

        // 初始账号只从部署环境读取，密码经 BCrypt 编码后落库。
        Date now = new Date();
        User user = new User();
        user.setUserName(adminUsername.trim());
        user.setPassword(passwordEncoder.encode(adminPassword));
        user.setNickName("示例管理员");
        user.setRealName("示例管理员");
        user.setPhone("00000000000");
        user.setEmail("admin@example.com");
        user.setEnable(1);
        user.setDeleted(0);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        userMapper.insert(user);

        UserRole userRole = new UserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(adminRoleId);
        userRole.setCreateTime(now);
        userRoleMapper.insert(userRole);
    }
}
