package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.pojo.ModelData;
import moe.bemly.agriculture.iotservice.mapper.ModelDataMapper;
import moe.bemly.agriculture.iotservice.service.ModelDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ModelDataServiceImpl extends ServiceImpl<ModelDataMapper, ModelData> implements ModelDataService {

}
