package moe.bemly.agriculture.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CmdParamVo {

    private String deviceKey;

    private Integer deviceSubCode;

    private String cmdName;

    private String value;
}
