export const DEFAULT_AI_SETTINGS = Object.freeze({
  apiUrl: 'https://api.siliconflow.cn/v1/chat/completions',
  apiKey: '',
  model: 'Qwen/Qwen2.5-7B-Instruct',
  importModel: 'Qwen/Qwen2.5-14B-Instruct',
  timeout: 30000,
  embedUrl: 'https://api.siliconflow.cn/v1/embeddings',
  embedModel: 'BAAI/bge-large-zh-v1.5',
  embedBatchSize: 16,
  retrieveTopK: 6
})
