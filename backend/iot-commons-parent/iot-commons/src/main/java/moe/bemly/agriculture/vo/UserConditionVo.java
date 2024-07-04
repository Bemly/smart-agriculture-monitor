package moe.bemly.agriculture.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserConditionVo {

 private String username;

 private String nickName;

 private Integer pageIndex;

 private Integer pageSize;

}
