const fs = require('fs');
const path = require('path');

const distDir = path.join(__dirname, 'dist');
const staticDir = path.join(__dirname, '..', 'src', 'main', 'resources', 'static');

if (!fs.existsSync(distDir)) {
  console.error('Chưa có thư mục dist. Chạy: npm run build');
  process.exit(1);
}

// Xóa nội dung static cũ (giữ lại thư mục)
if (fs.existsSync(staticDir)) {
  for (const name of fs.readdirSync(staticDir)) {
    fs.rmSync(path.join(staticDir, name), { recursive: true, force: true });
  }
} else {
  fs.mkdirSync(staticDir, { recursive: true });
}

// Copy toàn bộ dist sang static
fs.cpSync(distDir, staticDir, { recursive: true });
console.log('Đã đồng bộ: frontend/dist → src/main/resources/static');
console.log('Chạy lại ứng dụng Spring Boot (hoặc Build Project) rồi mở http://localhost:8082');
