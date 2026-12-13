@echo off
rem Starts the program. Put your JDBC driver jar (MySQL or Oracle) in the "lib" folder first.
rem   run.bat            -> uses your database (settings from db.properties)
rem   run.bat --offline  -> demo mode, no database needed
java -cp "out;lib\*" app.Main %*
