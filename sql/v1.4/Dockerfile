FROM mysql/mysql-server:8.0.27

MAINTAINER yshop yshop@yixiang.co

ENV TZ=Asia/Shanghai

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

COPY ./1yshop_schema.sql /docker-entrypoint-initdb.d

COPY ./yshop_cloud_mall.sql /docker-entrypoint-initdb.d

COPY ./yshop_cloud_nacos.sql /docker-entrypoint-initdb.d

COPY ./yshop_cloud_seata.sql /docker-entrypoint-initdb.d

COPY ./yshop_cloud_upms.sql /docker-entrypoint-initdb.d

COPY ./yshop_cloud_weixin.sql /docker-entrypoint-initdb.d

COPY ./yshop_cloud_xxljob.sql /docker-entrypoint-initdb.d
