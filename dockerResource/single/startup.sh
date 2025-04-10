#!/bin/bash
echo $MYSQL_ROOT_PASSWORD

ulimit -c unlimited

java -Dfile.encoding=utf-8 --add-opens java.base/java.lang=ALL-UNNAMED -jar /data/java/media-collector.jar  -XX:+CrashOnOutOfMemoryError -XX:+CreateCoredumpOnCrash -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/data/java -XX:ErrorFile=/data/java/java_error%p.log -XX:CoredumpDirectory=/logs --spring.profiles.active=docker --spring.config.additional-location=/data/java/

