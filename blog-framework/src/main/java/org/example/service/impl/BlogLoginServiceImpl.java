package org.example.service.impl;

import org.example.domain.ResponseResult;
import org.example.domain.entity.LoginUser;
import org.example.domain.entity.User;
import org.example.domain.vo.BlogUserLoginVo;
import org.example.domain.vo.UserInfoVo;
import org.example.service.BlogLoginService;
import org.example.utils.BeanCopyUtils;
import org.example.utils.JwtUtil;
import org.example.utils.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class BlogLoginServiceImpl implements BlogLoginService {
    @Autowired
    //注入AuthenticationManager，ProviderManager的父类
    private AuthenticationManager authenticationManager;
    @Autowired
    private RedisCache redisCache;
    @Override
    public ResponseResult login(User user) {
        //调用ProviderManager的方法进行认证,然后ProviderManager就会调用DaoAuthenticationProvider进行认证等方法，最终调用UserDetailsService进行查询
        //但他的默认查询的是磁盘，所以要重写UserDetailsService接口里的方法，查询数据库
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(user.getUserName(),user.getPassword());
        Authentication authenticate = authenticationManager.authenticate(authenticationToken);
        //然后重写userdetai的实现类
        //查到后对数据进行返回，若authenticate不为null，说明认证成功，则返回用户信息
        if(Objects.isNull(authenticate)){
            throw new RuntimeException("用户名或密码错误");
        }
        //认证成功后，根据用户ID生成token
        LoginUser loginUser = (LoginUser) authenticate.getPrincipal();
        String userId = loginUser.getUser().getId().toString();
        String jwt = JwtUtil.createJWT(userId);

        //把用户信息存入redis中
        redisCache.setCacheObject("login:" + userId, loginUser);

        //把token和userinfo返回给前端,其中token就是jwt
        //先把user封装成UserInfoVo,其中user在loginUser.getUser()中
        UserInfoVo userInfoVo = BeanCopyUtils.copyBean(loginUser.getUser(), UserInfoVo.class);
        BlogUserLoginVo blogUserLoginVo = new BlogUserLoginVo(jwt, userInfoVo);
        return ResponseResult.okResult(blogUserLoginVo);
    }

    @Override
    public ResponseResult logout() {
        //根据传入的token，解析token，获取userId
        // SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        //在JWTAuthenticationTokenFilter中已经把认证令牌uthenticationToken存入了SecurityContextHolder中，所以这里可以直接获取
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        Long userId = loginUser.getUser().getId();
        //根据userId从redis中删除用户信息，这样
        redisCache.deleteObject("login:" + userId);
        return ResponseResult.okResult();
    }
}
