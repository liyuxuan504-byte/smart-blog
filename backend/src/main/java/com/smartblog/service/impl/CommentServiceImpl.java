package com.smartblog.service.impl;

import com.smartblog.dto.CommentRequest;
import com.smartblog.entity.Comment;
import com.smartblog.mapper.CommentMapper;
import com.smartblog.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;

    @Override
    public List<Comment> getCommentsByArticleId(Long articleId) {
        return commentMapper.findByArticleIdWithUser(articleId);
    }

    @Override
    public Comment createComment(Long userId, Long articleId, CommentRequest request) {
        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setUserId(userId);
        comment.setArticleId(articleId);
        comment.setParentId(request.getParentId());

        commentMapper.insert(comment);
        return comment;
    }

    @Override
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new IllegalArgumentException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权删除此评论");
        }
        commentMapper.deleteById(commentId);
    }
}
