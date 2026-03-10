# Prediction Market – Frontend

React 18 + Vite + TailwindCSS + Axios. Gọi API backend (Spring Boot).

## Chạy

1. Cài dependency: `npm install`
2. Chạy backend tại `http://localhost:8082` (hoặc port bạn cấu hình).
3. Chạy frontend: `npm run dev` → mở http://localhost:3000

Vite proxy `/api` sang backend nên không cần CORS khi dev.

## Build

- `npm run build` → ra thư mục `dist/`
- `npm run preview` → xem bản build local
