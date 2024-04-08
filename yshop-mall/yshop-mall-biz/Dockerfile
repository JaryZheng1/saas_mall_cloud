FROM openjdk:8u212-jre

MAINTAINER yshop yshop@yixiang.co

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /yshop-mall

WORKDIR /yshop-mall

EXPOSE 9202

ADD ./target/yshop-mall.jar ./

CMD sleep 60;java $JAVA_OPTS -jar yshop-mall.jar
