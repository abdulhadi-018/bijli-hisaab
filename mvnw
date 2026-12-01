#!/bin/sh
echo "This beginner MVP includes a Windows Maven bootstrap wrapper (mvnw.cmd). On macOS/Linux install Maven 3.9+ and run: mvn spring-boot:run" >&2
exec mvn "$@"
