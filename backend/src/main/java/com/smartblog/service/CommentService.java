package com.smartblog.service;

import com.smartblog.dto.CommentRequest;
import com.smartblog.entity.Comment;

import java.util.List;

public interface CommentService {
    List<Comment> getCommentsByArticleId(Long articleId);
    Comment createComment(Long userId, Long articleId, CommentRequest request);
    void deleteComment(Long userId, Long commentId);
}
