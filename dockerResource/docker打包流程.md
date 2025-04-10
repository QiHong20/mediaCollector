# 制作镜像

## 全部（包含nginx、mysql、本体)

    docker build -t media-collector:v2 .

## 单一（仅包含本体）

    docker build -t -f Dockerfile-single media-collector-single:v2 .

# 打包镜像

    docker save -o media-collector-v2.tar media-collector:v2

# 使用打包的镜像

    docker load -i media-collector-v2.tar
# 启动容器

## 默认方式

### linux

    docker  run -id -p 9090:80  -v /volume1:/volume1  --name=media-collector media-collector:v1

### windows

        docker  run -id -p 9090:80  -v /f:/volume1  -v  /d/mcMysql:/var/lib/mysql --name=media-collector media-collector:v1
    `volume1`是媒体目录

# 查看日志

    docker logs -f media-collector


