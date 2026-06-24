package com.smartblog.controller;

import com.smartblog.common.Result;
import com.smartblog.dto.CommentRequest;
import com.smartblog.entity.Comment;
import com.smartblog.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles/{articleId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 获取文章评论列表
     */
    @GetMapping
    public Result<List<Comment>> getComments(@PathVariable Long articleId) {
        List<Comment> comments = commentService.getCommentsByArticleId(articleId);
        return Result.ok(comments);
    }

    /**
     * 发表评论（需登录）
     */
    @PostMapping
    public Result<Comment> createComment(@PathVariable Long articleId,
                                          @Valid @RequestBody CommentRequest request,
                                          Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Comment comment = commentService.createComment(userId, articleId, request);
        return Result.ok("评论成功", comment);
    }

    /**
     * 删除评论（需登录，只能删自己的）
     */
    @DeleteMapping("/{commentId}")
    public Result<Void> deleteComment(@PathVariable Long articleId,
                                       @PathVariable Long commentId,
                                       Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        commentService.deleteComment(userId, commentId);
        return Result.ok("删除成功", null);
    }
}
