FROM ubuntu:20.04

# 设置环境变量，避免交互式安装时的提示
ENV DEBIAN_FRONTEND=noninteractive
# 安装必要的软件包
RUN apt-get update && \
    apt-get install -y \
    wget \
    gnupg \
    software-properties-common \
    && rm -rf /var/lib/apt/lists/*

# 安装 MySQL
RUN apt-get update && \
    apt-get install -y \
    mysql-server \
    mysql-client \
    && rm -rf /var/lib/apt/lists/*

# 配置 MySQL
RUN mkdir -p /var/run/mysqld && \
    chown -R mysql:mysql /var/run/mysqld && \
    usermod -d /var/lib/mysql/ mysql

# 安装 OpenJDK 21
RUN apt-get update && \
    apt-get install -y \
    openjdk-21-jdk \
    && rm -rf /var/lib/apt/lists/*

# 设置环境变量
ENV JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
ENV PATH=$JAVA_HOME/bin:$PATH

# 暴露 MySQL 默认端口
EXPOSE 3306


RUN mkdir /data
RUN mkdir /data/java
#前端文件，可以直接映射
#COPY ./dist /data/media-collector
#RUN chmod -R 777 /data/media-collector
#COPY ./nginx.conf /etc/nginx/nginx.conf
COPY ./startup.sh /data/java/startup.sh
RUN chmod -R 777 /data/java/startup.sh
#后端文件
COPY ./media-collector.jar /data/java/media-collector.jar
COPY ./application.properties /data/java/application.properties
ENV LANG C.UTF-8
ENV TZ="Asia/Shanghai"
EXPOSE 9090


ENTRYPOINT ["/data/java/startup.sh"]
#ENTRYPOINT ["nginx;java -Dfile.encoding=utf-8 --add-opens java.base/java.lang=ALL-UNNAMED -jar /data/java/media-collector.jar"]

