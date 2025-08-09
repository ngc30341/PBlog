package org.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.domain.ResponseResult;
import org.example.domain.entity.Link;

public interface LinkService extends IService<Link> {
    ResponseResult getAllLink();
}
