#!/bin/bash
 echo $MYSQL_ROOT_PASSWORD


java -Dfile.encoding=utf-8 --add-opens java.base/java.lang=ALL-UNNAMED -jar /data/java/media-collector.jar --spring.profiles.active=docker --spring.config.additional-location=/data/java/

