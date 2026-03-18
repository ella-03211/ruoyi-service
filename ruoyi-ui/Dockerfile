# 第一阶段：Node 打包
FROM node:14-alpine AS builder
WORKDIR /app
COPY package.json .
RUN npm install --registry=https://registry.npmmirror.com
COPY . .
RUN npm run build:prod

# 第二阶段：Nginx 托管
FROM nginx:1.24-alpine
# 删除默认配置
RUN rm /etc/nginx/conf.d/default.conf
# 复制打包产物
COPY --from=builder /app/dist /usr/share/nginx/html
# 复制 nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
