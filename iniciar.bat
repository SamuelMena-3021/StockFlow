@echo off
cd /d "%~dp0"
if not exist db.properties (
 copy db.properties.example db.properties
 notepad db.properties
)
call mvn compile exec:java
pause
