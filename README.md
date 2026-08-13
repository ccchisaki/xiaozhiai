# 硅谷小智

Java 17 + Spring Boot 3 + LangChain4j 的医疗伴诊课程项目，包含：

- 通义千问聊天
- MongoDB 多会话记忆持久化
- MySQL/MyBatis-Plus 预约、取消与重复预约校验
- Tool Calling
- 本地 Markdown 知识库 RAG（BGE 中文嵌入模型）
- Pinecone 向量数据库持久化（可选）
- Reactor 流式输出
- Vue 3 + Vite 前端

## IDEA 运行

1. 用 IntelliJ IDEA 打开本目录中的 `pom.xml`。
2. Project SDK 选择 IDEA 自带的 JBR 21，Language level 可保持 17。
3. 执行 `src/main/resources/db/schema.sql` 初始化 MySQL。
4. 确保本机 MySQL 和 MongoDB 已启动。
5. 设置环境变量 `DASHSCOPE_API_KEY`，也可按需设置 `MYSQL_PASSWORD`、`MYSQL_URL`、`MONGODB_URI`。
6. 运行 `GuiguXiaozhiApplication`。 

## 当前版本：
- AI 对话已完成
- RAG 默认使用内存存储
- MySQL / MongoDB 已预留配置
- 数据持久化功能待接入

默认使用内存向量库。若使用 Pinecone，请先创建维度为 512、距离类型为 cosine 的索引，然后设置：

```text
XIAOZHI_RAG_STORE=pinecone
PINECONE_API_KEY=你的密钥
PINECONE_INDEX=guiguxiaozhi
PINECONE_NAMESPACE=xiaozhi
```

后端启动后调用一次 `POST /xiaozhi/knowledge/reindex`，即可把 `resources/knowledge` 中的知识上传到 Pinecone。

## 调用接口

```http
POST http://localhost:8080/xiaozhi/chat
Content-Type: application/json

{
  "memoryId": 1,
  "message": "我最近总是头晕，应该挂什么科？"
}
```

同一个 `memoryId` 会复用同一段聊天记忆。

## 启动前端

```bash
cd xiaozhi-ui
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。开发服务器会把 `/xiaozhi` 请求代理到 `http://localhost:8080`。

> 知识库和排班数据仅用于课程演示，不代表北京协和医院的真实信息。
