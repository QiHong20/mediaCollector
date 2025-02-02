#!/bin/bash
ls /data
 echo $MYSQL_ROOT_PASSWORD


# 等待 MySQL 服务启动
until mysqladmin -uroot -p$MYSQL_ROOT_PASSWORD ping &>/dev/null; do
    echo "Waiting for MySQL to start..."
    sleep 1
done


