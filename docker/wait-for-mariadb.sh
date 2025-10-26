#!/bin/sh
echo "Esperando a que MariaDB esté listo en banking-mariadb:3306..."
while ! nc -z banking-mariadb 3306; do
  echo "MariaDB no está listo aún, esperando..."
  sleep 2
done
echo "MariaDB está lista, arrancando la aplicación..."
exec java -jar /app/app.jar
