@echo off
rem Starts the website version and opens it in your browser (http://localhost:8080).
rem Keep this window open while you use the site. Press Ctrl+C here to stop.
rem   run-web.bat                 -> uses your database (settings from db.properties)
rem   run-web.bat --offline       -> demo with sample data, no database needed
rem   run-web.bat --port=9000     -> use another port if 8080 is busy
java -cp "out;lib\*" app.Main --web %*
