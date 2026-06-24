package com.smartblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartblog.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT c.*, u.username, u.avatar FROM comments c LEFT JOIN users u ON c.user_id = u.id WHERE c.article_id = #{articleId} ORDER BY c.created_at ASC")
    List<Comment> findByArticleIdWithUser(@Param("articleId") Long articleId);
}
