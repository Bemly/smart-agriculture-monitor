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
@TableName("qf_area")
@ApiModel(value="Area对象", description="行政区划表")
public class Area implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "行政区划代码")
    @TableId(value = "code", type = IdType.ASSIGN_ID)
    private Integer code;

    @ApiModelProperty(value = "名字")
    private String name;

    @ApiModelProperty(value = "等级:1-省级;2-地级市;3-区/县;4-乡/镇")
    private Integer level;

    @ApiModelProperty(value = "类型:1-省;2-自治区;3-直辖市;4-特别行政区;5-地级市;6-地区;7-自治州;8-盟;9-市辖区;10-县;11- 县级市;12-自治县;13-旗;14-自治旗;15-特区;16-林区")
    private Integer type;

    @ApiModelProperty(value = "简称")
    private String abname;

    @ApiModelProperty(value = "所属行政区划代码")
    private Integer pid;

    @ApiModelProperty(value = "所属行政区划名字")
    private String pname;

    @ApiModelProperty(value = "备注")
    private String note;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}
