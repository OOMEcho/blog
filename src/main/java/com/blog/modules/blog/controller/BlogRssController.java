package com.blog.modules.blog.controller;

import com.blog.modules.article.domain.entity.Article;
import com.blog.modules.blog.service.BlogService;
import com.blog.modules.blogconfig.domain.entity.BlogConfig;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 博客 RSS 订阅接口
 *
 * @since 2026-12-11
 */
@RestController
@Api(tags = "博客前台接口")
@RequestMapping("/blog")
public class BlogRssController {

    private static final String RSS_CONTENT_TYPE = "application/rss+xml";
    private static final DateTimeFormatter RSS_DATE = DateTimeFormatter.RFC_1123_DATE_TIME.withZone(ZoneOffset.UTC);

    private final BlogService blogService;

    private final URI siteUrl;

    public BlogRssController(BlogService blogService,
                             @Value("${blog.public-site-url:https://oomecho.cn/}") URI siteUrl) {
        this.blogService = blogService;
        this.siteUrl = siteUrl;
    }

    @ApiOperation("博客 RSS 订阅")
    @GetMapping(value = "/rss.xml", produces = RSS_CONTENT_TYPE)
    public void rss(HttpServletResponse response) throws IOException, XMLStreamException {
        List<Article> articles = blogService.recentPublishedArticlesForFeed();
        String siteName = blogService.config().stream()
                .filter(config -> "site_name".equals(config.getConfigKey()))
                .map(BlogConfig::getConfigValue)
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse("我的博客");

        // 直接写入 RSS XML，避免被统一响应包装成 JSON。
        String encoding = StandardCharsets.UTF_8.name();
        response.setCharacterEncoding(encoding);
        response.setContentType(RSS_CONTENT_TYPE);
        XMLStreamWriter xml = XMLOutputFactory.newFactory().createXMLStreamWriter(response.getOutputStream(), encoding);
        try {
            xml.writeStartDocument(encoding, "1.0");
            xml.writeStartElement("rss");
            xml.writeAttribute("version", "2.0");
            xml.writeStartElement("channel");
            writeElement(xml, "title", siteName);
            writeElement(xml, "link", siteUrl.toString());
            writeElement(xml, "description", siteName + "的最新文章");
            for (Article article : articles) {
                String articleUrl = siteUrl.resolve("/article/" + article.getId()).toString();
                xml.writeStartElement("item");
                writeElement(xml, "title", article.getTitle());
                writeElement(xml, "link", articleUrl);
                writeElement(xml, "guid", articleUrl);
                writeElement(xml, "description", article.getSummary() == null ? "" : article.getSummary());
                // 文章表没有独立的发布时间字段，使用创建时间。
                if (article.getCreateTime() != null) {
                    writeElement(xml, "pubDate", RSS_DATE.format(article.getCreateTime().toInstant()));
                }
                xml.writeEndElement();
            }
            xml.writeEndElement();
            xml.writeEndElement();
            xml.writeEndDocument();
            xml.flush();
        } finally {
            xml.close();
        }
    }

    private static void writeElement(XMLStreamWriter xml, String name, String text) throws XMLStreamException {
        xml.writeStartElement(name);
        xml.writeCharacters(text);
        xml.writeEndElement();
    }
}
