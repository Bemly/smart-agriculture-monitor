package moe.bemly.agriculture.iotservice.mapper;

import moe.bemly.agriculture.pojo.Menu;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import moe.bemly.agriculture.vo.MenuVo;

import java.util.List;

public interface MenuMapper extends BaseMapper<Menu> {

    List<Menu> listByRoleId(Long roleId);

    List<Menu> ListMenuAndPermsByRoleId(Long roleId);
}
