package com.example.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * AI 配置存储：整表只有一行（id = 1），config_json 存 {@link com.example.resume.dto.AiSettings} 的 JSON。
 */
@Data
@TableName("ai_config")
public class AiConfig {

    @TableId(type = IdType.INPUT)
    private Long id;

    private String configJson;

    private LocalDateTime updateTime;
}
