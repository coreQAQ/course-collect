# 指定镜像
FROM nginx:1.24
# 设置工作目录
WORKDIR /usr/share/nginx/html/
# 指定用户
USER root
# # 复制nginx配置文件
# COPY ./docker/nginx.conf /etc/nginx/conf.d/default.conf

# # 复制静态文件
# COPY ./dist  /usr/share/nginx/html/

# 对外暴露端口号
EXPOSE 80
# 启动
CMD ["nginx", "-g", "daemon off;"]