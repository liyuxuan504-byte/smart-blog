package com.smartblog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smartblog.common.Result;
import com.smartblog.dto.ArticleRequest;
import com.smartblog.entity.Article;
import com.smartblog.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    /**
     * 获取文章列表（分页）
     */
    @GetMapping
    public Result<IPage<Article>> listArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category) {
        IPage<Article> result = articleService.listArticles(page, size, category);
        return Result.ok(result);
    }

    /**
     * 获取文章详情
     */
    @GetMapping("/{id}")
    public Result<Article> getArticle(@PathVariable Long id) {
        Article article = articleService.getArticleById(id);
        return Result.ok(article);
    }

    /**
     * 搜索文章
     */
    @GetMapping("/search")
    public Result<List<Article>> searchArticles(@RequestParam String q) {
        List<Article> articles = articleService.searchArticles(q);
        return Result.ok(articles);
    }

    /**
     * 创建文章（需登录）
     */
    @PostMapping
    public Result<Article> createArticle(@Valid @RequestBody ArticleRequest request,
                                          Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Article article = articleService.createArticle(userId, request);
        return Result.ok("创建成功", article);
    }

    /**
     * 更新文章（需登录，只能改自己的）
     */
    @PutMapping("/{id}")
    public Result<Article> updateArticle(@PathVariable Long id,
                                          @Valid @RequestBody ArticleRequest request,
                                          Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Article article = articleService.updateArticle(userId, id, request);
        return Result.ok("更新成功", article);
    }

    /**
     * 删除文章（需登录，只能删自己的）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id,
                                       Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        articleService.deleteArticle(userId, id);
        return Result.ok("删除成功", null);
    }
}
