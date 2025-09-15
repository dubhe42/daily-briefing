# README.md
# Spring AI Daily Briefing (Java · Spring Boot · Spring AI)

一个用于**自动化"每日信息简报/弱信号雷达"**的最小可用工程：抓取 RSS、去重、调用 Spring AI 生成要点、按四大板块输出 Markdown，并支持**本地 Obsidian 存档**（可选生成长图）与**邮件发送**。后续可将 Obsidian 目录通过 **GitHub Pages** 发布。

## 亮点
- ✅ **Spring AI**：用 `ChatClient` 一行调用大模型（支持 OpenAI、Azure、Ollama 本地模型、阿里云DashScope）
- ✅ **灵活配置**：Spring Boot 环境变量占位符设计，支持默认值 + 环境变量覆盖
- ✅ **安全密钥管理**：集成 1Password CLI，自动获取 API 密钥，无需硬编码
- ✅ **多启动模式**：直接启动（默认配置）+ 环境变量启动（生产配置）
- ✅ **ROME**：稳定 RSS 解析，支持多种 RSS/Atom 格式
- ✅ **H2 + JPA**：免运维存储，保存近 7 天标题做去重
- ✅ **Scheduler + REST**：定时任务 + 手动触发
- ✅ **Obsidian 输出**：每日自动写入 Vault（`briefing.obsidian.*` 配置）
- ✅ **图片长图（可选）**：为社媒分享准备（`briefing.obsidian.image.*`）
- ✅ **智能摘要**：AI 自动翻译成中文，生成详细要点（100字以内）
- ✅ **图片抓取**：自动提取文章配图，支持相对URL转换
- ✅ **关键信息标注**：自动标注重要数据、时间、政策等关键信息

## 快速开始

### 方式1：直接启动（推荐新手）
```bash
mvn -v  # 需要 Maven + JDK 24

# 直接启动，使用默认配置（Ollama 本地模型）
mvn spring-boot:run

# 或打包后运行
mvn -DskipTests package && java -jar target/daily-briefing-0.1.0.jar
```
> 💡 **无需任何配置**：应用默认使用 Ollama 本地模型，适合快速体验

### 方式2：环境变量启动（推荐生产）
```bash
# 复制配置模板并编辑
cp env.example .env
nano .env  # 填入你的 API 密钥等配置

# 使用启动脚本（支持 1Password 集成）
./start-prd.sh
```
> 🔐 **安全配置**：支持多种 AI 提供商，自动从 1Password 获取 API 密钥

### 配置
编辑 `src/main/resources/application.yml`：

#### AI 模型配置

应用支持三种 AI 提供商，你可以根据需求选择：

##### 1. 本地 Ollama（推荐开发）
**配置方式**：
```yaml
spring:
  ai:
    provider: ollama
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: qwen2.5:latest
          temperature: 0.2
```

**环境变量**：
```bash
AI_PROVIDER=ollama
OLLAMA_BASE_URL=http://localhost:11434
OLLAMA_MODEL=qwen2.5:latest
```

**启动前准备**：
```bash
# 安装 Ollama
curl -fsSL https://ollama.ai/install.sh | sh

# 下载模型
ollama pull qwen2.5:latest
```

**适用场景**：
- ✅ 本地开发测试
- ✅ 数据隐私要求高
- ✅ 网络不稳定环境
- ✅ 免费使用

##### 2. OpenAI 兼容 API（支持 DeepSeek）
**配置方式**：
```yaml
spring:
  ai:
    provider: openai
    openai:
      api-key: ${OPENAI_API_KEY}
      base-url: ${OPENAI_BASE_URL}
      chat:
        options:
          model: ${OPENAI_MODEL}
          temperature: 0.2
```

**环境变量**：
```bash
AI_PROVIDER=openai
OPENAI_API_KEY=your-api-key-here
OPENAI_BASE_URL=https://api.deepseek.com  # 或 https://api.openai.com
OPENAI_MODEL=deepseek-chat  # 或 gpt-3.5-turbo
```

**支持的平台**：
- **DeepSeek**: `https://api.deepseek.com`
- **OpenAI**: `https://api.openai.com`
- **其他兼容 OpenAI API 的服务**

**DeepSeek 配置示例**：
```bash
AI_PROVIDER=openai
OPENAI_API_KEY=sk-xxx  # 从 https://platform.deepseek.com 获取
OPENAI_BASE_URL=https://api.deepseek.com
OPENAI_MODEL=deepseek-chat
```

