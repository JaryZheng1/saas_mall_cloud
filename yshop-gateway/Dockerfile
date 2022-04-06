FROM openjdk:8u212-jre

MAINTAINER yshop yshop@yixiang.co

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /yshop-gateway

WORKDIR /yshop-gateway

EXPOSE 8081

ADD ./target/yshop-gateway.jar ./

CMD sleep 180;java $JAVA_OPTS -jar yshop-gateway.jar
