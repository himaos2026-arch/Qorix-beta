FROM node:22-alpine
WORKDIR /app
COPY package*.json ./
RUN npm ci --omit=dev
COPY server.js ./
COPY src ./src
RUN mkdir data && chown node data
ENV NODE_ENV=production DATA_DIR=/app/data
USER node
EXPOSE 3001
CMD ["node", "server.js"]
