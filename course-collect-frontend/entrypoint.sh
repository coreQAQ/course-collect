#!/bin/sh
set -e

# 默认值可自行修改
export BACKEND_URL=${BACKEND_URL:-http://course-collect-backend:16384}

# 注入环境变量生成最终 nginx.conf
envsubst '${BACKEND_URL}' \
  < /app/nginx.conf \
  > /etc/nginx/conf.d/default.conf

# 启动 Nginx（前台）
exec nginx -g 'daemon off;'
