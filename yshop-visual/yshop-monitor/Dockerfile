FROM openjdk:8u212-jre

MAINTAINER yshop yshop@yixiang.co

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /yshop-monitor

WORKDIR /yshop-monitor

EXPOSE 8088

ADD ./target/yshop-monitor.jar ./

CMD sleep 120;java $JAVA_OPTS -jar yshop-monitor.jar
