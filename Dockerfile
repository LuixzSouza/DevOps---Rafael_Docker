# Imagem base com o runtime Java 17 (substitui openjdk:17-jdk-slim, descontinuada)
FROM eclipse-temurin:17-jre

# Diretorio de trabalho dentro do container
WORKDIR /usr/app

# Copia o JAR ja compilado para dentro da imagem
COPY App.jar /usr/app/

# Comando executado quando o container sobe
CMD ["java", "-jar", "App.jar"]
