# Estágio de Build do Angular
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
# Remove ng analytics prompt limitador no Docker
ENV NG_CLI_ANALYTICS=ci
RUN npm run build -- --configuration production

# Estágio de Servidor NGINX (Lightweight)
FROM nginx:alpine
# Copiar Configuração de Roteamento para SPA (Angular)
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend-angular/browser /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
