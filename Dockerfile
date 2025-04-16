#FROM bitnami/mysql
FROM  mysql:8.0.41-debian

# 安装必要的软件包

USER root

RUN apt update
RUN apt-get install -y   nginx


RUN mkdir /data
RUN mkdir /data/java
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




RUN mkdir -p /cache

ADD dockerResource/jdk-21_linux-x64_bin.tar.gz /data/
# wget https://download.oracle.com/java/21/latest/jdk-21_linux-x64_bin.tar.gz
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




#前端文件，可以直接映射

#后端文件
COPY dockerResource/application.properties /data/java/config/application.properties

#
COPY dockerResource/all/startup.sh /data/scripts/entrypoint.sh
RUN chmod -R 777 /data/scripts/entrypoint.sh


ENV LANG=C.UTF-8
ENV TZ=Asia/Shanghai
ENV MYSQL_ROOT_USER=root
ENV MYSQL_ROOT_PASSWORD=root


ENV MYSQL_USER=mediacollector
ENV MYSQL_PASSWORD=mediacollector
ENV MYSQL_DATABASE=media_collector

EXPOSE 80
EXPOSE 6881
EXPOSE 6882
EXPOSE 6883
EXPOSE 6884
EXPOSE 6885
EXPOSE 6886
EXPOSE 6887
EXPOSE 6888
EXPOSE 6889
ENTRYPOINT ["/data/scripts/entrypoint.sh"]
