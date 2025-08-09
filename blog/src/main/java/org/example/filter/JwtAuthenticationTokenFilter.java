package org.example.filter;

import com.alibaba.fastjson.JSON;
import com.mysql.cj.util.StringUtils;
import io.jsonwebtoken.Claims;
import org.example.domain.ResponseResult;
import org.example.domain.entity.LoginUser;
import org.example.enums.AppHttpCodeEnum;
import org.example.utils.JwtUtil;
import org.example.utils.RedisCache;
import org.example.utils.WebUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;
@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {
    @Autowired
    private RedisCache redisCache;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //获取请求体的token
        String token = request.getHeader("token");
        //判断token是否存在,若不存在，则直接放行，因为这些接口不需要认证
        if (StringUtils.isNullOrEmpty(token)) {
            filterChain.doFilter(request, response);
            return;
        }
        //存在则进行解析，获取用户id
        //根据token获得UserId
        Claims claims;
        try {
            claims = JwtUtil.parseJWT(token);
        } catch (Exception e) {
            //解析失败，说明token不合法
            //要么token过期，要么token被修改过不合法
            //响应体告诉前端重新登录
            ResponseResult result = ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            WebUtils.renderString(response, JSON.toJSONString(result));
            return;
        }
        String userId = claims.getSubject();
        //根据userid从redis中获取用户信息
        LoginUser loginUser = redisCache.getCacheObject("bloglogin:" + userId);
        //如果获取不到
        if(Objects.isNull(loginUser)){
            //说明登录过期  提示重新登录
            ResponseResult result = ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            WebUtils.renderString(response, JSON.toJSONString(result));
            return;
        }
        //将用户信息存入SecurityContextHolder，因为后面的一些其它过滤器要从SecurityContextHolder中获取用户信息
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginUser,null,null);
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        filterChain.doFilter(request, response);


    }
}
