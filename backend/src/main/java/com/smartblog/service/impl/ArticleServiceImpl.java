package com.smartblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartblog.dto.ArticleRequest;
import com.smartblog.entity.Article;
import com.smartblog.mapper.ArticleMapper;
import com.smartblog.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String ARTICLE_CACHE_KEY = "article:";
    private static final String ARTICLE_LIST_CACHE_KEY = "article:list:";

    @Override
    @SuppressWarnings("unchecked")
    public IPage<Article> listArticles(int page, int size, String category) {
        String cacheKey = ARTICLE_LIST_CACHE_KEY + page + ":" + size + ":" + (category != null ? category : "all");

        // 尝试从 Redis 获取缓存的记录列表和总数
        @SuppressWarnings("unchecked")
        List<Article> cachedRecords = (List<Article>) redisTemplate.opsForValue().get(cacheKey + ":records");
        Object totalObj = redisTemplate.opsForValue().get(cacheKey + ":total");
        
        if (cachedRecords != null && totalObj != null) {
            long cachedTotal = totalObj instanceof Long ? (Long) totalObj : ((Number) totalObj).longValue();
            Page<Article> cachedPage = new Page<>(page, size, cachedTotal);
            cachedPage.setRecords(cachedRecords);
            return cachedPage;
        }

        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1);  // 只查已发布
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Article::getCategory, category);
        }
        wrapper.orderByDesc(Article::getCreatedAt);

        Page<Article> pageParam = new Page<>(page, size);
        IPage<Article> result = articleMapper.selectPage(pageParam, wrapper);

        // 分别缓存记录列表和总数（避免 IPage 反序列化问题）
        redisTemplate.opsForValue().set(cacheKey + ":records", result.getRecords(), Duration.ofMinutes(10));
        redisTemplate.opsForValue().set(cacheKey + ":total", result.getTotal(), Duration.ofMinutes(10));

        return result;
    }

    @Override
    public Article getArticleById(Long id) {
        String cacheKey = ARTICLE_CACHE_KEY + id;

        // 先从 Redis 获取
        Article cached = (Article) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            articleMapper.incrementViewCount(id);
            return cached;
        }

        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new IllegalArgumentException("文章不存在");
        }

        // 缓存1小时
        redisTemplate.opsForValue().set(cacheKey, article, Duration.ofHours(1));
        // 浏览量+1
        articleMapper.incrementViewCount(id);

        return article;
    }

    @Override
    public List<Article> searchArticles(String keyword) {
        return articleMapper.searchByKeyword(keyword);
    }

    @Override
    public Article createArticle(Long userId, ArticleRequest request) {
        Article article = new Article();
        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setSummary(request.getSummary());
        article.setCategory(request.getCategory());
        article.setTags(request.getTags());
        article.setStatus(request.getStatus() != null ? request.getStatus() : 0);
        article.setUserId(userId);
        article.setViewCount(0);

        articleMapper.insert(article);
        // 清除列表缓存
        clearListCache();
        return article;
    }

    @Override
    public Article updateArticle(Long userId, Long articleId, ArticleRequest request) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new IllegalArgumentException("文章不存在");
        }
        if (!article.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权修改此文章");
        }

        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setSummary(request.getSummary());
        article.setCategory(request.getCategory());
        article.setTags(request.getTags());
        if (request.getStatus() != null) {
            article.setStatus(request.getStatus());
        }

        articleMapper.updateById(article);
        // 清除相关缓存
        redisTemplate.delete(ARTICLE_CACHE_KEY + articleId);
        clearListCache();
        return article;
    }

    @Override
    public void deleteArticle(Long userId, Long articleId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new IllegalArgumentException("文章不存在");
        }
        if (!article.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权删除此文章");
        }

        articleMapper.deleteById(articleId);
        redisTemplate.delete(ARTICLE_CACHE_KEY + articleId);
        clearListCache();
    }

    /**
     * 清除所有列表缓存（简单实现：按前缀模糊删除）
     */
    private void clearListCache() {
        var keys = redisTemplate.keys(ARTICLE_LIST_CACHE_KEY + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
