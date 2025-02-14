#FROM alibaba-cloud-linux-3-registry.cn-hangzhou.cr.aliyuncs.com/alinux3/mysql_optimized:20240221-8.0.32-2.3.0
FROM registry.openanolis.cn/openanolis/mysql:8.0.30-8.6
#FROM mysql:latest
ENV MYSQL_ROOT_PASSWORD root
# 设置环境变量，避免交互式安装时的提示
ENV DEBIAN_FRONTEND=noninteractive
# 安装必要的软件包


RUN yum -y install  java-17-openjdk-devel
RUN yum -y install  nginx

# 安装解压工具（tar 和 xz）
RUN dnf install -y tar xz

#RUN mkdir /data/ffmpeg
COPY dockerResource/ffmpeg-git-amd64-static.tar.xz /tmp/ffmpeg.tar.xz

RUN mkdir /data
RUN mkdir /data/java
RUN mkdir /data/media-collector
#RUN wget https://johnvansickle.com/ffmpeg/builds/ffmpeg-git-amd64-static.tar.xz /tmp/ffmpeg.tar.xz

## 解压 ffmpeg-git-amd64-static.tar.xz
RUN tar -xvf /tmp/ffmpeg.tar.xz -C /data/
RUN mv /data/ffmpeg-* /data/ffmpeg
#RUN rm /data/ffmpeg/ffmpeg-git-amd64-static.tar.xz
## 从构建阶段复制 ffmpeg 可执行文件
RUN ln -s /data/ffmpeg/ffmpeg /usr/local/bin/ffmpeg
RUN ln -s /data/ffmpeg/ffprobe /usr/local/bin/ffprobe
RUN ln -s /data/ffmpeg/ffplay /usr/local/bin/ffplay


#数据库文件
COPY sql/v0.0.1/init.sql /data/init.sql
COPY dockerResource/nginx.conf /etc/nginx/nginx.conf

COPY media-collector-web/dist /data/media-collector
COPY media-collector-server/web-service/target/media-collector.jar /data/java/media-collector.jar




#前端文件，可以直接映射
COPY dockerResource/startup.sh /startup.sh
RUN chmod -R 777 /startup.sh
#后端文件
#COPY ./media-collector.jar /data/java/media-collector.jar
COPY dockerResource/application.properties /data/java/application.properties
ENV LANG C.UTF-8
ENV TZ Asia/Shanghai

EXPOSE 80

ENTRYPOINT ["/startup.sh"]
