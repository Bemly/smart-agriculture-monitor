package moe.bemly.agriculture.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceCmd implements Serializable {

    private String id;

    private String tenantId;

    private String productKey;

    private String deviceKey;

    private Integer deviceSubCode;

    private String cmdName;

    private String value;

    private Date createTime;
}