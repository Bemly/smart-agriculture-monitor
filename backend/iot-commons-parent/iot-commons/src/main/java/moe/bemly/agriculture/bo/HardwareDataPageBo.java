package moe.bemly.agriculture.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HardwareDataPageBo {

    private Integer total;

    private List<String> contentJson;

}
