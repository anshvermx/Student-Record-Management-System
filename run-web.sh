#!/bin/sh
# Starts the website version and opens it in your browser (http://localhost:8080).
# Keep this terminal open while you use the site. Press Ctrl+C to stop.
#   ./run-web.sh                 -> uses your database (settings from db.properties)
#   ./run-web.sh --offline       -> demo with sample data, no database needed
#   ./run-web.sh --port=9000     -> use another port if 8080 is busy
java -cp "out:lib/*" app.Main --web "$@"
