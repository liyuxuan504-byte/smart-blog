package com.smartblog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smartblog.dto.ArticleRequest;
import com.smartblog.entity.Article;

import java.util.List;

public interface ArticleService {
    IPage<Article> listArticles(int page, int size, String category);
    Article getArticleById(Long id);
    List<Article> searchArticles(String keyword);
    Article createArticle(Long userId, ArticleRequest request);
    Article updateArticle(Long userId, Long articleId, ArticleRequest request);
    void deleteArticle(Long userId, Long articleId);
}
