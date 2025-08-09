package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.domain.entity.User;

@Mapper
/**
 * 用户表(User)表数据库访问层
 *
 * @author makejava
 * @since 2025-08-08 22:54:26
 */
public interface UserMapper extends BaseMapper<User> {

}
