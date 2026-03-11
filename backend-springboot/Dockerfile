# Use a imagem do Eclipse Temurin 17 como base, na etapa de build
FROM eclipse-temurin:17-jdk-alpine as build
WORKDIR /app

# Copiar scripts do Maven e código-fonte
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

# Permissão execução pro Maven (caso perca no Windows -> Linux)
RUN chmod +x ./mvnw

# Instalar dependências e realizar o build (skip testes na etapa de build para deploy rápido)
RUN ./mvnw clean package -DskipTests

# Etapa 2: Gerar Imagem Final enxuta (JRE layer)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copia do estágio de build apenas o fat-jar gerado (Spring)
COPY --from=build /app/target/*.jar app.jar

# Expor porta da aplicação
EXPOSE 8080

# Rodar 
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
