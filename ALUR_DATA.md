# Dokumentasi Arsitektur & Alur Data Terintegrasi - DonorDarah
**Versi: 2.0 (Comprehensive - No Gaps)**

Dokumen ini disusun untuk menjelaskan secara menyeluruh aspek teknis, keamanan, dan fungsional aplikasi DonorDarah. Didesain untuk menjawab pertanyaan kritis mengenai bagaimana data dikelola secara *real-time* dan aman.

---

## 1. Arsitektur Sistem & Manajemen State
Aplikasi ini menggunakan pola **MVVM-like approach** dengan **Firebase** sebagai Backend-as-a-Service (BaaS).

*   **Data Layer**: Firebase Firestore (NoSQL) & SharedPreferences.
*   **Logic Layer**: Helper Classes (AuthHelper, FirestoreHelper, NotifikasiHelper).
*   **UI Layer**: Activity dengan ViewBinding & Coroutine LifecycleScope.

---

## 2. Fase 1: Lifecycle Pengguna (Onboarding & Auth)

### A. Registrasi Tanpa Celah (Integrasi Auth & Database)
1.  **Input**: User mengisi data di `RegisterActivity`.
2.  **Auth Logic**: `AuthHelper.register()` memanggil `createUserWithEmailAndPassword`.
3.  **Database Linking**: Menggunakan `.await()` (Kotlin Coroutines), sistem menunggu UID dari Firebase Auth. UID ini **wajib** digunakan sebagai Nama Dokumen di koleksi `users`.
    *   *Kenapa?* Agar kita tidak perlu melakukan query "where email = ..." yang lambat. Kita cukup panggil `db.collection("users").document(uid)`.
4.  **Initial State**: Setiap user baru secara default memiliki `statusAktif = true` dan `fcmToken = ""`.

### B. Login & Inisialisasi Sesi (Zero Latency Experience)
1.  **Auth**: `AuthHelper.login()` memvalidasi kredensial.
2.  **Local Sync**: Setelah sukses, profil diambil dari Firestore. Field `peran` (pendonor/resipien) disimpan permanen di `PreferenceHelper`.
    *   *Penting*: `SplashActivity` menggunakan data lokal ini untuk menentukan arah navigasi dalam waktu < 500ms tanpa menunggu respon network (Offline-first approach for routing).

---

## 3. Fase 2: Mekanisme Push Notification (FCM Deep-Dive)

### A. Token Lifecycle
1.  **Generation**: Saat aplikasi dibuka, `FcmService.onNewToken()` secara otomatis menangkap token unik dari Google.
2.  **Persistence**: Token dikirim ke Firestore. Jika user logout, token di database dihapus/dikosongkan untuk mencegah "Ghost Notifications" (notifikasi terkirim ke orang yang sudah logout).

### B. Distribusi Notifikasi Berdasarkan Kriteria (Logic Server-Side)
*   **Kriteria Filter**: Golongan Darah yang Cocok + Peran 'pendonor' + `statusAktif == true`.
*   **Data Payload**: FCM mengirimkan `permintaanId` dalam data payload, bukan hanya teks. Ini memungkinkan HP Pendonor membuka halaman detail yang spesifik saat notifikasi diklik.

---

## 4. Fase 3: Transaksi Data Resipien ke Pendonor

### A. Alur Pembuatan Permintaan (Broadcast)
1.  **Resipien** mengisi form di `BroadcastActivity`.
2.  **Firestore Transaction**: Data masuk ke koleksi `permintaan`. 
    *   **Field Kunci**: `resipienId` (relasi ke user), `timestamp` (untuk sorting), `status` (OPEN/CLOSED).
3.  **Real-time Update**: `ResipienMainActivity` menggunakan `listenStokDarah()` (SnapshotListener) sehingga jika ada stok masuk, tampilan berubah otomatis tanpa refresh.

### B. Alur Respon Pendonor
1.  **Status Toggle**: Pendonor di `DonorMainActivity` bisa mematikan switch status. Ini mengubah field `statusAktif` di Firestore secara instan.
2.  **Security Rules**: (Penjelasan untuk Dosen) Hanya user dengan UID yang cocok yang bisa mengubah datanya sendiri di Firestore menggunakan Rule: `allow write: if request.auth.uid == userId`.

---

## 5. ANALISIS KASUS: "Darah Darurat O-"

**Skenario**: RS Harapan Kita butuh 2 kantong darah O- segera.

| Tahap | Entitas | Proses Teknis |
| :--- | :--- | :--- |
| **1. Request** | Resipien (Andi) | Klik Kirim. Firestore membuat dokumen `REQ_99` di bawah koleksi `permintaan`. |
| **2. Trigger** | Firebase Cloud | Sistem memfilter semua pendonor. Ditemukan: Budi (O-, Aktif). |
| **3. Dispatch** | FCM | Mengirim sinyal ke Token HP Budi: `{"permintaanId": "REQ_99", "urgensi": "high"}`. |
| **4. Receive** | FcmService | HP Budi menerima sinyal. `NotifikasiHelper` membangun `NotificationCompat` dengan sound & vibration. |
| **5. Action** | Pendonor (Budi) | Klik notifikasi. `Intent` membawa ID `REQ_99` ke `DetailPermintaanDonorActivity`. |
| **6. Fetch** | Firestore | Activity mengambil detail RS Harapan Kita berdasarkan ID `REQ_99`. Budi meluncur ke lokasi. |

---

## 6. Pertanyaan "Mebat" Dosen & Jawabannya (FAQ Teknis)

**Q: Bagaimana jika koneksi internet hilang saat registrasi?**
> **A**: Kita menggunakan Kotlin Coroutines dengan blok `try-catch`. Jika `auth.createUser` gagal atau timeout, data tidak akan ditulis ke Firestore, dan user akan mendapat pesan error via Snackbar. Integritas data tetap terjaga.

**Q: Bagaimana memastikan notifikasi hanya masuk ke pendonor yang golongannya sama?**
> **A**: Filter dilakukan pada level query/backend. Saat mengirim notifikasi, kita hanya mengambil `fcmToken` dari dokumen di koleksi `users` yang field `golonganDarah`-nya sama dengan permintaan.

**Q: Apa yang mencegah memori bocor (Memory Leak) saat mendengarkan data Firestore?**
> **A**: Penggunaan `lifecycleScope.launch`. Ketika Activity dihancurkan (`onDestroy`), Coroutine dan listener Firestore secara otomatis dihentikan oleh Lifecycle-aware components.

**Q: Bagaimana jika dua resipien minta darah di waktu yang sama?**
> **A**: Firestore bersifat asinkron dan skalabel. Setiap permintaan memiliki ID unik (`push()`), sehingga tidak akan terjadi tabrakan data (Race Condition).

---

## 7. Keamanan & Validasi Data
*   **Input Validation**: Cek email valid dan password minimal 6 karakter di level UI sebelum hit API.
*   **Authentication**: Menggunakan Firebase Auth (Token-based).
*   **Authorization**: Menggunakan Firestore Security Rules untuk membatasi hak akses baca/tulis.
