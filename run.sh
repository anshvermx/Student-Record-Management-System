#!/bin/sh
# Starts the program. Put your JDBC driver jar (MySQL or Oracle) in the "lib" folder first.
#   ./run.sh            -> uses your database (settings from db.properties)
#   ./run.sh --offline  -> demo mode, no database needed
java -cp "out:lib/*" app.Main "$@"
