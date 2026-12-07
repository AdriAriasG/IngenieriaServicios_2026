# parto de la imagen de python
FROM python:3.12

# instalo flask, gunicorn y las librerias de la aplicacion dentro de la imagen
RUN pip install flask && pip install gunicorn
RUN pip install flask-sqlalchemy pymysql flask-migrate
# libreria de google para mandar notificaciones fcm
RUN pip install firebase-admin

# copio toda la carpeta amigos a /amigos del contenedor
RUN mkdir /amigos
COPY . /amigos
WORKDIR /amigos

EXPOSE 5000

# gunicorn sirve la variable app del modulo lanzar; con -R salen los print en docker logs
CMD ["/usr/local/bin/gunicorn", "-b", "0.0.0.0:5000", "-w", "4", "-R", "lanzar:app"]
