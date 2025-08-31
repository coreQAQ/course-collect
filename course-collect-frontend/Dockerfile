# ---- 基础镜像 ----
FROM nginx:1.27

WORKDIR /app

# ---- 清空默认站点文件 ----
RUN rm -rf /usr/share/nginx/html/*

# ---- 拷贝静态资源 ----
COPY dist/ /usr/share/nginx/html/frontend/

# ---- 拷贝 Nginx 模板与启动脚本 ----
COPY nginx.conf nginx.conf
COPY entrypoint.sh entrypoint.sh
RUN chmod +x entrypoint.sh

# ---- 暴露端口 ----
EXPOSE 80

# ---- 启动脚本：注入 API_HOST / API_PORT ➜ 生成 nginx.conf ➜ 启动 Nginx ----
ENTRYPOINT ["entrypoint.sh"]
