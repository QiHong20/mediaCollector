#!/bin/bash
 echo $MYSQL_ROOT_PASSWORD
#运行 mysql
#/opt/bitnami/scripts/mysql/entrypoint.sh  /opt/bitnami/scripts/mysql/run.sh  &
 /opt/bitnami/scripts/mysql/entrypoint.sh  /opt/bitnami/scripts/mysql/run.sh  &

#运行 nginx
nginx



# 等待 MySQL 服务启动
until mysqladmin -uroot -p$MYSQL_ROOT_PASSWORD ping &>/dev/null; do
    echo "Waiting for MySQL to start..."
    sleep 1
done

#等待mysql初始化完成
until mysql -uroot -p$MYSQL_ROOT_PASSWORD -e "SELECT 1;" &>/dev/null; do
    echo "Waiting for MySQL to inited..."
    sleep 1
done


#初始化mysql数据库
#if [ -z "$(mysql -uroot -p$MYSQL_ROOT_PASSWORD -e 'SHOW DATABASES LIKE "media_collector";')" ]; then
#    echo "Database media_collector does not exist. Initializing database..."
#
#    #创建数据库
#    mysql -uroot -p$MYSQL_ROOT_PASSWORD -e "CREATE DATABASE media_collector;"
#    #运行脚本
#    mysql -uroot -p$MYSQL_ROOT_PASSWORD media_collector < /data/init.sql
#    echo "Database media_collector initialized."
#else
#    echo "Database media_collector already exists. Skipping initialization."
#fi
# sleep 1000

#java -Dfile.encoding=utf-8 --add-opens java.base/java.lang=ALL-UNNAMED -jar /data/java/media-collector.jar &
# sleep 1000

java -Dfile.encoding=utf-8 --add-opens java.base/java.lang=ALL-UNNAMED -jar /data/java/media-collector.jar --spring.profiles.active=docker
