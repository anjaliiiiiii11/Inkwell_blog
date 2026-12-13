# InkWell Pro — Full-stack Blog Platform

React + Spring Boot 3 blog platform with authentication, role-based admin tools, Cloudinary image uploads, rich-text editing, engagement features, pagination/sorting, and MySQL.

## Requirements
- Java 17+
- Maven 3.9+
- Node.js 18+
- MySQL 8+

## 1. Configure MySQL
Create the database:
```sql
CREATE DATABASE inkwell_blog CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'inkwell_app'@'localhost' IDENTIFIED BY 'replace-with-a-strong-password';
GRANT ALL PRIVILEGES ON inkwell_blog.* TO 'inkwell_app'@'localhost';
```

## 2. Configure backend environment (PowerShell)
Run these commands in the same PowerShell window you will use to start the API. Set `DB_PASSWORD` to the password used in the SQL above:
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/inkwell_blog?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "inkwell_app"
$env:DB_PASSWORD = "replace-with-a-strong-password"
$env:JWT_SECRET = "set-a-long-random-secret"
$env:CLOUDINARY_CLOUD_NAME = "your-cloud-name"
$env:CLOUDINARY_API_KEY = "your-api-key"
$env:CLOUDINARY_API_SECRET = "your-api-secret"
```
Cloudinary is optional. Without Cloudinary credentials, uploaded images are saved under `backend/uploads` for local development. Set `UPLOAD_DIR` to choose another storage directory. To use Cloudinary instead, fill in its three environment variables above and restart the API. If you previously used credentials committed in this README, rotate them in Cloudinary.

## 3. Start Spring Boot
```bash
cd backend
mvn spring-boot:run
```
API: `http://localhost:8080`

## 4. Start React
In another terminal:
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`.

## First admin account
Register normally using `/api/auth/register`. The first account is a regular USER. Promote an account manually once using MySQL:
```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your-email@example.com';
```
Never expose a public admin-registration endpoint. Admin-only endpoints are protected by Spring Security.

## Features
- JWT registration/login and protected endpoints
- USER / ADMIN role-based access
- Admin dashboard with post moderation and user overview
- Cloudinary image upload endpoint
- TipTap rich-text article editor
- Likes, bookmarks and view tracking
- Search, category filters, pagination and sorting
- MySQL persistence

## Main API
### Authentication
- `POST /api/auth/register` `{ "name": "...", "email": "...", "password": "..." }`
- `POST /api/auth/login` `{ "email": "...", "password": "..." }`

### Posts
- `GET /api/posts?page=0&size=9&sort=createdAt,desc&search=&category=`
- `GET /api/posts/{id}` (increments view count)
- `POST /api/posts` (authenticated)
- `PUT /api/posts/{id}` (author or ADMIN)
- `DELETE /api/posts/{id}` (author or ADMIN)
- `POST /api/posts/{id}/like`
- `POST /api/posts/{id}/bookmark`
- `GET /api/posts/{id}/engagement`

### Uploads and administration
- `POST /api/uploads/image` multipart field `file` (authenticated)
- `GET /api/admin/overview` (ADMIN)
- `GET /api/admin/posts` (ADMIN)
- `GET /api/admin/users` (ADMIN)

## Security notes
- JWTs are stored in browser localStorage in this starter for ease of development. For production, prefer secure, HttpOnly, SameSite cookies and add refresh-token rotation.
- Restrict Cloudinary upload formats and size limits further for your deployment.
- Add email verification, password reset, rate limiting, moderation, backups, and HTTPS before production.
- Set a strong, unique JWT secret and keep credentials out of source control.
