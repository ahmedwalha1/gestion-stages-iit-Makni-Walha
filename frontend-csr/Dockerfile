# Interface CSR : fichiers statiques servis par Nginx
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY index.html /usr/share/nginx/html/
COPY css/ /usr/share/nginx/html/css/
COPY images/ /usr/share/nginx/html/images/
COPY js/ /usr/share/nginx/html/js/
# Dans Docker, Nginx transmet lui-même /api au serveur Spring Boot
ARG ADRESSE_ADMINISTRATION=http://localhost:8081
RUN echo "window.API_BASE_URL = '/api/v1'; window.ADRESSE_ADMINISTRATION = '${ADRESSE_ADMINISTRATION}';" > /usr/share/nginx/html/config.js
EXPOSE 80
