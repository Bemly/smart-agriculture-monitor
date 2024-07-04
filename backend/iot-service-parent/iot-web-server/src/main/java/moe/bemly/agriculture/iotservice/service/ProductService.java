package moe.bemly.agriculture.iotservice.service;

import moe.bemly.agriculture.pojo.Product;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;

public interface ProductService extends IService<Product> {

    void addProdcut(Product product, HttpServletRequest req);
}
