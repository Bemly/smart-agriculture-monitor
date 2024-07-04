package moe.bemly.agriculture.message.center.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("qf_mqtt_user")
@ApiModel(value="MqttUser对象", description="")
public class MqttUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "mqtt客户端连接用户名")
    private String username;

    @ApiModelProperty(value = "mqtt客户端连接密码")
    private String password;

    @ApiModelProperty(value = "盐值")
    private String salt;

    @ApiModelProperty(value = "是否为超级管理员")
    private Boolean isSuperuser;

    @ApiModelProperty(value = "创建时间")
    private Date created;

    @ApiModelProperty(value = "租户ID")
    private String tenantId;

}
