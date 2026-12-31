FROM node:22-alpine AS build
WORKDIR /app
COPY package*.json angular.json tsconfig*.json ./
RUN npm install
COPY src ./src
RUN npm run build
FROM nginx:alpine
COPY --from=build /app/dist/trustshield/browser /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
