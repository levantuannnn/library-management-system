# ============================================================
# Library Management System — Dockerfile
# Java 17 + Tomcat 10.1 (Jakarta Servlet 6.0). Build WAR bằng Maven
# ở stage 1, chỉ copy WAR sang image Tomcat ở stage 2 (image chạy nhỏ,
# không chứa source hay Maven cache).
# Chạy dưới user không phải root (tomcat) — xem SECURITY_REVIEW.md.
# ============================================================

# ---- Stage 1: build WAR ----
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom trước để tận dụng Docker layer cache cho dependencies.
COPY pom.xml .
RUN mvn -B dependency:go-offline -DskipTests || true

COPY src ./src
# -DskipTests: test chạy ở CI (mvn test) và/hoặc máy dev; image build chỉ đóng gói.
RUN mvn -B -DskipTests package

# ---- Stage 2: runtime ----
FROM tomcat:10.1-jdk17-temurin

LABEL maintainer="Library Management System"
LABEL description="He thong Quan ly Thu vien — Java 17 / Tomcat 10.1 / MySQL 8"

# curl phục vụ HEALTHCHECK. Cài khi còn chạy root, rồi mới hạ quyền.
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && rm -rf /usr/local/tomcat/webapps/*

# WAR: tên file phải là library-management-system.war để context path là
# /library-management-system (khớp HEALTHCHECK và docker-compose).
COPY --from=build /app/target/library-management-system.war \
    /usr/local/tomcat/webapps/library-management-system.war

# Tomcat cần ghi logs/, temp/, work/ — giao quyền cho user tomcat.
# LƯU Ý: image tomcat:10.1-jdk17-temurin KHÔNG có sẵn user tomcat
# (build ngày 02/12/2026 trên Docker Desktop đã lỗi:
# "chown: invalid user: 'tomcat:tomcat'"), nên phải tạo user/group
# trước khi chown. Lệnh dưới an toàn cả khi user đã tồn tại.
RUN if ! getent group tomcat >/dev/null; then groupadd -r tomcat; fi \
    && if ! id -u tomcat >/dev/null 2>&1; then useradd -r -g tomcat -d /usr/local/tomcat -s /usr/sbin/nologin tomcat; fi \
    && chown -R tomcat:tomcat /usr/local/tomcat \
    && chmod -R 750 /usr/local/tomcat

USER tomcat

# Cấu hình DB qua biến môi trường (DbUtil đọc DB_HOST/DB_PORT/DB_NAME/
# DB_USER/DB_PASSWORD). Giá trị mặc định ở đây chỉ dùng khi chạy lẻ
# (docker run) — docker-compose.yml sẽ ghi đè bằng .env.
ENV DB_HOST=db \
    DB_PORT=3306 \
    DB_NAME=library_db \
    DB_USER=library_app \
    JAVA_OPTS="-Xms256m -Xmx512m"

EXPOSE 8080

# App chưa có endpoint /health riêng: kiểm tra trang gốc của context.
# Trang gốc redirect về /login (302) vẫn tính là sống (curl -f chỉ fail
# khi HTTP >= 400). Khi Backend thêm servlet /health, đổi URL này thành
# http://localhost:8080/library-management-system/health.
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl -fsS http://localhost:8080/library-management-system/ || exit 1

CMD ["catalina.sh", "run"]
