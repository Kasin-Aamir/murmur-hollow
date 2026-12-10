# 第三方依赖与素材授权

本项目以 MIT 协议发布，但依赖的第三方组件各自保留其原始授权。

## 后端

| 依赖 | 授权 |
|---|---|
| Spring Boot / Spring Framework / Spring Security Crypto | Apache-2.0 |
| MyBatis-Plus | Apache-2.0 |
| PageHelper | MIT |
| JSqlParser | Apache-2.0 |
| Sa-Token | Apache-2.0 |
| MySQL Connector/J | GPL-2.0 with FOSS Exception |
| Project Lombok | MIT |

> `mysql-connector-j` 采用 GPLv2 + FOSS 例外条款：以 MIT 项目依赖的形式分发是允许的，但如果你修改了驱动源码，需遵循 GPL。

## 前端

| 依赖 | 授权 |
|---|---|
| Vue 3 / Vue Router / Pinia | MIT |
| Element Plus / Element Plus Icons | MIT |
| Axios | MIT |
| Vite | MIT |
| jQuery | MIT |

## RAG 服务

| 依赖 | 授权 |
|---|---|
| FastAPI / Uvicorn / Pydantic | MIT |
| LangChain 系列 | MIT |
| ChromaDB | Apache-2.0 |
| PyTorch | BSD-3-Clause |
| Transformers / SentencePiece | Apache-2.0 |

## 模型权重

本仓库**不包含**任何模型权重。

- BGE Embedding（`bge-small-zh-v1.5`）需自行下载，遵循其原始授权（MIT）。
- 对话模型通过外部 API 调用，不随仓库分发。

## 素材

前端图标使用 Element Plus Icons 与系统 emoji，无第三方图片素材。

## 免责

以上授权信息基于各项目公开声明整理，如与实际授权有出入，以对应项目的 `LICENSE` 为准。商用前请自行复核。
