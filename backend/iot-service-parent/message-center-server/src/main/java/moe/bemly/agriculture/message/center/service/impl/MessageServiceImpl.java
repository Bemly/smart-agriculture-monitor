package moe.bemly.agriculture.message.center.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import moe.bemly.agriculture.constance.DeviceConstance;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.message.center.mapper.DeviceMapper;
import moe.bemly.agriculture.message.center.mapper.DeviceTopicMapper;
import moe.bemly.agriculture.message.center.mapper.MqttUserMapper;
import moe.bemly.agriculture.message.center.mapper.ProductMapper;
import moe.bemly.agriculture.message.center.mqtt.MqttProperties;
import moe.bemly.agriculture.message.center.pojo.MqttUser;
import moe.bemly.agriculture.message.center.service.MessageService;
import moe.bemly.agriculture.pojo.Device;
import moe.bemly.agriculture.pojo.DeviceTopic;
import moe.bemly.agriculture.pojo.Product;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.vo.DriverMqttAuthVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class MessageServiceImpl implements MessageService, BeanFactoryAware {

    @Resource
    private ProductMapper productMapper;

    @Resource
    private DeviceMapper deviceMapper;

    @Resource
    private MqttUserMapper mqttUserMapper;

    @Resource
    private DeviceTopicMapper deviceTopicMapper;

    private BeanFactory beanFactory;

    @Autowired
    private MqttProperties mqttProperties;

    @Transactional(rollbackFor = Exception.class)
    public DriverMqttAuthVo auth(DriverMqttAuthVo driverMqttAuthVo) {

        if (null == driverMqttAuthVo || StringUtils.isEmpty(driverMqttAuthVo.getDeviceKey()) ||
                StringUtils.isEmpty(driverMqttAuthVo.getDeviceSecret()) || StringUtils.isEmpty(driverMqttAuthVo.getProductKey())) {
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        QueryWrapper<Product> productQueryWrapper = new QueryWrapper<Product>();
        productQueryWrapper.eq("product_key", driverMqttAuthVo.getProductKey());
        Product product = productMapper.selectOne(productQueryWrapper);
        if (null == product) {
            throw new BusinessException(ResponseCode.PRODUCT_KEY_EXCEPTION.getCode(),
                    ResponseCode.PRODUCT_KEY_EXCEPTION.getMessage());
        }

        QueryWrapper<Device> deviceQueryWrapper = new QueryWrapper<Device>();
        deviceQueryWrapper.eq("device_key", driverMqttAuthVo.getDeviceKey());
        deviceQueryWrapper.eq("device_secret", driverMqttAuthVo.getDeviceSecret());

        deviceQueryWrapper.eq("product_id", product.getId());
        Device device = deviceMapper.selectOne(deviceQueryWrapper);
        if (null == device) {
            throw new BusinessException(ResponseCode.DEVICE_KEY_SECURITY_EXCEPTION.getCode(),
                    ResponseCode.DEVICE_KEY_SECURITY_EXCEPTION.getMessage());
        }

        device.setActive(2);

        deviceMapper.updateById(device);

        MqttUser mqttUser = addUsernameAndPasswordToMqttUser(product.getTenantId());

        platformSubscribleTopic(device.getDeviceKey());

        String url = mqttProperties.getUrl();
        url = url.replaceAll("//", "");

        String[] split = url.split(":");
        driverMqttAuthVo.setUrl(url);
        driverMqttAuthVo.setIp(split[1]);
        driverMqttAuthVo.setPort(Integer.parseInt(split[2]));
        driverMqttAuthVo.setUsername(mqttUser.getUsername());
        driverMqttAuthVo.setPassword(mqttUser.getPassword());
        driverMqttAuthVo.setTenantId(product.getTenantId());

        return driverMqttAuthVo;
    }

    public void platformSubscribleTopic(String deviceKey) {

        QueryWrapper<DeviceTopic> deviceTopicQueryWrapper = new QueryWrapper<DeviceTopic>();
        deviceTopicQueryWrapper.eq("device_key",deviceKey);

        List<DeviceTopic> deviceTopicList = deviceTopicMapper.selectList(deviceTopicQueryWrapper);
        if(null==deviceTopicList||deviceTopicList.size()!=2){
           throw new BusinessException(ResponseCode.DEVICE_KEY_EXCEPTION.getCode(),
                   ResponseCode.DEVICE_KEY_EXCEPTION.getMessage());
        }
        Object mqttInbound = beanFactory.getBean("mqttInbound");
        MqttPahoMessageDrivenChannelAdapter mqttSubscriber = (MqttPahoMessageDrivenChannelAdapter)mqttInbound;

        for (int i = 0; i <deviceTopicList.size() ; i++) {
            DeviceTopic deviceTopic = deviceTopicList.get(i);

            String topic = deviceTopic.getTopic();
            try {

                mqttSubscriber.addTopic(topic,mqttProperties.getQos());
                log.info("{}:主题订阅完成....",topic);
            }catch (Exception err){
                log.info("当前主题已经被订阅过....");
            }
        }
    }

    public MqttUser addUsernameAndPasswordToMqttUser(String tenantId) {

        QueryWrapper<MqttUser> mqttUserQueryWrapper = new QueryWrapper<MqttUser>();
        mqttUserQueryWrapper.eq("tenant_id", tenantId);

        MqttUser mqttUser = mqttUserMapper.selectOne(mqttUserQueryWrapper);
        if (null == mqttUser) {

            mqttUser = new MqttUser();

            mqttUser.setUsername(tenantId);
            mqttUser.setTenantId(tenantId);

            // broker 需要独立随机凭证，不能从租户标识或登录口令派生。
            mqttUser.setPassword(java.util.UUID.randomUUID().toString());
            mqttUser.setCreated(new Date());

            mqttUserMapper.insert(mqttUser);
        }
        return mqttUser;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
      this.beanFactory=beanFactory;
    }
}
