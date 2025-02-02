#FROM alibaba-cloud-linux-3-registry.cn-hangzhou.cr.aliyuncs.com/alinux3/mysql_optimized:20240221-8.0.32-2.3.0
FROM registry.openanolis.cn/openanolis/mysql:8.0.30-8.6
#FROM mysql:latest
ENV MYSQL_ROOT_PASSWORD root
# 设置环境变量，避免交互式安装时的提示
ENV DEBIAN_FRONTEND=noninteractive
# 安装必要的软件包


RUN yum -y install  java-17-openjdk-devel


RUN mkdir /data
RUN mkdir /data/java

#数据库文件
COPY init.sql /data/init.sql

#前端文件，可以直接映射
COPY ./startup.sh /data/startup.sh
RUN chmod -R 777 /data/startup.sh
#后端文件
#COPY ./media-collector.jar /data/java/media-collector.jar
COPY ./application.properties /data/java/application.properties
ENV LANG C.UTF-8
ENV TZ Asia/Shanghai

EXPOSE 9090
CMD ["/data/startup.sh"]

