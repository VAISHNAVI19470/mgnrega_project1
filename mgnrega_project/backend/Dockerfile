# Use Java 17 base image
FROM eclipse-temurin:17-jdk

# Set working directory inside container
WORKDIR /app

# Copy all files from backend folder into /app
COPY . .

# Compile all Java files inside backend folder
RUN javac *.java

# Run the main class
CMD ["java", "MgnregaServer"]
