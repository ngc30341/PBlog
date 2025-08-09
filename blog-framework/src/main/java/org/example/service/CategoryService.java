package org.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.domain.ResponseResult;
import org.example.domain.entity.Category;

public interface CategoryService extends IService<Category> {

    ResponseResult getCategoryList();
}
