package com.smartblog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("comments")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String content;
    private Long userId;
    private Long articleId;
    private Long parentId;       // 父评论ID，null=顶级评论
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
