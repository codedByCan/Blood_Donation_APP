# Kan Bağışı — WhatsApp API Backend (Node.js + whatsapp-web.js)

Android uygulamasının bağış sonrası gönderdiği `POST /api/whatsapp/send` isteğini karşılayan Node.js sunucusudur.

## Kurulum

```bash
cd whatsapp-backend
npm install
cp .env.example .env
npm start
```

İlk başlatmada terminalde bir **QR kodu** görünür. WhatsApp uygulamasında **Bağlı Cihazlar > Cihaz Bağla** üzerinden okutun. Oturum `.wwebjs_auth/` klasörüne kaydedildiği için sonraki yeniden başlatmalarda tekrar QR okutmanıza gerek kalmaz.

## Endpointler

### `GET /api/whatsapp/status`
İstemcinin bağlantı durumunu döner:
```json
{
  "ok": true,
  "ready": true,
  "state": "READY"
}
```

### `POST /api/whatsapp/send`
Android uygulamasının gönderdiği JSON gövdesi:
```json
{
  "phone": "905551234567",
  "message": "Sayın Ahmet Yılmaz, A+ kan grubu bağışınız için çok teşekkür ederiz! Hayat kurtardınız. (27.12.2026)",
  "name": "Ahmet Yılmaz",
  "bloodType": "A+",
  "date": "27.12.2026"
}
```

Başarılı yanıt:
```json
{
  "ok": true,
  "id": "true_905551234567@c.us_...",
  "to": "905551234567@c.us",
  "timestamp": 1735286400
}
```

## Sunucuda Sürekli Çalıştırma (PM2)

```bash
npm install -g pm2
pm2 start server.js --name kan-bagisi-wp
pm2 save
```

HTTPS alan adınız (ör. `https://domain.com/api/whatsapp/send`) için Nginx reverse proxy ile `http://127.0.0.1:3000` portuna yönlendirmeniz ve Android uygulamasında **Ayarlar > WhatsApp API Endpoint URL** alanına kendi adresinizi girmeniz yeterlidir.

> Not: Linux VPS'te Chromium eksikse `CHROME_PATH` değerini `.env` dosyasında belirtin (ör. `/usr/bin/chromium-browser`).
