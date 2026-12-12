package com.example.resume.dto;

import lombok.Data;

/**
 * AI 问答与模型参数，后台「AI 设置」页面的读写载体，
 * 同时以 JSON 形式持久化在 ai_config 表里。
 */
@Data
public class AiSettings {

    /** Chat Completions 接口地址 */
    private String apiUrl;

    /** API Key，留空则降级为本地关键词问答 */
    private String apiKey;

    /** 问答模型 */
    private String model;

    /** PDF 导入专用模型 */
    private String importModel;

    /** 接口超时，单位毫秒 */
    private Long timeout;

    /** 向量嵌入接口地址，留空则跳过语义检索 */
    private String embedUrl;

    /** 向量嵌入模型 */
    private String embedModel;

    /** 单次嵌入批量 */
    private Integer embedBatchSize;

    /** 每次检索的知识块数量 */
    private Integer retrieveTopK;
}
