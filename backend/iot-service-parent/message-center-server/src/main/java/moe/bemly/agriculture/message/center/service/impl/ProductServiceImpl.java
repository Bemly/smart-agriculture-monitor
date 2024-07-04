package moe.bemly.agriculture.message.center.service.impl;

import moe.bemly.agriculture.message.center.mapper.ProductMapper;
import moe.bemly.agriculture.message.center.service.ProductService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import moe.bemly.agriculture.pojo.Product;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

}
