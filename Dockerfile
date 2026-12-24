# Etapa 1: build da aplicacao
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# Etapa 2: imagem final
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN adduser -D -H parcao
USER parcao

ENV SPRING_PROFILES_ACTIVE=prd
# Limites para instancias pequenas (512 MB)
ENV JAVA_OPTS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
EXPOSE 8080

# O Render entrega postgresql://usuario:senha@host/banco. O JDBC quer so o trecho depois do @;
# usuario e senha vem em DB_USERNAME e DB_PASSWORD.
ENTRYPOINT ["sh", "-c", "export DB_URL=\"${DB_URL:-jdbc:postgresql://${DATABASE_URL#*@}}\"; exec java $JAVA_OPTS -jar app.jar"]