##### 3. 阿里云 DashScope
**配置方式**：
```yaml
spring:
  ai:
    provider: dashscope
    dashscope:
      api-key: ${DASHSCOPE_API_KEY}
      chat:
        options:
          model: ${DASHSCOPE_MODEL}
          temperature: 0.2
```

**环境变量**：
```bash
AI_PROVIDER=dashscope
DASHSCOPE_API_KEY=your-dashscope-api-key
DASHSCOPE_MODEL=qwen-plus
```

**适用场景**：
- ✅ 国内用户
- ✅ 需要阿里云生态集成
- ✅ 对中文支持要求高

##### 性能对比

| 提供商 | 响应速度 | 成本 | 隐私性 | 中文支持 | 推荐场景 |
|--------|----------|------|--------|----------|----------|
| Ollama | 中等 | 免费 | 最佳 | 良好 | 开发测试 |
| DeepSeek | 快 | 低 | 一般 | 优秀 | 生产环境 |
| DashScope | 快 | 中等 | 一般 | 优秀 | 国内用户 |

#### 其他配置
- `briefing.obsidian.vaultDir`：你的 Obsidian Vault 路径
- `briefing.obsidian.subDir`：简报子目录（如 `Briefings`）
- `briefing.mail.*` 与 `briefing.mail.to`：邮件推送（可选）
- `briefing.opml`：RSS 源配置文件路径

#### 环境变量配置
应用采用 **Spring Boot 环境变量占位符** 设计，支持灵活的配置管理。`application.yml` 中所有敏感配置都使用 `${VARIABLE_NAME:default_value}` 格式，确保安全性和灵活性。

##### 配置优先级
Spring Boot 按以下优先级读取配置（从高到低）：
1. **命令行参数** (`--spring.ai.provider=openai`)
2. **环境变量** (`AI_PROVIDER=openai`) 
3. **application.yml 默认值** (`${AI_PROVIDER:ollama}`)

##### 支持的配置项
```yaml
# AI 提供商配置
AI_PROVIDER=ollama|openai|dashscope

# Ollama 本地模型
OLLAMA_BASE_URL=http://localhost:11434
OLLAMA_MODEL=qwen2.5:latest

# OpenAI 兼容 API（支持 DeepSeek 等）
OPENAI_API_KEY=your-api-key
OPENAI_BASE_URL=https://api.deepseek.com
OPENAI_MODEL=deepseek-chat

# 阿里云 DashScope
DASHSCOPE_API_KEY=your-dashscope-key
DASHSCOPE_MODEL=qwen-plus

# 邮件配置
MAIL_HOST=smtp.example.com
MAIL_PORT=587
MAIL_USERNAME=your-email@example.com
MAIL_PASSWORD=your-email-password
MAIL_TO=recipient@example.com
MAIL_AUTH=true
MAIL_STARTTLS=true

# Obsidian 配置
OBSIDIAN_ENABLE=true
OBSIDIAN_VAULT_DIR=/path/to/obsidian/vault
OBSIDIAN_SUB_DIR=DailyBriefing
OBSIDIAN_IMAGE_ENABLE=true
OBSIDIAN_IMAGE_WIDTH=1200
```

##### 启动方式对比

**方式1：直接启动（使用默认值）**
```bash
mvn spring-boot:run
# 或
java -jar target/daily-briefing-0.1.0.jar
```
- ✅ 使用 `application.yml` 中的默认值
- ✅ `AI_PROVIDER=ollama`（默认本地模型）
- ✅ 无需任何配置，适合快速测试

**方式2：环境变量启动（生产推荐）**
```bash
# 方法A：使用 .env 文件
cp env.example .env
nano .env  # 编辑配置文件
./start-prd.sh

# 方法B：使用 1Password CLI
op signin
./start-prd.sh  # 自动从 1Password 获取 API 密钥

# 方法C：直接设置环境变量
export AI_PROVIDER=dashscope
export DASHSCOPE_API_KEY=your-key
mvn spring-boot:run
```
- ✅ 动态覆盖默认配置
- ✅ 支持 1Password 安全密钥管理
- ✅ 适合生产环境部署

##### 1Password 集成（推荐）
应用支持通过 1Password CLI 自动获取 API 密钥，实现安全的密钥管理：

**安装和登录**
```bash
# 安装 1Password CLI
# macOS
brew install 1password-cli

# 或访问 https://developer.1password.com/docs/cli/get-started/

# 登录 1Password
op signin
```

**创建配置条目**
在 1Password 中创建新条目，建议命名为 "Daily Briefing" 或 "AI Briefing Config"，包含以下字段：

