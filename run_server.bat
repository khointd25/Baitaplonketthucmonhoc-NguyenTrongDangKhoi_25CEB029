@echo off
title Personal Finance Tracker Server
echo [SYSTEM] Dang khoi dong May Chu (Server)...
call .\mvnw.cmd compile exec:java -Dexec.mainClass="com.example.baitaplonjava.server.ServerMain"
pause
