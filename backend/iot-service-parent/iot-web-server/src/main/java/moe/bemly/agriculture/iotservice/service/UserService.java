package moe.bemly.agriculture.iotservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import moe.bemly.agriculture.pojo.User;
import com.baomidou.mybatisplus.extension.service.IService;
import moe.bemly.agriculture.vo.UserConditionVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

public interface UserService extends IService<User> {

    IPage<User> listByPage(Integer currentPage, Integer pageSize);

    IPage<User> listByCondition(UserConditionVo userConditionVo);

    void deleteById(Long id, HttpServletRequest req);

    void deleteByIds(String ids,HttpServletRequest req);

    void addUser(User user, MultipartFile file) throws IOException;

    void updateByUserId(User user);
}
