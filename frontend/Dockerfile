FROM node:20-alpine AS build
WORKDIR /app

RUN npm config set registry https://registry.npmmirror.com
RUN corepack enable && corepack prepare pnpm@9.15.4 --activate

COPY package.json ./
RUN pnpm install

COPY . .
ARG MODE=production
RUN pnpm build --mode ${MODE}

FROM nginx:1.27-alpine
RUN rm -f /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
