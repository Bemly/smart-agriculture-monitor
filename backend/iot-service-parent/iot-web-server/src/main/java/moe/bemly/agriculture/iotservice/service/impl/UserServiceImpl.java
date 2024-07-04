package moe.bemly.agriculture.iotservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.mapper.UserRoleMapper;
import moe.bemly.agriculture.pojo.User;
import moe.bemly.agriculture.iotservice.mapper.UserMapper;
import moe.bemly.agriculture.iotservice.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import moe.bemly.agriculture.pojo.UserRole;
import moe.bemly.agriculture.utils.AliOssCloudUtils;
import moe.bemly.agriculture.utils.FileNameUtils;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.vo.UserConditionVo;
import lombok.extern.slf4j.Slf4j;
import moe.bemly.agriculture.service.IJwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private  UserMapper userMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Resource
    private IJwtService jwtService;

    @Override
    public IPage<User> listByPage(Integer currentPage, Integer pageSize) {
        if(null==currentPage||pageSize==null){
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        IPage<User> page=new Page<>();
        page.setCurrent(currentPage);
        page.setSize(pageSize);
        page=userMapper.selectPage(page,null);
        return page;

    }

    @Override
    public IPage<User> listByCondition(UserConditionVo userConditionVo) {
        if(null==userConditionVo.getPageIndex()||userConditionVo.getPageSize()==null){
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        IPage<User> userIPage=new Page<>();
        userIPage.setCurrent(userConditionVo.getPageIndex());
        userIPage.setSize(userConditionVo.getPageSize());

        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        if(!StringUtils.isEmpty(userConditionVo.getUsername())){
            userQueryWrapper.like("user_name",userConditionVo.getUsername());
        }
        if(!StringUtils.isEmpty(userConditionVo.getNickName())){
            userQueryWrapper.like("nick_name",userConditionVo.getNickName());
        }

        userIPage=userMapper.selectPage(userIPage,userQueryWrapper);
        return userIPage;
    }

    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    @Override
    public void deleteById(Long id, HttpServletRequest req) {
        if(null==id){
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        String loginId= jwtService.getId(jwtService.getToken(req, "token"));

        if(StringUtils.equals(loginId,String.valueOf(id))){
            throw new BusinessException(ResponseCode.USER_DELETE_EXCEPTION.getCode(),
                    ResponseCode.USER_DELETE_EXCEPTION.getMessage());
        }

        UpdateWrapper<UserRole> userRoleUpdateWrapper = new UpdateWrapper<>();
        userRoleUpdateWrapper.eq("user_id",id);

        userRoleMapper.delete(userRoleUpdateWrapper);

        userMapper.deleteById(id);
    }

    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    @Override
    public void deleteByIds(String ids,HttpServletRequest req) {
        if(StringUtils.isEmpty(ids)){
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        String loginId= jwtService.getId(jwtService.getToken(req, "token"));

        String[] idsArray = ids.split("[,\\s]+");
        for (int i = 0; i <idsArray.length ; i++) {
            String idStr = idsArray[i];

            long idLong = Long.parseLong(idStr);

            if(StringUtils.equals(loginId,String.valueOf(idLong))){
                throw new BusinessException(ResponseCode.USER_DELETE_EXCEPTION.getCode(),
                        ResponseCode.USER_DELETE_EXCEPTION.getMessage());
            }

            deleteById(idLong,req);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addUser(User user, MultipartFile file) throws IOException {

        checkParam(user,file);

        String photoUrl=uploadPhotoToOSS(file);
        log.info("图片的互联网地址:{}",photoUrl);

        user.setPhoto(photoUrl);

        user.setEnable(1);

        String encodePassword = passwordEncoder.encode(user.getPassword());

        user.setPassword(encodePassword);

        userMapper.insert(user);
        log.info("添加用户信息到数据库成功");

        addUserRole(user);
        log.info("添加用户角色信息到数据库成功");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateByUserId(User user) {

        if (null == user || user.getId() == null) {
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        if (StringUtils.isEmpty(user.getPassword())) {
            // 空口令表示不修改，防止把空串哈希后覆盖原口令。
            user.setPassword(null);
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        userMapper.updateById(user);
    }

    public String uploadPhotoToOSS(MultipartFile file) throws IOException {

        String fileName = FileNameUtils.createFileName(".jpg");
        AliOssCloudUtils aliOssCloudUtils = new AliOssCloudUtils();
        return aliOssCloudUtils.uploadFile2OSS(file.getInputStream(),fileName);
    }

    public void addUserRole(User user) {
        for (int i = 0; i < user.getCheckedRoles().length; i++) {

            Long roleId = user.getCheckedRoles()[i];

            Long userId = user.getId();

            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);

            userRoleMapper.insert(userRole);
        }
    }

    public void checkParam(User user, MultipartFile file) {
        if(null==user || StringUtils.isEmpty(user.getUserName())||StringUtils.isEmpty(user.getNickName())||StringUtils.isEmpty(user.getRealName())||StringUtils.isEmpty(user.getPassword())||StringUtils.isEmpty(user.getEmail())||StringUtils.isEmpty(user.getPhone())){
          throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                  ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }
        if(file==null){
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }
    }
}
