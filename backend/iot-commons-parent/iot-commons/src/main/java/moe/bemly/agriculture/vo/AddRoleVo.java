package moe.bemly.agriculture.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddRoleVo {

 private String name;

 private String[] menuChecked;
}
