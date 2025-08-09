package org.example.controller;

import com.mysql.cj.util.StringUtils;
import org.example.domain.ResponseResult;
import org.example.domain.entity.User;
import org.example.enums.AppHttpCodeEnum;
import org.example.exception.SystemException;
import org.example.service.BlogLoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
//登录流程
//
//​	①自定义登录接口
//
//​				调用ProviderManager的方法进行认证 如果认证通过生成jwt
//
//​				把用户信息存入redis中
//
//​	②自定义UserDetailsService
//
//​				在这个实现类中去查询数据库
//
//​	注意配置passwordEncoder为BCryptPasswordEncoder
public class BlogLoginController {
    @Autowired
    private BlogLoginService blogLoginService;
    @PostMapping("/login")
    //@RequestBody 是 Spring MVC 中用于将 HTTP 请求体绑定到方法参数的注解，主要用于处理非表单数据（如 JSON、XML 等）

    public ResponseResult login(@RequestBody User user ) {
        if(StringUtils.isNullOrEmpty(user.getUserName())){
            throw new SystemException(AppHttpCodeEnum.REQUIRE_USERNAME);
        }
        return blogLoginService.login(user);

    }
    @PostMapping("/logout")
    public ResponseResult logout(){
        return blogLoginService.logout();
    }
}
