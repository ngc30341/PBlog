package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.constants.SystemConstants;
import org.example.domain.ResponseResult;
import org.example.domain.entity.Article;
import org.example.domain.entity.Category;
import org.example.domain.vo.ArticleDetailVo;
import org.example.domain.vo.ArticleListVo;
import org.example.domain.vo.HotArticleVo;
import org.example.domain.vo.PageVo;
import org.example.mapper.ArticleMapper;
import org.example.mapper.CategoryMapper;

import org.example.service.ArticleService;
import org.example.utils.BeanCopyUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public ResponseResult hotArticleList() {
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        //查询正式文章
        //页数不使用字面值，使用常量SystemConstants.ARTICLE_STATUS_NORMAL
        queryWrapper.eq(Article::getStatus, SystemConstants.ARTICLE_STATUS_NORMAL);
        //按浏览量进行排序
        queryWrapper.orderByDesc(Article::getViewCount);
        //最多查询10条,使用分页实现
        Page<Article> page = new Page<>(1, 10);
        page(page, queryWrapper);//查询，并将结果返回到page对象中
        //使用page.getRecords()方法获取结果,并将结果返回到对象列表中，并使用okResult传入具体的数据
        List<Article> articles = page.getRecords();
        List<HotArticleVo> articleVos = new ArrayList<>();
        //为了返回前端需要的数据，要进行数据封装，创建一个vo对象HotArticleVo，设置前端想要返回的数据，通过Bean拷贝，将数据拷贝到vo对象中
        /*for (Article article : articles){
            HotArticleVo vo = new HotArticleVo();
            BeanUtils.copyProperties(article,vo);
            articleVos.add(vo);
        }*/
        //使用定义的BeanCopyUtils工具类进行数据封装
        List<HotArticleVo> vo= BeanCopyUtils.copyBeanList(articles, HotArticleVo.class);
        return ResponseResult.okResult(vo);

    }

    @Override
    public ResponseResult articleList(Integer pageNum, Integer pageSize, Long categoryId) {

        //查询文章并封装成ResponseResult返回
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        // 如果 有categoryId 就要 查询时要和传入的相同
        queryWrapper.eq(categoryId != null && categoryId > 0, Article::getCategoryId, categoryId);
        //只能查询正式发布的文章status=0
        queryWrapper.eq(Article::getStatus, SystemConstants.ARTICLE_STATUS_NORMAL);
        //置顶文章放在前面 is_top = 1
        queryWrapper.orderByDesc(Article::getIsTop);

        //进行分页查询
        Page<Article> page = new Page<>(pageNum, pageSize);
        page(page, queryWrapper);
        //查询分类名
        List<Article> articles = page.getRecords();
        //根据categoryId查询分类名categoryName
        //使用for循环的形式
        for (Article article : articles){

            Category entoty=categoryMapper.selectById(article.getCategoryId());
            //将查询到的分类名设置到article对象中
            if (entoty != null) {
                article.setCategoryName(entoty.getName());
            }

        }
        //使用Stream流的形式



        //进行VO封装,先进行列表数据转换，再进行分页数据转换
        List<ArticleListVo> articleListVos=BeanCopyUtils.copyBeanList(page.getRecords(), ArticleListVo.class);
        PageVo pageVo = new PageVo(articleListVos, page.getTotal());
        return ResponseResult.okResult(pageVo);

    }

    @Override
    public ResponseResult getArticleDetail(Long id) {
        Article article = getById(id);
        ArticleDetailVo articleDetailVo = BeanCopyUtils.copyBean(article, ArticleDetailVo.class);
        Long categoryId = article.getCategoryId();
        if(categoryId != null){
            articleDetailVo.setCategoryName(categoryMapper.selectById(categoryId).getName());
        }
        return ResponseResult.okResult(articleDetailVo);
    }
}
