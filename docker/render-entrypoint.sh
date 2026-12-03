#!/bin/sh
# Entrypoint cho deploy Render (xem Dockerfile.render).
# Render cap cong dong qua bien moi truong $PORT (khong phai 8080 co dinh).
# Script doi Connector cua Tomcat sang $PORT truoc khi chay; neu $PORT
# khong duoc dat thi giu 8080 (chay local / docker run thuong).
set -e
PORT="${PORT:-8080}"
sed -i "s/port=\"8080\"/port=\"${PORT}\"/" /usr/local/tomcat/conf/server.xml
echo "Tomcat se lang nghe tren cong ${PORT}"
exec catalina.sh run
