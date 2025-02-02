# 制作镜像

    docker build -t media-collector:v1 .

# 启动容器

## 默认方式

### linux

    docker  run -id -p 9099:9099 -p 9098:9098 -v /volume1:/volume1  --name=media-collector media-collector:v1


    



### windows

        docker  run -id -p 6101:9090 -p 1935:1935 -p 8080:8080 -v /f:/volume1 --name=media-collector media-collector:v1
    `volume1`是媒体目录

## 映射jar包 和前端文件

### windows

    docker  run -id -p 6101:9090 -p 1935:1935 -p 8888:8080 -v /f/temp:/volume1/movie -v /f/temp_cartoon:/volume1/cartoon -v /c/myfile/workspace/idea-workspace/media-collector/media-collector-server/docker/media-collector.jar:/data/java/media-collector.jar --name=media-collector media-collector:v1

### linux

## 映射nginx配置

# 查看日志

    docker logs -f media-collector


