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
@TableName("qf_model_data")
@ApiModel(value="ModelData对象", description="租户物模型属性数据表")
public class ModelData implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "租户物模型主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "设备ID")
    private Long deviceId;

    @ApiModelProperty(value = "物模型类型：1.读取型；2.写入型；3.读写型")
    private Integer type;

    @ApiModelProperty(value = "租户id。-1表示系统内置物模型")
    private Long tenantId;

    @ApiModelProperty(value = "租户物模型属性名称")
    private String propertyName;

    @ApiModelProperty(value = "租户物模型属性值")
    private String propertyValue;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "是否删除")
    private Integer deleted;

}
