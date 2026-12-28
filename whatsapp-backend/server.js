require("dotenv").config();

const express = require("express");
const cors = require("cors");
const helmet = require("helmet");
const qrcode = require("qrcode-terminal");
const { Client, LocalAuth } = require("whatsapp-web.js");

const PORT = Number(process.env.PORT) || 3000;
const API_KEY = (process.env.API_KEY || "").trim();
const CHROME_PATH = (process.env.CHROME_PATH || "").trim();

const app = express();
app.use(helmet());
app.use(cors());
app.use(express.json({ limit: "64kb" }));

let isReady = false;
let lastQrTimestamp = null;
let clientState = "INITIALIZING";

const puppeteerOptions = {
  headless: true,
  args: [
    "--no-sandbox",
    "--disable-setuid-sandbox",
    "--disable-dev-shm-usage",
    "--disable-accelerated-2d-canvas",
    "--no-first-run",
    "--no-zygote",
    "--disable-gpu",
  ],
};

if (CHROME_PATH) {
  puppeteerOptions.executablePath = CHROME_PATH;
}

const client = new Client({
  authStrategy: new LocalAuth({ dataPath: ".wwebjs_auth" }),
  puppeteer: puppeteerOptions,
});

client.on("qr", (qr) => {
  isReady = false;
  clientState = "WAITING_QR";
  lastQrTimestamp = new Date().toISOString();
  console.log("\n=== WhatsApp QR Kodunu Telefonunuzdan Tarayın ===");
  qrcode.generate(qr, { small: true });
});

client.on("authenticated", () => {
  clientState = "AUTHENTICATED";
  console.log("[WhatsApp] Oturum doğrulandı, bağlantı tamamlanıyor...");
});

client.on("ready", () => {
  isReady = true;
  clientState = "READY";
  console.log("[WhatsApp] İstemci hazır! Mesaj gönderilebilir.");
});

client.on("auth_failure", (msg) => {
  isReady = false;
  clientState = "AUTH_FAILURE";
  console.error("[WhatsApp] Kimlik doğrulama hatası:", msg);
});

client.on("disconnected", (reason) => {
  isReady = false;
  clientState = "DISCONNECTED";
  console.warn("[WhatsApp] Bağlantı kesildi:", reason);
});

/**
 * Türkiye ve uluslararası telefon numaralarını sadece rakam formatına (ör: 905551234567) çevirir.
 */
function normalizePhoneNumber(rawPhone) {
  if (typeof rawPhone !== "string") return "";
  const digits = rawPhone.replace(/\D/g, "");
  if (digits.startsWith("90") && digits.length >= 12) return digits;
  if (digits.startsWith("0") && digits.length === 11) return `9${digits}`;
  if (digits.length === 10 && digits.startsWith("5")) return `90${digits}`;
  return digits;
}

/**
 * API_KEY tanımlıysa x-api-key header'ını doğrular.
 */
function requireApiKey(req, res, next) {
  if (!API_KEY) return next();
  const provided = (req.header("x-api-key") || "").trim();
  if (provided !== API_KEY) {
    return res.status(401).json({
      ok: false,
      error: "Yetkisiz istek: Geçersiz veya eksik API anahtarı.",
    });
  }
  return next();
}

app.get("/api/whatsapp/status", (_req, res) => {
  res.json({
    ok: true,
    ready: isReady,
    state: clientState,
    lastQrTimestamp,
  });
});

app.post("/api/whatsapp/send", requireApiKey, async (req, res) => {
  try {
    if (!isReady) {
      return res.status(503).json({
        ok: false,
        error: `WhatsApp istemcisi henüz hazır değil (durum: ${clientState}).`,
      });
    }

    const { phone, message, name, bloodType, date } = req.body || {};
    const normalizedPhone = normalizePhoneNumber(phone);
    if (normalizedPhone.length < 10 || normalizedPhone.length > 15) {
      return res.status(400).json({
        ok: false,
        error: "Geçerli bir telefon numarası gönderilmelidir (ör: 905551234567).",
      });
    }

    if (typeof message !== "string" || !message.trim()) {
      return res.status(400).json({
        ok: false,
        error: "Gönderilecek mesaj boş olamaz.",
      });
    }

    const cleanMessage = message.trim().slice(0, 2000);

    // Numaranın WhatsApp'ta kayıtlı olup olmadığını kontrol et
    const numberDetails = await client.getNumberId(normalizedPhone);
    if (!numberDetails) {
      return res.status(404).json({
        ok: false,
        error: `Bu numara (${normalizedPhone}) WhatsApp'ta kayıtlı bulunamadı.`,
      });
    }

    const sent = await client.sendMessage(numberDetails._serialized, cleanMessage);

    console.log(
      `[Gönderildi] -> ${normalizedPhone}${name ? ` (${name})` : ""}${bloodType ? ` [${bloodType}]` : ""}${date ? ` ${date}` : ""}`
    );

    return res.status(200).json({
      ok: true,
      id: sent?.id?._serialized || null,
      to: numberDetails._serialized,
      timestamp: sent?.timestamp || Math.floor(Date.now() / 1000),
    });
  } catch (err) {
    console.error("[Hata] Mesaj gönderilemedi:", err);
    return res.status(500).json({
      ok: false,
      error: "WhatsApp mesajı gönderilirken sunucu hatası oluştu.",
    });
  }
});

app.use((_req, res) => {
  res.status(404).json({ ok: false, error: "Endpoint bulunamadı." });
});

const server = app.listen(PORT, () => {
  console.log(`Kan Bağışı WhatsApp API çalışıyor: http://localhost:${PORT}`);
  console.log("POST /api/whatsapp/send");
  console.log("GET  /api/whatsapp/status");
  client.initialize();
});

async function shutdown(signal) {
  console.log(`\n${signal} alındı, sunucu kapatılıyor...`);
  server.close();
  try {
    await client.destroy();
  } catch (_) {
    // Sessizce kapat
  }
  process.exit(0);
}

process.on("SIGINT", () => shutdown("SIGINT"));
process.on("SIGTERM", () => shutdown("SIGTERM"));
