package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.constants.SystemConstants;
import org.example.domain.ResponseResult;
import org.example.domain.entity.Link;
import org.example.domain.vo.LinkVo;
import org.example.mapper.LinkMapper;
import org.example.service.LinkService;
import org.example.utils.BeanCopyUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LinkServiceImpl extends ServiceImpl<LinkMapper, Link> implements LinkService {


    @Override
    public ResponseResult getAllLink() {
        LambdaQueryWrapper<Link> queryWrapper = new LambdaQueryWrapper<>();
        //queryWrapper.eq(Link::getDelFlag, SystemConstants.LINK_STATUS_NORMAL);
        queryWrapper.eq(Link::getStatus, SystemConstants.Link_tongguo);
        List<Link> list = list(queryWrapper);
        List<LinkVo> vos= BeanCopyUtils.copyBeanList(list, LinkVo.class);
        return ResponseResult.okResult(vos);
    }
}
