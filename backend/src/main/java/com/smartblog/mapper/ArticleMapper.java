package com.smartblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartblog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    @Select("SELECT * FROM articles WHERE status = 1 AND (title LIKE CONCAT('%', #{keyword}, '%') OR summary LIKE CONCAT('%', #{keyword}, '%')) ORDER BY created_at DESC")
    List<Article> searchByKeyword(@Param("keyword") String keyword);

    @Select("UPDATE articles SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(@Param("id") Long id);
}
