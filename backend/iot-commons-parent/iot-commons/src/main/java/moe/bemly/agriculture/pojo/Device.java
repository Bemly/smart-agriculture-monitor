package moe.bemly.agriculture.pojo;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("qf_device")
@ApiModel(value="Device对象", description="设备表")
public class Device implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "设备名称")
    private String name;

    @ApiModelProperty(value = "设备标识")
    private String deviceKey;

    @ApiModelProperty(value = "设备类型")
    private Long deviceTypeId;

    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @ApiModelProperty(value = "是否删除 ： 0 未删除   1删除")
    @TableLogic
    private Boolean deleted;

    @ApiModelProperty(value = "所属产品")
    private Long productId;

    @ApiModelProperty(value = "父设备")
    private Long parentId;

    @ApiModelProperty(value = "租户ID")
    private String tenantId;

    @ApiModelProperty(value = "分组ID")
    private Long groupId;

    @ApiModelProperty(value = "设备激活状态:1未激活, 2激活")
    private Integer active;

    @ApiModelProperty(value = "设备认证秘钥")
    private String deviceSecret;

    @ApiModelProperty(value = "设备在关联产品中的唯一编号，同一个产品下的多个设备编号不能重复")
    private Integer deviceIndex;

    @Version
    private Integer version;

}
