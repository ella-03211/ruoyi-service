# 第一阶段：Maven 打包
FROM maven:3.8.6-eclipse-temurin-8 AS builder
WORKDIR /build

# 配置阿里云 Maven 镜像（解决国内网络问题）
RUN mkdir -p /root/.m2 && cat > /root/.m2/settings.xml << 'EOF'
<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>*</mirrorOf>
      <name>阿里云公共仓库</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
EOF

COPY . .
RUN mvn clean package -DskipTests -Dmaven.test.skip=true

# 第二阶段：运行镜像（精简）
FROM eclipse-temurin:8-jre
WORKDIR /app
# 时区设置为上海
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
# 从构建阶段复制 jar
COPY --from=builder /build/ruoyi-admin/target/ruoyi-admin.jar app.jar
# 上传文件目录
VOLUME /ruoyi/uploadPath
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
