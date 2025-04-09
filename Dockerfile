FROM bitnami/mysql
#https://hub.docker.com/r/bitnami/mysql

# 设置环境变量，避免交互式安装时的提示
#ENV DEBIAN_FRONTEND=noninteractive
#FROM mysql:latest

# 安装必要的软件包

USER root

RUN apt update
RUN apt-get install -y   nginx
#RUN apt-get install -y openjdk-21-jdk



# 确保 nginx 配置文件对其他用户可读
RUN chmod -R o+r /etc/nginx

# 确保 nginx 日志目录对其他用户可写
RUN mkdir -p /var/log/nginx && \
    chmod -R 777 /var/log/nginx

# 确保 /run 目录及其子目录的权限正确
RUN mkdir -p /var/lib/nginx/body /var/lib/nginx/proxy_temp /var/lib/nginx/fastcgi_temp /var/lib/nginx/uwsgi_temp /var/lib/nginx/scgi_temp && \
    chown -R 1001:1001 /var/lib/nginx

RUN mkdir -p /run && \
    chown -R 1001:1001 /run



RUN mkdir /data
RUN mkdir /data/java
RUN mkdir /data/ffmpeg
RUN mkdir /data/libtorrent4j
RUN mkdir /data/scripts
RUN mkdir /data/java/config
RUN mkdir /data/media-collector
#RUN mkdir /docker-entrypoint-startdb.d

ADD dockerResource/ffmpeg-*.tar.xz /data/
#RUN wget https://johnvansickle.com/ffmpeg/builds/ffmpeg-git-amd64-static.tar.xz /tmp/ffmpeg.tar.xz

RUN mv /data/ffmpeg-* /data/ffmpeg
## 从构建阶段复制 ffmpeg 可执行文件
RUN ln -s /data/ffmpeg/ffmpeg /usr/local/bin/ffmpeg
RUN ln -s /data/ffmpeg/ffprobe /usr/local/bin/ffprobe
RUN ln -s /data/ffmpeg/ffplay /usr/local/bin/ffplay




RUN chown -R 1001:1001 /data
RUN mkdir -p /cache && \
    chown -R 1001:1001 /cache

ADD dockerResource/jdk-21_linux-x64_bin.tar.gz /data/
RUN mv /data/jdk-* /data/jdk
# 设置 JAVA_HOME 环境变量
ENV JAVA_HOME=/data/jdk

# 将 JDK 的 bin 目录添加到 PATH 环境变量
ENV PATH=$JAVA_HOME/bin:$PATH


#数据库文件
COPY sql/v0.0.1/init.sql /docker-entrypoint-initdb.d/init.sql
COPY dockerResource/all/nginx.conf /etc/nginx/nginx.conf
COPY dockerResource/libtorrent4j.so /data/libtorrent4j/libtorrent4j.so

COPY media-collector-web/dist /data/media-collector
COPY media-collector-server/web-service/target/media-collector.jar /data/java/media-collector.jar

#COPY dockerResource/test.sh /docker-entrypoint-startdb.d/test.sh



#前端文件，可以直接映射

#后端文件
#COPY ./media-collector.jar /data/java/media-collector.jar
COPY dockerResource/application.properties /data/java/config/application.properties


COPY dockerResource/all/startup.sh /data/scripts/startup.sh
RUN chmod -R 777 /data/scripts/startup.sh
ENV LANG=C.UTF-8
ENV TZ=Asia/Shanghai
ENV MYSQL_ROOT_USER=root
ENV MYSQL_ROOT_PASSWORD=root


ENV MYSQL_USER=mediacollector
ENV MYSQL_PASSWORD=mediacollector
ENV MYSQL_DATABASE=media_collector

EXPOSE 80
USER 1001
ENTRYPOINT ["/data/scripts/startup.sh"]
