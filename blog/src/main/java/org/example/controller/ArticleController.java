package org.example.controller;

import com.alibaba.fastjson.JSON;
import org.example.domain.ResponseResult;
import org.example.domain.entity.Article;

import org.example.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/article")
public class ArticleController {
    @Autowired
    private ArticleService articleService;
    /*@GetMapping("/list")
    public List<Article> list() {
        return articleService.list();
    }*/
    //统一响应ResponseResult类型
    @GetMapping("/hotArticleList")
    public ResponseResult hotArticleList() {
        //查询热门文章，封装成ResponseResult返回
       ResponseResult result= articleService.hotArticleList();
       return result;

    }
    //分页查询文章列表，返回文章的ID，标题，简介，缩略图，分类名称，是否置顶
    @GetMapping("/articleList")
    //pagesize:每页显示的条数
    //pagenum:当前页码
    public ResponseResult articleList(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) Long categoryId) {
        return articleService.articleList(pageNum, pageSize, categoryId);
    }
    /*public ResponseResult articleList(Integer pageNum, Integer pageSize, Long categoryId) {
        return articleService.articleList(pageNum,pageSize,categoryId);
    }*/

    @GetMapping("/{id}")
    public ResponseResult getArticleDetail(@PathVariable("id") Long id) {
        return articleService.getArticleDetail(id);
    }
}
