# 接口说明

默认监听 `http://127.0.0.1:8080`。请求与响应均为 JSON（UTF-8）。

## 通用约定

统一返回结构：

```json
{ "flag": true, "msg": "成功", "data": {} }
```

失败时 `flag = false`，`msg` 为原因，`data` 为 `null`。

鉴权：除注册、登录、发验证码外，均需请求头 `satoken: <token>`。登录成功后 `data.token` 即为该值，前端存 `sessionStorage`。

## 认证

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| POST | `/register` | `username`、`password`、`nickname?`、`inviteCode?` | 注册；开启邀请码时必填 `inviteCode` |
| POST | `/login` | `username`、`password` | 密码登录 |
| POST | `/logout` | — | 登出 |
| POST | `/auth/email/send` | `email` | 发送验证码，5 分钟有效，60 秒内不可重发 |
| POST | `/auth/email/login` | `email`、`code` | 邮箱验证码登录，邮箱不存在时自动注册 |

验证码错误 5 次锁定 10 分钟。

## 聊天

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| GET | `/message/history` | `toUserId` | 拉取与某人的聊天记录；`toUserId=-1` 为 AI 会话 |
| GET | `/onlineUsers` | — | 在线用户 ID 列表 |
| WS | `/chat?token=xxx` | — | 实时聊天长连接 |

WebSocket 消息体为纯文本；AI 回复由服务端按 `|||` 分条推送。发送频率限制：同一用户 2 秒内一条。

## 心情与统计

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| POST | `/mood/record` | `mood` | 记录今日心情，同日重复记录会覆盖 |
| GET | `/mood/today` | — | 查询今日心情 |
| GET | `/stats/overview` | — | 个人统计：陪伴天数、消息数、心情分布 |
| POST | `/stats/egg` | — | 今日彩蛋（可能为空） |

`mood` 取值：`happy` / `calm` / `sad` / `angry` / `anxious` / `tired`。

## 用户中心

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| GET | `/userInfo` | — | 当前用户信息 |
| GET | `/userList` | — | 用户列表 |
| GET | `/user/security-info` | — | 是否已设密码、绑定邮箱等 |
| POST | `/user/nickname` | `nickname` | 修改昵称 |
| POST | `/user/update` | `birthday?` 等 | 更新资料 |
| POST | `/user/password/change` | `oldPassword`、`newPassword` | 修改密码 |
| POST | `/user/password/set` | `code`、`newPassword` | 无密码账号首次设密码 |
| POST | `/user/password/send-code` | — | 设密码前的验证码 |
| POST | `/user/email` | `email`、`code` | 修改邮箱 |
| POST | `/user/email/send-code` | `email` | 新邮箱验证码 |
| POST | `/user/email/send-old-code` | — | 原邮箱验证码（安全校验） |
| POST | `/user/email/verify-old` | `code` | 校验原邮箱 |
| POST | `/user/delete` | — | 注销账号（软删除） |

## 反馈

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| POST | `/feedback/submit` | `content`、`contact?` | 提交反馈 |
| GET | `/feedback/my` | — | 我的反馈列表 |
| GET | `/feedback/list` | — | 全部反馈（管理员） |
| POST | `/feedback/read` | `id` | 标记已读（管理员） |

## 管理

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| GET | `/admin/stats` | — | 全站统计：用户数、消息量、活跃度 |

管理员判定基于 `users.type`，与普通用户接口共用 `satoken` 鉴权。

## 出站依赖

| 依赖 | 用途 | 失败表现 |
|---|---|---|
| OpenAI 兼容接口 | 对话、记忆提取、主动问候 | 返回兜底提示，消息仍落库 |
| SMTP 服务器 | 邮箱验证码 | 接口返回「邮件发送失败」 |
| RAG 服务（可选） | 知识库检索 | 上下文为空，对话正常继续 |

## 设计说明与已知不足

**为什么 AI 会话用 `to_user_id = -1`**
没有独立的会话表。AI 被视为一个固定 ID 的「虚拟用户」，复用现有的双人消息模型，省掉一套表结构。代价是未来要做多 AI 角色时得改模型。

**为什么聊天记录用 GET**
只读、幂等，便于浏览器缓存与调试。缺点是 URL 会带参数，需注意日志脱敏。

**已知不足**
- 没有分页：`/message/history` 一次性返回全部记录，长期使用后响应会变大。
- 没有消息已读回执。
- 限频基于进程内状态 + Redis，多实例部署时行为不一致。
- 敏感词是「包含即拦截」，容易误伤（例如正常语境里出现词根）。
