package com.blog.modules.blog.controller;

import com.blog.common.result.ResultResponseWrapper;
import com.blog.modules.article.domain.entity.Article;
import com.blog.modules.blog.service.BlogService;
import com.blog.modules.blogconfig.domain.entity.BlogConfig;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.net.URI;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

/**
 * RSS XML 响应及空订阅源测试
 */
class BlogRssControllerTest {

    private final BlogService blogService = mock(BlogService.class);
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new BlogRssController(blogService, URI.create("https://oomecho.cn/")))
            .setControllerAdvice(new ResultResponseWrapper())
            .build();

    @Test
    void servesRawRssWithArticleLinksAndEscapedText() throws Exception {
        BlogConfig config = new BlogConfig();
        config.setConfigKey("site_name");
        config.setConfigValue("开发 & 随笔");
        when(blogService.config()).thenReturn(Collections.singletonList(config));
        Article article = new Article()
                .setId(123L)
                .setTitle("Java <XML>")
                .setSummary("摘要 & 示例")
                .setCreateTime(Date.from(Instant.parse("2026-12-11T01:30:00Z")));
        when(blogService.recentPublishedArticlesForFeed()).thenReturn(Collections.singletonList(article));

        mvc.perform(get("/blog/rss.xml"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/rss+xml;charset=UTF-8"))
                .andExpect(xpath("/rss/@version").string("2.0"))
                .andExpect(xpath("/rss/channel/title").string("开发 & 随笔"))
                .andExpect(xpath("/rss/channel/item/title").string("Java <XML>"))
                .andExpect(xpath("/rss/channel/item/description").string("摘要 & 示例"))
                .andExpect(xpath("/rss/channel/item/link").string("https://oomecho.cn/article/123"))
                .andExpect(xpath("/rss/channel/item/guid").string("https://oomecho.cn/article/123"))
                .andExpect(xpath("/rss/channel/item/pubDate").string("Fri, 11 Dec 2026 01:30:00 GMT"));
    }

    @Test
    void servesAnEmptyFeedWhenThereAreNoPublishedArticles() throws Exception {
        when(blogService.config()).thenReturn(Collections.emptyList());
        when(blogService.recentPublishedArticlesForFeed()).thenReturn(Collections.emptyList());

        mvc.perform(get("/blog/rss.xml"))
                .andExpect(status().isOk())
                .andExpect(xpath("/rss/channel/title").string("我的博客"))
                .andExpect(xpath("/rss/channel/item").nodeCount(0));
    }
}
