# Stage 1: Build with Maven & JDK 21
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY mall-common/pom.xml mall-common/
COPY mall-module-product/pom.xml mall-module-product/
COPY mall-module-trade/pom.xml mall-module-trade/
COPY mall-server/pom.xml mall-server/
RUN mvn -B -DskipTests dependency:go-offline

COPY mall-common/src mall-common/src
COPY mall-module-product/src mall-module-product/src
COPY mall-module-trade/src mall-module-trade/src
COPY mall-server/src mall-server/src
RUN mvn -B -DskipTests package

# Stage 2: Minimal Runtime Image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S javamall && adduser -S javamall -G javamall
COPY --from=builder /app/mall-server/target/mall-server-*.jar /app/app.jar
RUN chown javamall:javamall /app/app.jar
USER javamall
EXPOSE 8080
ENV SERVER_ADDRESS="0.0.0.0"
ENV JAVA_OPTS="-Xms128m -Xmx384m -XX:MaxMetaspaceSize=160m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
