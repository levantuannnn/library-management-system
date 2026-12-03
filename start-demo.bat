@echo off
REM ============================================================
REM  Library Management System - Khoi dong demo 1 click
REM  Cach dung: copy file nay vao thu muc goc cua du an
REM  (cung cho voi docker-compose.yml), roi nhap dup de chay.
REM  Script se: khoi dong Docker Compose -> cho app len
REM  -> mo trinh duyet -> chay Cloudflare Tunnel lay link cong khai.
REM  GIU NGUYEN cua so nay trong suot buoi demo, tat la mat link.
REM ============================================================
cd /d "%~dp0.."
echo [1/4] Dang khoi dong Docker Compose...
docker compose up -d --build
if errorlevel 1 (
  echo.
  echo LOI: Docker chua chay hoac lenh docker compose that bai.
  echo Hay mo Docker Desktop truoc, doi bao "Engine running", roi chay lai file nay.
  pause
  exit /b 1
)
echo.
echo [2/4] Cho app khoi dong (30 giay)...
timeout /t 30 /nobreak >nul
echo.
echo [3/4] Mo trinh duyet...
start http://localhost:8080/library-management-system/login
echo.
echo [4/4] Dang lay link cong khai bang Cloudflare Tunnel...
echo Link https://....trycloudflare.com se hien ra ben duoi - copy link do gui thay co.
echo.
where cloudflared >nul 2>nul
if errorlevel 1 (
  echo Chua co cloudflared, dang cai bang winget...
  winget install --id Cloudflare.cloudflared
)
cloudflared tunnel --url http://localhost:8080
pause
