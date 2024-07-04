package moe.bemly.agriculture.pojo;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("qf_user")
@ApiModel(value="User对象", description="管理员用户表")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "昵称")
    private String nickName;

    @ApiModelProperty(value = "真实名字")
    private String realName;

    @ApiModelProperty(value = "用户名，需要加密存储，可用于登录")
    private String userName;

    @ApiModelProperty(value = "密码，需要加密存储")
    private String password;

    @ApiModelProperty(value = "手机号，需要加密存储，可用于登录")
    private String phone;

    @ApiModelProperty(value = "邮箱，需要加密存储，可用于登录")
    private String email;

    @ApiModelProperty(value = "是否可用,1可用,2不可用")
    private Integer enable;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "修改时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @ApiModelProperty(value = "逻辑删标识")
    @TableLogic
    private Integer deleted;

    @ApiModelProperty(value = "用户头像")
    @TableField(exist = false)
    private String photo;

    @TableField(exist = false)

    private Long[] checkedRoles;

}
