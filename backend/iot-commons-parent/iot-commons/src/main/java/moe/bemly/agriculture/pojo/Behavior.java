package moe.bemly.agriculture.pojo;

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
@TableName("qf_behavior")
@ApiModel(value="Behavior对象", description="")
public class Behavior implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "id主键")
    @TableId(value = "behavior_id", type = IdType.ASSIGN_ID)
    private String behaviorId;

    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "访问时间")
    private Date visiteTime;

    @ApiModelProperty(value = "模块名字")
    private String modelName;

    @ApiModelProperty(value = "方法名字")
    private String methodName;

    @ApiModelProperty(value = "0:正在访问  1：访问成功    2：访问失败")
    private Integer status;

}
