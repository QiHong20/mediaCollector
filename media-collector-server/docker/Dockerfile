FROM openjdk:17
RUN mkdir /data
RUN mkdir /data/java
#前端文件，可以直接映射
#COPY ./dist /data/media-collector
#RUN chmod -R 777 /data/media-collector
#COPY ./nginx.conf /etc/nginx/nginx.conf
COPY ./startup.sh /data/java/startup.sh
RUN chmod -R 777 /data/java/startup.sh
#后端文件
COPY ./media-collector.jar /data/java/media-collector.jar
COPY ./application.properties /data/java/application.properties
ENV LANG C.UTF-8
ENV TZ="Asia/Shanghai"
EXPOSE 9090 9098


ENTRYPOINT ["/data/java/startup.sh"]
#ENTRYPOINT ["nginx;java -Dfile.encoding=utf-8 --add-opens java.base/java.lang=ALL-UNNAMED -jar /data/java/media-collector.jar"]

