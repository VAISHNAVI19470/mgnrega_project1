# mgnrega_project/backend/Dockerfile
FROM eclipse-temurin:17-jdk

# Working directory inside the image
WORKDIR /app

# Copy the whole repository (build context is repo root)
COPY . .

# Compile all Java sources that are under mgnrega_project/backend
# (this matches your GitHub repo structure)
RUN javac mgnrega_project/backend/*.java

# Expose port
EXPOSE 8080

# Run the main class (package + class). Use fully-qualified name if package present.
# You used package backend earlier, so run backend.MgnregaServer
CMD ["java", "-cp", "/app", "backend.MgnregaServer"]
