package org.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.domain.ResponseResult;
import org.example.domain.entity.User;

public interface UserService extends IService<User> {
    ResponseResult userInfo();
}
