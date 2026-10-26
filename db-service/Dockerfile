FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:25-jre-alpine
RUN apk add --no-cache su-exec \
    && addgroup -S app \
    && adduser -S -G app -h /app app \
    && mkdir -p /data/photos \
    && chown -R app:app /data /app
WORKDIR /app
COPY --from=build --chown=app:app /build/target/quarkus-app ./quarkus-app
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN chmod 755 /usr/local/bin/docker-entrypoint.sh
EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
