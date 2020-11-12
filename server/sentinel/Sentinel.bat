@echo off
title Sentinel-server
set ENV_HOME="E:\Sentinel"
E:
color 0a
cd %ENV_HOME%
java -Dserver.port=8718 -Dcsp.sentinel.dashboard.server=localhost:8718 -Dproject.name=sentinel-dashboard -jar sentinel-dashboard-1.8.0.jar
exit