package com.blog.modules.blog.service;

import com.blog.common.domain.vo.PageVO;
import com.blog.modules.article.domain.entity.Article;
import com.blog.modules.article.domain.vo.ArticleVO;
import com.blog.modules.blog.domain.dto.BlogArticleQueryDTO;
import com.blog.modules.blogconfig.domain.entity.BlogConfig;
import com.blog.modules.category.domain.entity.Category;
import com.blog.modules.link.domain.entity.FriendLink;
import com.blog.modules.openproject.domain.entity.OpenProject;
import com.blog.modules.tag.domain.entity.Tag;

import java.util.List;

/**
 * 博客前台业务接口
 *
 * @author xuesong.lei
 * @since 2026-02-24
 */
public interface BlogService {

    /**
     * 已发布文章列表（分页）
     */
    PageVO<ArticleVO> articles(BlogArticleQueryDTO dto);

    /**
     * 查询 RSS 订阅所需的最近 20 篇已发布文章
     */
    List<Article> recentPublishedArticlesForFeed();

    /**
     * 文章详情（含浏览量+1）
     */
    ArticleVO articleDetail(Long id);

    /**
     * 文章归档列表
     */
    List<ArticleVO> archives();

    /**
     * 搜索文章
     */
    PageVO<ArticleVO> search(BlogArticleQueryDTO dto);

    /**
     * 所有分类列表
     */
    List<Category> categories();

    /**
     * 所有标签列表
     */
    List<Tag> tags();

    /**
     * 友情链接列表
     */
    List<FriendLink> links();

    /**
     * 开源项目列表
     */
    List<OpenProject> openProjects();

    /**
     * 博客配置列表
     */
    List<BlogConfig> config();
}
