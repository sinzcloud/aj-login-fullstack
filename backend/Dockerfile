FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY settings.xml /root/.m2/settings.xml
COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app

# AJ-Captcha 生成图片需要字体。Linux 容器使用文泉驿中文字体。
RUN apt-get update \
    && apt-get install -y --no-install-recommends fontconfig fonts-wqy-zenhei \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "app.jar"]
