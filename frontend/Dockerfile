# Build stage
FROM node:16-alpine AS build

WORKDIR /app

# Copy package.json and package-lock.json
COPY package.json package-lock.json* ./

# Install dependencies
RUN npm ci

# Copy the rest of the files
COPY . .

# Build the application
RUN npm run build

# Runtime stage
FROM node:16-alpine

WORKDIR /app

# Copy necessary files from build stage
COPY --from=build /app/package.json /app/package-lock.json* ./
COPY --from=build /app/node_modules ./node_modules
COPY --from=build /app/.next ./.next
COPY --from=build /app/public ./public
COPY --from=build /app/next.config.js ./

# Set environment to production
ENV NODE_ENV=production

EXPOSE 3000

# Start the application
CMD ["npm", "start"]