**必需字段（AI配置）**：
- `credential`：你的 API 密钥（DeepSeek、DashScope 等）
- `AI_PROVIDER`：`ollama`、`openai` 或 `dashscope`
- `OLLAMA_BASE_URL`：`http://localhost:11434`
- `OLLAMA_MODEL`：`qwen2.5:latest`

**可选字段（邮件配置）**：
- `MAIL_HOST`：你的 SMTP 服务器地址
- `MAIL_PORT`：`587`
- `MAIL_USERNAME`：你的邮箱用户名
- `MAIL_PASSWORD`：你的邮箱密码或应用密码
- `MAIL_TO`：收件人邮箱地址

**可选字段（Obsidian配置）**：
- `OBSIDIAN_ENABLE`：`true` 或 `false`
- `OBSIDIAN_VAULT_DIR`：你的 Obsidian Vault 路径
- `OBSIDIAN_SUB_DIR`：`DailyBriefing`
- `OBSIDIAN_IMAGE_ENABLE`：`true` 或 `false`
- `OBSIDIAN_IMAGE_WIDTH`：`1200`

> 💡 **字段类型设置**：建议将所有字段设置为 "Password" 类型，这样 1Password 会将其视为敏感信息。

**启动应用**
```bash
./start-prd.sh
```
脚本会自动检测并调用：
```bash
export OPENAI_API_KEY=$(op item get "deepseek" --field "credential" --reveal)
export AI_PROVIDER="openai"
export OPENAI_BASE_URL="https://api.deepseek.com"
export OPENAI_MODEL="deepseek-chat"
```

##### 安全最佳实践
- 🔒 **敏感信息**：API 密钥通过环境变量传递，不直接写在配置文件中
- 🔒 **1Password 集成**：使用 1Password CLI 自动获取密钥，避免硬编码
- 🔒 **字段类型**：1Password 中将所有配置字段设置为 "Password" 类型
- 🔒 **定期轮换**：定期轮换 API 密钥，确保安全性
- 🔒 **团队共享**：使用 1Password 的团队功能共享配置（如需要）
- 🔒 **默认值**：提供合理的默认配置，确保应用可以正常启动
- 🔒 **多环境**：支持开发、测试、生产环境的不同配置
- 🔒 **版本控制**：`.env` 文件已加入 `.gitignore`，不会提交敏感信息

##### 切换 AI 提供商
只需修改 `.env` 文件中的 `AI_PROVIDER` 值：
- `ollama` - 使用本地 Ollama
- `openai` - 使用 OpenAI 兼容 API  
- `dashscope` - 使用阿里云 DashScope

重启应用即可生效。

##### 故障排除

**1. Ollama 连接失败**
```bash
# 检查 Ollama 是否运行
curl http://localhost:11434/api/version

# 启动 Ollama
ollama serve
```

**2. API Key 无效**
- 检查 API Key 是否正确
- 确认 API Key 有足够额度
- 验证 API 端点 URL

**3. 模型不存在**
- Ollama: 使用 `ollama list` 查看可用模型
- DeepSeek: 确认模型名称正确
- DashScope: 检查模型是否可用

### 触发方式
- **定时任务**（当前配置每分钟执行，用于测试）：`briefing.cron: "0 * * * * *"`
- **生产环境建议**：修改为 `"0 30 8 * * *"`（每天 08:30 执行）
- **手动触发**：`GET http://localhost:8080/run?email=false`

### 功能特性

#### 🤖 智能摘要生成
- **自动翻译**：将英文内容翻译成中文
- **详细要点**：生成3-4条详细要点，每条100字以内
- **关键信息标注**：自动标注重要数据、时间、政策等关键信息
- **多语言支持**：支持中英文混合内容处理

#### 📰 RSS 源管理
- **OPML 配置**：通过 `feeds.opml` 文件管理 RSS 源
- **图片抓取**：自动提取文章配图，支持相对URL转换
- **去重机制**：基于历史标题进行智能去重
- **错误处理**：单个RSS源失败不影响整体流程

#### 📊 数据存储
- **H2 数据库**：免运维存储，支持文件模式
- **JPA 持久化**：自动建表，支持数据迁移
- **索引优化**：为发布时间等字段创建索引

#### 🎨 输出格式
- **Markdown 格式**：支持标准 Markdown 语法
- **图片显示**：自动在简报中显示文章配图
- **分类整理**：按四大板块（宏观经济、科技前沿、创业投资、社区雷达）组织内容

### 发布到 GitHub Pages（可选）
- 用 Obsidian Git 插件把 `vaultDir` 同步到 GitHub 仓库
- 打开 Pages，选择 `main` 或 `docs/` 作为 Source，即可在线发布