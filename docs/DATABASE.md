# 数据库说明

MySQL 8，库名 `murmur`，字符集 `utf8mb4`。建表脚本见 [`sql/schema.sql`](../sql/schema.sql)。

共 8 张表，没有外键约束（由应用层保证一致性）。

## users — 用户主表

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | int | 主键 |
| `username` | varchar(50) | 登录名，唯一 |
| `password` | varchar(100) | BCrypt 哈希 |
| `email` | varchar(50) | 邮箱，可为空 |
| `nickname` | varchar(50) | 昵称 |
| `type` | int | 用户类型（管理员判定依据） |
| `register_time` | datetime | 注册时间 |
| `deleted` | tinyint | 软删除标记，0 正常 / 1 已注销 |
| `delete_time` | datetime | 注销时间 |
| `password_set` | tinyint | 1 有密码 / 0 无密码（邮箱自动注册的账号） |

## userinfo — 用户附加信息

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | int | 主键 |
| `birthday` | varchar(20) | 生日 |
| `userid` | int | 关联 `users.id` |

## message — 聊天消息

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | bigint | 主键 |
| `from_user_id` | bigint | 发送者 |
| `to_user_id` | bigint | 接收者；**-1 表示 AI 会话** |
| `content` | text | 消息内容 |
| `create_time` | datetime | 发送时间 |

索引 `idx_from_to(from_user_id, to_user_id, create_time)`，覆盖按会话拉取历史的查询。

## user_memories — 长期记忆

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | bigint | 主键 |
| `user_id` | bigint | 关联 `users.id` |
| `memory_type` | varchar(30) | `ai_name` / `user_name` / `event` / `fact` |
| `memory_value` | varchar(500) | 记忆内容 |
| `is_current` | tinyint | 1 当前有效 / 0 历史（被新事实覆盖） |
| `importance` | tinyint | 1 普通 / 2 重要 / 3 非常重要 |
| `create_time` | datetime | 创建时间 |
| `update_time` | datetime | 更新时间 |

索引 `idx_user_type`、`idx_user_current`，对应「按类型取」和「取当前有效」两种查询。

## user_moods — 每日心情

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | bigint | 主键 |
| `user_id` | bigint | 关联 `users.id` |
| `mood` | varchar(20) | `happy` / `calm` / `sad` / `angry` / `anxious` / `tired` |
| `record_date` | date | 记录日期 |
| `create_time` | datetime | 首次记录时间 |
| `update_time` | datetime | 最后修改时间 |

唯一键 `uk_user_date(user_id, record_date)`：一天一条，同日重复记录走更新。

## feedback — 用户反馈

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | bigint | 主键 |
| `user_id` | bigint | 提交者 |
| `content` | varchar(1000) | 反馈内容 |
| `contact` | varchar(100) | 联系方式，选填 |
| `status` | tinyint | 0 未读 / 1 已读 |
| `create_time` | datetime | 提交时间 |

## invite_codes — 邀请码

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | bigint | 主键 |
| `code` | varchar(50) | 邀请码，唯一 |
| `used_by` | bigint | 使用者 ID，`NULL` 表示未使用 |

是否强制邀请码由配置 `INVITE_REQUIRED` 控制，默认关闭。

## egg_words — 每日彩蛋

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | bigint | 主键 |
| `content` | varchar(200) | 彩蛋文案 |
| `type` | varchar(20) | 类型，默认 `static` |
| `schedule_date` | date | 投放日期，`NULL` 表示不限 |
| `enabled` | tinyint | 是否启用 |
| `create_time` | datetime | 创建时间 |

## 扩展时注意

- `message.to_user_id = -1` 是硬编码约定，改多 AI 角色要动模型。
- 软删除只在 `users` 上做，其余表随账号注销一并清理（应用层处理）。
- 没有分表分区，消息量很大时需要按时间切分。
