# Panduan Konfigurasi Supabase untuk DuoChat

Dokumen ini menjelaskan semua hal yang diperlukan dari **Supabase** untuk menjalankan aplikasi **DuoChat** ("*Satu aplikasi. Dua orang. Lebih privat.*").

---

## 1. Apa Saja yang Diperlukan dari Supabase?

Untuk menghubungkan DuoChat ke Supabase, Anda memerlukan:

### A. Kredensial Project (Supabase Dashboard)
1. **Supabase Project URL**:
   - Ditemukan di: `Project Settings` > `API` > `Project URL`
   - Format: `https://<project-ref>.supabase.co`
2. **Supabase Anon Public API Key**:
   - Ditemukan di: `Project Settings` > `API` > `Project API keys` > `anon` `public`
   - Kunci ini aman digunakan di aplikasi Android klien untuk mengakses REST PostgREST dan Realtime WebSocket.

### B. Database PostgreSQL (Tabel & Relasi)
Eksekusi file [`schema.sql`](file:///D:/ChatPrivate/supabase/schema.sql) di Supabase SQL Editor. File tersebut membuat 8 tabel utama:
1. `profiles`: Data profil pengguna, status online, baterai, dan relasi ke pasangan.
2. `pairings`: Sistem kode unik pairing 8 karakter (`DUO-XXXX`) dengan masa berlaku 24 jam.
3. `conversations`: Ruang obrolan intim yang secara eksklusif hanya menghubungkan 2 orang (`user_a_id` & `user_b_id`).
4. `conversation_members`: Preferensi personal percakapan (pin, custom wallpaper).
5. `messages`: Pesan terenkripsi (menyimpan **hanya** `ciphertext` AES-256-GCM dan `nonce` acak, tanpa plaintext di server).
6. `message_attachments`: Metadata brankas berkas/foto/audio terenkripsi (dengan fitur strip EXIF otomatis dan burn-after-reading).
7. `devices`: Token FCM untuk notifikasi panggilan/pesan tersamar (*ghost notification*).
8. `user_settings`: Preferensi privasi (tanda dibaca, indikator mengetik, stealth mode).

### C. Supabase Realtime (Publikasi Obrolan Langsung)
Mengaktifkan replikasi real-time untuk tabel:
- `messages` (penerimaan pesan seketika tanpa refresh)
- `pairings` (notifikasi otomatis ketika pasangan memasukkan kode)
- `conversations` (pembuatan ruang obrolan langsung)
- `profiles` (status online/terakhir dilihat)

### D. Supabase Storage (Brankas Media Terenkripsi)
- **Bucket ID**: `vault-media`
- **Tipe**: Private (Non-public)
- Digunakan untuk mengunggah dan mengunduh foto rahasia, rekaman audio bisikan, dan berkas brankas terenkripsi.

### E. Supabase Authentication (Google OAuth)
- Dikonfigurasi di: `Authentication` > `Providers` > `Google`
- Masukkan:
  - **Client ID (Web)** dari Google Cloud Console.
  - **Client Secret (Web)** dari Google Cloud Console.
- Masukkan URL Redirect Supabase ke Google Cloud Console Authorized Redirect URIs:
  `https://<project-ref>.supabase.co/auth/v1/callback`

---

## 2. Langkah Cepat Pemasangan (Setup 3 Menit)

### Langkah 1: Jalankan Skrip SQL
1. Buka [Supabase Dashboard](https://app.supabase.com).
2. Pilih project Anda, lalu masuk ke menu **SQL Editor** di sidebar kiri.
3. Klik **+ New Query**.
4. Salin seluruh isi file [`supabase/schema.sql`](file:///D:/ChatPrivate/supabase/schema.sql) dan tempel ke editor.
5. Klik tombol **Run** (atau tekan `Ctrl + Enter`).
6. Pastikan output menyatakan `Success. No rows returned`.

### Langkah 2: Masukkan Kredensial ke Android App
Buka file [`SupabaseConfig.kt`](file:///D:/ChatPrivate/app/src/main/java/com/duochat/app/data/remote/SupabaseConfig.kt):

```kotlin
object SupabaseConfig {
    // Ganti dengan URL project Supabase Anda
    var SUPABASE_URL: String = "https://your-project-id.supabase.co"

    // Ganti dengan anon public key dari Supabase Dashboard
    var SUPABASE_ANON_KEY: String = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Langkah 3: Verifikasi Koneksi
Jalankan aplikasi Android. Aplikasi sekarang akan otomatis berkomunikasi dengan Supabase untuk sinkronisasi profil, pembuatan kode pairing, pertukaran pesan terenkripsi, dan penyimpanan media brankas!
