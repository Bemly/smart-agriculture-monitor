package moe.bemly.agriculture.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DriverMqttAuthVo {

   @ApiModelProperty(value = "产品标识")
    private String productKey;

   @ApiModelProperty(value = "设备标识")
    private String deviceKey;

   @ApiModelProperty(value = "设备秘钥")
    private String deviceSecret;

   @ApiModelProperty(value = "mqtt服务器url地址")
    private String url;

   @ApiModelProperty(value = "mqtt服务器ip地址")
    private String ip;

   @ApiModelProperty(value = "mqtt服务器端口号")
    private Integer port;

   @ApiModelProperty(value = "mqtt服务器用户名")
    private String username;

   @ApiModelProperty(value = "mqtt服务器密码")
    private String password;

   @ApiModelProperty(value = "租户ID")
    private String tenantId;
}