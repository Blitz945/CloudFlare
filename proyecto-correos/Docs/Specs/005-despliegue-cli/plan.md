# Plan 005: Contenedores y Despliegue

## Archivos Afectados

| Acción | Archivo |
| :--- | :--- |
| Mover y reescribir | `proyecto-correos/Dockerfile` → `backend/Dockerfile` |
| Mover | `proyecto-correos/.dockerignore` → `backend/.dockerignore` |
| Crear | `frontend/Dockerfile` |
| Crear | `frontend/nginx.conf.template` |
| Crear | `frontend/.dockerignore` |
| Crear | `proyecto-correos/.gitignore` |

## `backend/Dockerfile`
```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## `frontend/Dockerfile`
```dockerfile
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
ENV PORT=80
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
```

## `frontend/nginx.conf.template`
```nginx
server {
    listen ${PORT};
    server_name _;
    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```
La imagen oficial de Nginx reemplaza `${PORT}` al arrancar con el puerto que asigna Railway.

## `frontend/.dockerignore`
```text
node_modules/
dist/
.angular/
```

## `proyecto-correos/.gitignore`
```text
node_modules/
dist/
.angular/
target/
*.iml
.idea/
.dev.vars
.wrangler/
.vscode/
```

## Secuencia de Comandos (PowerShell)

> Valores con `${{...}}` entre **comillas simples**. URLs de CORS **sin "/"** al final.

**1. Worker** (desde `worker/`):
```powershell
npm install
npx wrangler login
npx wrangler secret put SENDGRID_API_KEY
npx wrangler secret put FROM_EMAIL
npx wrangler secret put WORKER_SECRET
npx wrangler deploy
```

**2. Railway** (desde `proyecto-correos/`):
```powershell
railway login
railway init
railway add --database mysql
railway add --service backend
railway add --service frontend
railway domain --service backend
railway domain --service frontend
```
Los dominios se generan antes de desplegar porque cada servicio necesita la URL del otro.

**3. Variables del backend:**
```powershell
railway variables --service backend --set 'SPRING_DATASOURCE_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?allowPublicKeyRetrieval=true&useSSL=false'
railway variables --service backend --set 'SPRING_DATASOURCE_USERNAME=${{MySQL.MYSQLUSER}}'
railway variables --service backend --set 'SPRING_DATASOURCE_PASSWORD=${{MySQL.MYSQLPASSWORD}}'
railway variables --service backend --set 'WORKER_URL=https://email-worker.<subdominio>.workers.dev'
railway variables --service backend --set 'WORKER_SECRET=<mismo_valor_que_en_el_worker>'
railway variables --service backend --set 'CORS_ALLOWED_ORIGIN=https://<frontend>.up.railway.app'
```

**4. Backend** (desde `backend/`): `railway up --service backend`

**5. Frontend:** reemplazar `apiUrl` en `frontend/src/environments/environment.ts` por `https://<backend>.up.railway.app/api`; luego, desde `frontend/`: `railway up --service frontend`

## Problemas Frecuentes

| Síntoma | Causa probable |
| :--- | :--- |
| Error de CORS | `CORS_ALLOWED_ORIGIN` con "/" final o URL distinta |
| Backend no conecta a MySQL | Variables `SPRING_DATASOURCE_*` mal escritas o con comillas dobles |
| `502` al enviar | `WORKER_SECRET` distinto, `FROM_EMAIL` sin verificar o API key inválida |
| Frontend llama a localhost | No se actualizó `environment.ts` antes de `railway up` |