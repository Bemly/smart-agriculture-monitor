package moe.bemly.agriculture.vo;

import lombok.Data;

@Data
public class DeviceVo {

    private Long id;

    private String deviceKey;

    private String name;

    private Integer active;

    private String tenantId;
}
