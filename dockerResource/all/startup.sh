#!/bin/bash
echo $MYSQL_ROOT_PASSWORD
#运行 mysql
/entrypoint.sh mysqld  &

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
# 等待 MySQL 初始化完成
until mysql -uroot -p$MYSQL_ROOT_PASSWORD -e "USE $MYSQL_DATABASE; SHOW TABLES LIKE 'sys_config';" &>/dev/null; do
    echo "Waiting for MySQL to be initialized..."
    sleep 1
done

# 等待 MySQL 初始化完成
until mysql -uroot -p$MYSQL_ROOT_PASSWORD -e "USE $MYSQL_DATABASE; SHOW TABLES LIKE 'user';" &>/dev/null; do
    echo "Waiting for MySQL to be initialized..."
    sleep 1
done
echo "Waiting for MySQL to be restart..."
sleep 5

ulimit -c unlimited
#sleep 1000000


java -XX:+CrashOnOutOfMemoryError -XX:+CreateCoredumpOnCrash -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/data/java -XX:ErrorFile=/data/java/java_error%p.log  -Dfile.encoding=utf-8 --add-opens java.base/java.lang=ALL-UNNAMED -jar /data/java/media-collector.jar   --spring.profiles.active=docker --spring.config.additional-location=/data/java/

