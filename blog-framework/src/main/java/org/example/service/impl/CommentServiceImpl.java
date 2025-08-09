package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.constants.SystemConstants;
import org.example.domain.ResponseResult;
import org.example.domain.entity.Comment;
import org.example.domain.entity.User;
import org.example.domain.vo.CommentVo;
import org.example.domain.vo.PageVo;
import org.example.mapper.CommentMapper;
import org.example.mapper.UserMapper;
import org.example.service.CommentService;
import org.example.utils.BeanCopyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public ResponseResult commentList(Long articleId, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getArticleId,articleId);
        queryWrapper.eq(Comment::getRootId, SystemConstants.comment_root_id);
        Page< Comment> page = new Page<>(pageNum,pageSize);
        page(page,queryWrapper);
        List<CommentVo> commentVos = toCommentVoList(page.getRecords());
        PageVo pageVo=new PageVo(commentVos,page.getTotal());
        return ResponseResult.okResult(pageVo);


    }
    private List<CommentVo> toCommentVoList(List<Comment> list){
        List<CommentVo> commentVos = BeanCopyUtils.copyBeanList(list, CommentVo.class);
        for(CommentVo commentVo:commentVos){
            commentVo.setUsername(userMapper.selectById(commentVo.getCreateBy()).getUserName());
            //不是根评论才进行查询
            if(commentVo.getToCommentUserId()!=-1){
                commentVo.setToCommentUserName(userMapper.selectById(commentVo.getToCommentUserId()).getUserName());
            }

            //查询根评论对应的子评论
            List<CommentVo> children=getChildren(commentVo.getId());
            commentVo.setChildren( children);


        }
        return commentVos;
    }

    private List<CommentVo> getChildren(Long id) {
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getRootId,id);
        queryWrapper.orderByAsc(Comment::getCreateTime);
        List<Comment> comments = list(queryWrapper);
        return toCommentVoList(comments);
    }
}

