#FROM alibaba-cloud-linux-3-registry.cn-hangzhou.cr.aliyuncs.com/alinux3/mysql_optimized:20240221-8.0.32-2.3.0
FROM registry.openanolis.cn/openanolis/mysql:8.0.30-8.6
ENV MYSQL_ROOT_PASSWORD root



RUN mkdir /data
RUN mkdir /data/java

#数据库文件
COPY init.sql /data/init.sql

#前端文件，可以直接映射
COPY ./startup.sh /data/java/startup.sh
RUN chmod -R 777 /data/java/startup.sh

#ENTRYPOINT ["/data/java/startup.sh"]

#CMD ["mysqld"]