package moe.bemly.agriculture.vo;

import moe.bemly.agriculture.pojo.Menu;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MenuVo {

    private String menuId;

    private String icon;

    private String index;

    private String title;

    private String parentId;

    private List<MenuVo> subs;

}
