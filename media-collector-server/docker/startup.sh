#!/bin/bash
ls /data
 echo $MYSQL_ROOT_PASSWORD

#su  mysql -c 'mysqld'

/entrypoint.sh mysqld  &
 sleep 10
# 等待 MySQL 服务启动
until mysqladmin -uroot -proot ping &>/dev/null; do
    echo "Waiting for MySQL to start..."
    sleep 1
done

if [ -z "$(mysql -uroot -proot -e 'SHOW DATABASES LIKE "media_collector";')" ]; then
    echo "Database media_collector does not exist. Initializing database..."


#    mysql -uroot -p"${MYSQL_ROOT_PASSWORD}" -e "CREATE DATABASE media_collector;"
    mysql -uroot -proot -e "CREATE DATABASE media_collector;"
    mysql -uroot -proot media_collector < /data/init.sql
    echo "Database media_collector initialized."
else
    echo "Database media_collector already exists. Skipping initialization."
fi
# sleep 1000

java -Dfile.encoding=utf-8 --add-opens java.base/java.lang=ALL-UNNAMED -jar /data/java/media-collector.jar &
 sleep 1000