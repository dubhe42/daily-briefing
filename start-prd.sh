#!/bin/bash

# 生产环境启动脚本 - 支持多种AI提供商和1Password集成
set -e

echo "🚀 每日简报应用启动脚本"

# 检查 .env 文件
if [ ! -f .env ]; then
    echo "❌ .env 文件不存在，请复制 env.example 为 .env"
    exit 1
fi

# 加载环境变量
echo "🔐 加载环境变量..."

# 先加载.env文件获取AI_PROVIDER
set -a
source .env
set +a

# 根据AI提供商决定加载方式
if [ "${AI_PROVIDER}" = "ollama" ]; then
    echo "🏠 使用Ollama本地AI，无需1Password..."
    # Ollama配置已在.env中加载
elif grep -q "op://" .env; then
    echo "📱 检测到1Password引用，获取DeepSeek凭证..."
    
    # 直接获取DeepSeek API Key
    export OPENAI_API_KEY=$(op item get "deepseek" --field "credential" --reveal)
    export AI_PROVIDER="openai"
    export OPENAI_BASE_URL="https://api.deepseek.com"
    export OPENAI_MODEL="deepseek-chat"
    
    echo "✅ DeepSeek凭证获取完成"
else
    echo "📁 普通环境变量已加载..."
fi

echo "✅ 环境变量加载完成"

# 显示配置信息
echo "🤖 AI提供商: ${AI_PROVIDER:-ollama}"
if [ "${AI_PROVIDER}" = "openai" ]; then
    echo "🔑 API Key: ${OPENAI_API_KEY:0:10}..."
    echo "🌐 Base URL: ${OPENAI_BASE_URL:-https://api.openai.com}"
    echo "🤖 Model: ${OPENAI_MODEL:-deepseek-chat}"
    if [[ "${OPENAI_BASE_URL}" == *"deepseek"* ]]; then
        echo "🚀 使用 DeepSeek AI 服务"
    fi
elif [ "${AI_PROVIDER}" = "dashscope" ]; then
    echo "🔑 API Key: ${DASHSCOPE_API_KEY:0:10}..."
    echo "🤖 Model: ${DASHSCOPE_MODEL:-qwen-plus}"
else
    echo "🏠 Ollama Base URL: ${OLLAMA_BASE_URL:-http://localhost:11434}"
    echo "🤖 Model: ${OLLAMA_MODEL:-qwen2.5:latest}"
fi

# 启动应用
echo "🚀 启动每日简报应用..."
mvn spring-boot:run