FROM openjdk:8u212-jre

MAINTAINER yshop yshop@yixiang.co

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /yshop-weixin

WORKDIR /yshop-weixin

EXPOSE 8001

ADD ./target/yshop-weixin.jar ./

CMD sleep 60;java $JAVA_OPTS -jar yshop-weixin.jar
