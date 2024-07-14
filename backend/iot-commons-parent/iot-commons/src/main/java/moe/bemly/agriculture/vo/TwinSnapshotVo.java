package moe.bemly.agriculture.vo;

import lombok.Data;

import java.util.Date;
import java.util.Map;

@Data
public class TwinSnapshotVo {

    private Long deviceId;

    private String deviceKey;

    private String deviceName;

    private Integer active;

    private Map<String, Object> data;

    private Date readAt;
}
