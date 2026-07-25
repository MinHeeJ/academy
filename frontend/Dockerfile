FROM node:20.11.0-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm install
COPY tsconfig.json vite.config.ts tailwind.config.js postcss.config.js index.html ./
COPY src ./src
RUN npm run build

FROM nginx:1.27.3-alpine
RUN addgroup -S non-root \
    && adduser -S -G non-root non-root \
    && apk add --no-cache libcap \
    && setcap 'cap_net_bind_service=+ep' /usr/sbin/nginx \
    && chown -R non-root:non-root /var/cache/nginx /run /var/run /var/log/nginx /etc/nginx/conf.d /usr/share/nginx/html
COPY --chown=non-root:non-root nginx.conf /etc/nginx/conf.d/default.conf
COPY --chown=non-root:non-root --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
USER non-root
HEALTHCHECK --interval=30s --timeout=3s --retries=3 CMD wget -qO- http://127.0.0.1/ || exit 1
