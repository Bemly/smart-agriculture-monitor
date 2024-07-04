package moe.bemly.agriculture.iotservice.mapper;

import moe.bemly.agriculture.pojo.Menu;
import moe.bemly.agriculture.pojo.Role;
import moe.bemly.agriculture.pojo.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserMapper extends BaseMapper<User> {

    List<Role> findRolesByUserId(Long id);

    List<Menu> findMenuByUserId(Long id);

    List<Menu> findMenuById(Long id);

}
