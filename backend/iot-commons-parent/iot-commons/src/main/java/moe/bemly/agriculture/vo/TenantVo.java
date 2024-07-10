package moe.bemly.agriculture.vo;

import lombok.Data;

import java.util.Date;

@Data
public class TenantVo {

    private String id;

    private String name;

    private String companyName;

    private String companyCode;

    private Integer enable;

    private String description;

    private Date createTime;

    private Integer auditStatus;

    private String phone;
}
