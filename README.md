# DocPix

**DocPix** *(formerly NexaKit / MediaForge Studio)* is an all-in-one Android document scanner, media lab & PDF utility suite built with **Kotlin**, **Jetpack Compose (Material 3)**, **Haze Frosted Glass**, **ML Kit Document Scanner & OCR**, **Room Database**, **PDFBox-Android**, and **Groq / Google Gemini Streaming REST API**.

Designed around **Zero-Blur Crystal Clear Liquid Glass (iOS 26 Style)** (`#070B14` Vivid Aurora Dark / `#EAF2FB` Daylight Pastel Light) crafted with **Google Stitch Canvas** (`DESIGN.md`): color lives exclusively in the ambient aurora background while every floating header, card, button, centered PDF icon orb, and scrubbable bottom navbar is pure colorless `0px`-blur clear glass with crisp specular highlights.

---

## Download & Install APK (`v1.6.4`)

- **Direct Download (`v1.6.4`):** [DocPix.apk](https://github.com/rtbrnjn/NexaKit/releases/download/v1.6.4/DocPix.apk)
- **F-Droid Repository (Auto-Update via F-Droid / Droid-ify / Neo Store):** [Buka Halaman Repo F-Droid & QR Code](https://rtbrnjn.github.io/NexaKit/)
  - Repo URL: `https://rtbrnjn.github.io/NexaKit/fdroid/repo`
  - SHA-256 Fingerprint: `BDA1BEE33DD753DA094BB7378C107FEC4F34E78FF45A26AE8FB96AF5AE282C9E`
- **All Releases:** [GitHub Releases](https://github.com/rtbrnjn/NexaKit/releases)
- **Design System (`DESIGN.md` & Stitch Canvas):** [DocPix UI Upgrade on Stitch Canvas](https://stitch.google.com/projects/16712739461915724172)

### Panduan Instalasi Cepat
1. Unduh `DocPix.apk` dari halaman Releases di atas (atau cukup tekan **"Update Sekarang"** langsung dari dalam aplikasi DocPix v1.4.8+ untuk unduh & instalasi otomatis!).
2. Buka file APK di perangkat Android Anda (Android 8.0 / API 26+). Jika diminta, izinkan *Install from unknown sources*.
3. Pengguna **NexaKit v1.2.0 – v1.4.1** dan **DocPix v1.4.2 – v1.6.3** yang memakai rilis signed dari GitHub dapat langsung menimpa instalasi lama tanpa menghapus data atau API Key tersimpan (`applicationId` dan keystore release tetap sama).

---

## What's New in v1.6.4 ("Fluid Water Navbar, 2 Non-Glass Themes, Zero-Leak Haptic Toggle & Pro Mockup/Collage Studio")
- **Animasi Cair Seperti Air pada Bottom Navigation Bar:** Lensa aktif navbar bawah kini memakai fisika pegas ganda (*leading meniscus + elastic trailing tail*) yang meregang membentuk jembatan tetesan air organik, menyempit di bagian pinggang, memunculkan riak air (*ripple*) halus, dan memantul lembut seperti tetesan air sungguhan baik saat **diseret dengan jari (drag/scrub)** maupun saat **diketuk manual** berpindah tab.
- **2 Tema Non-Liquid-Glass Baru di Pengaturan (`Gaya Tema`):**
  - **Material 3 (`MATERIAL_SOLID`):** Permukaan solid modern yang bersih, tajam, kontras tinggi, dengan aksen biru kobalt tanpa efek kaca transparan maupun bola aurora.
  - **Editorial (`EDITORIAL_PAPER`):** Nuansa kertas matte hangat (*warm cream* Light / *rich espresso* Dark) beraksen terakota & amber yang nyaman dibaca dan berkarakter majalah.
  - Tema **Liquid Glass** (kaca bening `0px` blur + 5 latar Aurora) tetap tersedia sebagai opsi utama.
- **Perbaikan Tuntas Sakelar Haptic (`0%` Bocor Saat Pindah Tab):** Memperbaiki *stale closure* pada pengamat `HorizontalPager` sehingga mematikan **Getaran Haptic** di Settings kini 100% membungkam getaran saat loncat langsung antar tab (mis. Media Lab → Settings), saat menggeser layar, saat menggeser navbar, maupun saat mengetuk tombol — sekaligus menghilangkan getaran berlebih pada tab perantara saat loncat tab.
- **Upgrade Besar Mockup Studio Pro & Collage Studio Pro (Jauh Melampaui Editor Galeri):**
  - **Mockup Studio Pro:** Naik menjadi **9 bingkai perangkat** (+**3D Card** perspektif isometrik `Camera` dengan ketebalan sisi metalik, **Polaroid Print** klasik, dan **Glass Bento** ala keynote), **4 finish bodi metalik** (*Obsidian, Titanium, Silver, Gold*), **5 template studio 1-ketuk** (*App Launch, 3D Keynote, Store Promo, Polaroid, Minimalist*), **Auto Color Palette** (ekstraksi warna otomatis dari foto), **5 pola tekstur canvas** (*Dot Grid, Grid Studio, Diagonal, Spotlight*), dan **Stiker Badge Promo sudut** (`NEW`, `PRO`, `50% OFF`, atau teks kustom).
  - **Collage Studio Pro:** Kini mendukung hingga **9 foto** dan **10 layout studio** (+**Film 35mm** lengkap lubang rol film & nomor frame, **Diagonal Split**, **Majalah Hero**, dan **Scrapbook** miring bertempel washi-tape), **7 filter warna studio** (*Cerah, Film Hangat, Sejuk, Noir B&W, Retro, Matte*), **6 latar gradasi studio**, slider **Bingkai Foto Cetak (Border)** & **Bayangan Kartu (Shadow)**, tekstur **Dot Grid**, **Balik Horizontal (Flip)** & **Acak Urutan (Shuffle)**, **3 gaya tipografi caption** (*Modern, Majalah Serif, Mesin Tik Mono*), serta **Stiker Stamp sudut**.

## Highlights in v1.6.3 ("Real PDF Text Editor 2.0, 19 PDF Tools, Stitch Liquid Glass Icon, Pinch/Zoom Collage, Mockup Pro & Simplified Settings")
- **Ikon Aplikasi Modern Liquid Glass Baru (Google Stitch Canvas):** Ikon Adaptif (`108dp` Vector Cosmic Aurora + Crystal Clear Document/Photo Prism) & Material You Monochrome dirancang selaras dengan UI Liquid Glass di dalam aplikasi, ditampilkan penuh warna di **About DocPix**.
- **Real Edit Teks PDF 2.0 (`Edit PDF`):**
  - Ketuk langsung teks yang sudah ada di dalam PDF (ekstraksi `TextPosition` PDFBox + fallback ML Kit OCR otomatis untuk PDF scan) untuk **mengubah isi teks atau menghapus teks asli** dengan penutup warna kertas otomatis!
  - Kontrol tipografi lengkap untuk teks editan maupun teks baru: pilihan **Font (`Sans / Helvetica`, `Serif / Times`, `Mono / Courier`)**, **Slider Ukuran (`8–48 pt`)**, toggle **Bold** & **Italic**, 6 warna tinta, **Stempel Cepat** (*Tanggal Hari Ini, Disetujui, LUNAS, RAHASIA*), ketuk ulang teks untuk edit kapan saja, **Slider Ketebalan Garis (`1–24 pt`)**, **Simpan & Tempel TTD**, dan tombol silang (`X`) untuk menutup file PDF terpilih.
- **19 Alat PDF Offline (+5 Kemampuan Baru):**
  - **Urutkan, Putar & Hapus Halaman (`Organize`)**: Geser urutan halaman (`←`/`→`), balik urutan, putar 90°, atau hapus halaman.
  - **Crop Margin PDF**: Potong margin putih berlebih dengan pratinjau langsung dan preset cepat.
  - **PDF Hitam-Putih (*Grayscale / Hemat Tinta*)**: Konversi cetak hitam-putih kontras tinggi.
  - **Bandingkan 2 PDF (*Compare PDF*)**: Deteksi baris teks yang ditambah (`+`) dan dihapus (`-`) antar dua versi PDF.
  - **Metadata PDF**: Lihat, ubah, atau hapus seluruh metadata penulis/XMP (mode privasi).
- **Media Lab Upgrade — Interactive Collage & Mockup Studio Pro:**
  - **Collage Grid Interaktif:** Cubit 2 jari (*pinch-to-zoom* `1x–4x`), geser 1 jari (*pan*), ketuk sel untuk memilih, slider zoom manual, putar 90° per foto, dukung hingga **6 foto**, **6 pola grid** (*Grid, Sejajar, Susun, 1 Besar, Mosaik, Polaroid*), caption bawah, margin luar/dalam, dan 10 warna bingkai.
  - **Mockup Studio Pro:** **6 bingkai perangkat** (*Smartphone, iPhone Dynamic Island, Frameless Glass, Browser Window, Laptop Pro, Tablet*), **8 tema gradient**, cubit/geser langsung di preview, kemiringan (*tilt* `-15°..+15°`), serta **Judul & Subjudul Promo**.
- **Pengaturan Lebih Sederhana, Tema Background, Toggle Haptic & Reset Navbar:**
  - **Tampilan Settings Diringkas** dengan menu *accordion* yang bersih agar tidak menumpuk.
  - **5 Tema Background Aurora** (*Aurora, Sunset, Ocean, Emerald, Minimal*) yang langsung mengubah nuansa seluruh aplikasi sementara seluruh panel kaca tetap bening.
  - **Sakelar Getaran Haptic** global untuk menyalakan/mematikan haptic di seluruh aplikasi.
  - **Ketuk Navbar Bawah Selalu Kembali ke Halaman Awal:** Mengetuk tab mana saja di navbar bawah (termasuk tab aktif) otomatis menutup sub-alat dan menggulir ke halaman utama paling atas.

## Highlights in v1.6.2 ("Readable Update Dialog, Rich Markdown Notes, Auto-Delete Installer APK & AI Chat Bar Fix")
- **Pop-up "Pembaruan Tersedia" Lebih Jelas & Tidak Terlalu Transparan:** Latar dialog pembaruan kini memakai permukaan kaca pekat yang nyaman dibaca (`95%` Dark / `97%` Light) dengan bingkai specular kaca bening sehingga teks catatan rilis tidak tertabrak tampilan di belakangnya.
- **Format Markdown Asli pada Catatan Rilis:** Judul (`#`/`##`/`###`), teks **tebal** (`**...**`), teks *miring* (`*...*`), tautan, kode inline, dan daftar poin kini dirender rapi dengan tipografi asli tanpa memunculkan karakter bintang (`*`) maupun pagar (`#`) mentah.
- **Hapus Otomatis File APK Setelah Update Selesai:** Menambahkan receiver `ACTION_MY_PACKAGE_REPLACED` serta pembersih otomatis saat startup, saat versi sudah terbaru, dan saat unduhan dibatalkan untuk menghapus `DocPix-update.apk` (~50 MB) dan file `.part` secara otomatis dari penyimpanan perangkat.
- **Posisi Kolom Chat AI Studio Diangkat Lebih Nyaman:** Menambahkan *navigation bar + IME union insets* pada tab **Chat & Tanya PDF** sehingga bilah input chat selalu melayang rapi di atas Floating Bottom Navbar (tidak lagi tenggelam terlalu ke bawah atau menabrak navbar pada HP dengan tombol navigasi).

## Highlights in v1.6.1 ("Interactive Visual PDF Editor, PDF Quick Search & Auto Target-KB Compressor")
- **Fitur Baru — Interactive Visual PDF Editor (`Edit PDF` · 15 Offline PDF Tools):**
  - Edit halaman PDF langsung di perangkat 100% offline dengan 5 alat visual di atas pratinjau halaman asli: **Coret / TTD** (tanda tangan & coretan jari halus), **Teks** (ketuk halaman untuk menambah teks & geser bebas posisinya), **Stabilo** (highlight kuning transparan), **Tipe-X** (tutup typo dengan kotak putih lalu timpa teks baru), dan **Sensor / Redact** (blok hitam permanen untuk NIK/rekening).
  - Dilengkapi navigasi antar-halaman (`< Hal X / N >`), **Undo / Redo**, **Bersihkan Halaman**, pilihan warna tinta & ketebalan, serta burn-in permanen ke file PDF via PDFBox (mendukung rotasi halaman 0°/90°/180°/270°).
  - Terintegrasi langsung di menu **Share Android (`Open with DocPix -> Edit & Tanda Tangan PDF`)** saat membuka PDF dari WhatsApp atau File Manager.
- **Pencarian Cepat di PDF Suite:** Kolom pencarian kaca bening di bagian atas PDF Suite untuk menyaring ke-15 alat secara instan menggunakan nama maupun kata kunci Bahasa Indonesia (`edit`, `ttd`, `scan`, `kompres`, `word`, `kunci`).
- **Kompresi Target Ukuran KB Otomatis (`< 200 KB`, `< 500 KB`, `< 1 MB`) di Media Lab:** Mode *binary-search* otomatis yang menyesuaikan kualitas gambar agar ukuran file langsung muat di bawah batas KB (ideal untuk KTP, pendaftaran CPNS, beasiswa, dan unggah formulir).

## Highlights in v1.6.0 ("Zero-Blur Crystal Clear Liquid Glass, Centered PDF Suite & iPhone Scrubbable Navbar")
- **Zero-Blur Pure Colorless Crystal Clear Liquid Glass (`0dp` Blur — 120fps Locked):**
  - Menghapus seluruh efek blur/frosted (`0dp`) dan seluruh fill warna/gelap buram pada header (`DocPix · Media Lab`, `DocPix · PDF Suite`, `DocPix · AI Studio`, `DocPix · Settings`), kartu, tombol, pil, gelembung chat, medali ikon, dan floating bottom navbar.
  - **Hanya background aurora yang berwarna** (Dark Mode: Cyan/Cobalt/Violet/Emerald + grid titik mikro; Light Mode: Sky/Mint/Lavender), sehingga seluruh permukaan kaca bening tak berwarna membiaskan latar secara jernih dengan kilau tepi specular putih yang tajam.
  - Dilengkapi *soft edge alpha fade* tipis pada container scroll agar kartu yang ter-scroll tidak bertabrakan teks dengan header & bottom dock bening.
- **iPhone iOS 26 Scrubbable Bottom Navbar + Haptic Instan Tanpa Jeda:**
  - **Pil Tab Aktif Bening Bercahaya (Tidak Menghitam):** Tab aktif pada bottom navbar & AI Studio segmented bar berupa lensa kaca bening terang (`clearLiquidLensBrush`) yang tetap tembus warna background.
  - **Bisa Digeser Langsung (Drag/Scrub):** Geser jari kiri–kanan langsung di atas bottom navbar seperti iPhone untuk meluncurkan lensa kaca yang membesar tipis (*lens bloom*) dan memindahkan halaman secara real-time.
  - **Haptic Instan (0ms Delay):** Memperbaiki jeda haptic `settledPage` (~300ms) — kini getaran haptic muncul seketika saat tab diketuk maupun tepat saat geseran jari melintasi batas tab berikutnya.
- **PDF Suite 14 Menu Berikon Terpusat (*Centered*):**
  - 2 kartu unggulan spotlight atas (**Scan Document** + pil `Kamera`, **Ekstrak Teks PDF** + pil `OCR Offline`) serta seluruh 12 alat PDF di bawah kategori **CONVERT**, **ORGANIZE & OPTIMIZE**, dan **ANNOTATE & SECURITY** kini menggunakan medali bola kaca bening terpusat di tengah dengan judul dan deskripsi simetris.

## Highlights in v1.5.0 ("Liquid Glass 2.0: Editorial Precision via Stitch Canvas")
- **Stitch Canvas Design System (`DESIGN.md`) & Token Upgrade (WCAG AA Verified):**
  - **Obsidian Aurora Studio (Dark Mode)** `#0B111E` dan **Daylight Glass Atelier (Light Mode)** `#F3F7FC` dengan permukaan kaca bening (`0.068f -> 0.022f` Dark / `0.78f -> 0.48f` Light), border specular diagonal dengan hairline slate pada Light Mode, serta aksen radial glaze pada kartu unggulan.
  - **Editorial Typography & Tabular Telemetry:** Skala tipografi lebih tegas (eyebrow minimum `12sp` uppercase tracking lebar) dipadu angka monospace tabular (`tnum`) untuk ukuran file, penghematan ruang penyimpanan, jumlah halaman, dan stempel waktu.
  - **Dual-Tone Header & Engraved Icon Badges:** Prefix merek **`DocPix`** pada header atas diberi aksen *Precision Cyan*, seluruh ikon alat menggunakan `EngravedIconBadge` squircle berbingkai aksen, dan Floating Bottom Dock tampil lebih kontras di Light & Dark Mode.
- **Media Lab Upload Hero Lebih Informatif:** Kartu unggah utama kini menampilkan 3 pil kapabilitas ringkas (**100% Offline**, **EXIF Safe**, **Batch ZIP**), kartu akses cepat **Scan Dokumen (Kamera)** berbingkai aksen, dan modul **Recent Creations** dengan telemetri ukuran/tanggal tabular.
- **PDF Suite Editorial Categorized Hub:** 14 alat PDF kini dikelompokkan rapi agar jauh lebih mudah dipindai — 2 kartu unggulan spotlight di atas (**Scan Document** & **Ekstrak Teks PDF**), diikuti 3 kategori terstruktur (**CONVERT**, **ORGANIZE & OPTIMIZE**, **ANNOTATE & SECURITY**).
- **AI Studio & Settings Lebih Rapi & Terstruktur:**
  - **AI Studio:** Gelembung jawaban AI kini dilengkapi header `DocPix AI` + tombol salin melingkar berbingkai di kanan atas, gelembung pengguna bergaya gradasi Cyan-Blue, serta bar composer kaca frosted yang terpadu di atas dock.
  - **Settings:** Kartu **Storage & Telemetry** dipromosikan tepat di bawah **Appearance** dengan tile sorotan emerald tabular (`Total Storage Saved`), tombol panduan API Key gratis terintegrasi rapi di dalam **Dual-Engine AI Vault**, dan pemilih tema kaca 3 arah lebih tegas.

## Highlights in v1.4.9 ("Luminous Aurora & Daylight Backdrop, Markdown AI Formatting & Streamlined 2-Tab AI Studio")
- **Latar Belakang Luminous Aurora & Daylight Studio (Anti-Slop UI + WCAG AA Verified):**
  - **Dark Mode:** Dasar *Deep Midnight Navy* (`#0D1320`) berpadu 3 *Luminous Mesh Light Orbs* (**Electric Cobalt `#2563EB`** `0.32f`, **Luminous Cyan `#06B6D4`** `0.26f`, **Soft Violet `#6366F1`** `0.24f`), sorotan *diagonal architectural light beam*, dan *micro-dot grid* `22.dp` di dalam `drawWithCache` (60/120fps tanpa lag).
  - **Light Mode:** Dasar *Crisp Ice White* (`#F0F5FA`) dengan *Luminous Pastel Mesh Orbs* (**Cerulean Sky `#60A5FA`** `0.42f`, **Mint Aqua `#34D399`** `0.32f`, **Soft Periwinkle `#A78BFA`** `0.30f`) di balik kartu kaca bening `0.58f → 0.30f` dengan kontras teks terverifikasi WCAG AA.
- **Markdown-to-`AnnotatedString` pada Jawaban AI Studio & Chat PDF:** Gelembung jawaban AI kini merender `**teks tebal**`, `*teks miring*`, `• ` bullet list rapi, heading, dan `` `inline code` `` monospace tanpa menampilkan karakter bintang mentah (`**` / `*`).
- **AI Studio Lebih Rapi (2 Tab Utama & Hapus Image Creation):** Seluruh kode/UI *Image Creation* dihapus; pemilih mode AI Studio kini tampil ringkas dengan 2 tab fungsional: **Chat & Tanya PDF** (mendukung chat umum sekaligus ringkas/tanya dokumen PDF) dan **Prompt Generator**.

## Highlights in v1.4.8 ("In-App APK Auto-Updater & Automatic Package Installer")
- **Unduh Pembaruan Langsung di Dalam Aplikasi (Tanpa Browser):** Menekan **"Update Sekarang"** pada dialog pembaruan *Liquid Glass* kini mengunduh `DocPix.apk` langsung secara internal (`Dispatchers.IO`) dengan penanganan *redirect* GitHub Releases otomatis dan validasi integritas APK menuju `cacheDir/updates/DocPix-update.apk`.
- **Liquid Glass Progress Bar Real-Time (0% – 100%):** Dialog pembaruan menampilkan progress bar halus, persentase unduhan real-time, ukuran byte terunduh/total, serta tombol batal unduhan.
- **Pemicu Layar Pemasangan Android Otomatis:**
  - Izin `REQUEST_INSTALL_PACKAGES` dan path `FileProvider` khusus `updates/` sudah terdaftar.
  - Begitu unduhan mencapai `100%`, aplikasi memeriksa `canRequestPackageInstalls()`. Jika belum aktif, otomatis mengarahkan ke pengaturan *Install unknown apps* khusus DocPix dan langsung melanjutkan instalasi saat kembali ke aplikasi; jika sudah aktif, layar pemasangan paket sistem langsung terbuka melalui `FileProvider`.

## Highlights in v1.4.7 ("True Clear Liquid Glass, Liquid Morphing Navbar, IME Auto-Scroll, Prompt Generator & AI Image Creation")
- **True Clear Translucent Liquid Glass & Ambient Light Orbs Backdrop:**
  - Lapisan kaca bening tembus pandang (*Dark Mode:* gradasi tipis `0.05f → 0.015f`, blur ringan `14.dp`, *Specular Rim Highlight* `0.35f → 0.06f`; *Light Mode:* `0.55f → 0.30f`, border putih terang `0.85f → 0.20f`) pada kartu, dialog, dan floating dock.
  - Kanvas latar `LiquidGlassBackdrop` berbasis `drawWithCache` statis (60/120fps) berisi *Ambient Soft Light Orbs* (Dark `#090C10` + Cool Blue `#1D4ED8` & Cyan `#0E7490`; Light `#EDF2F7` + pastel Sky Blue `#93C5FD` & Mint `#A7F3D0`) serta *micro-dot grid* `22.dp` (alpha `0.05f`).
- **Liquid Morphing Bottom Navigation Bar:** Kapsul kaca dock bawah meluncur 1:1 bersama `HorizontalPager` dengan pegas elastis (`dampingRatio = 0.78f`, `stiffness = 380f`), efek peregangan (*subtle stretch/squash*) saat berpindah tab, kilau specular, dan transisi skala/opasitas ikon-label real-time tanpa rekomposisi tambahan.
- **Auto-Scroll Input AI Studio ke Atas Keyboard (`imePadding` + `BringIntoViewRequester`):** Seluruh kolom teks di AI Studio otomatis terangkat dan tergulir mulus tepat di atas keyboard saat difokuskan maupun saat teks bertambah panjang.
- **Fitur Baru AI Studio — Prompt Generator & Image Creation:**
  - **Prompt Generator (Prompt Maker):** Ubah ide singkat menjadi prompt Bahasa Inggris profesional + *Negative Prompt* dengan pilihan target (*AI Gambar* / *AI Video*), gaya visual (*Cinematic Photo*, *Liquid Glass 3D*, *Anime*, *Minimalist Vector*, *Product Studio*), pencahayaan (*Soft Ambient*, *Golden Hour*, *Neon Cyberpunk*), rasio aspek (`1:1`, `16:9`, `9:16`, `4:5`), tombol **Salin**, serta pintasan **"Kirim ke Image Creation"**.
  - **Image Creation (Gemini / Imagen REST API):** Hasilkan gambar AI langsung menggunakan Gemini API Key tersimpan dengan rasio `1:1`, `16:9`, `9:16`, atau `3:4`, pratinjau dalam bingkai *Liquid Glass*, tombol **Simpan ke Galeri (`Pictures/DocPix`)**, dan **Bagikan**.

## Highlights in v1.4.6 ("Adaptive DP App Icon & Material You Themed Icons")
- **Ikon Aplikasi DP Baru (`logo_docpix.png`) dalam Android Adaptive Icon Safe Zone:** Emblem gabungan dokumen (**D**) dan gambar (**P**) baru diposisikan presisi di dalam safe zone (`108dp × 108dp`) sehingga tampil tajam tanpa terpotong di launcher lingkaran, squircle, persegi tumpul, maupun teardrop, beserta seluruh resolusi legacy `mipmap` (`mdpi` hingga `xxxhdpi`).
- **Adaptif Tema Sistem Light / Dark & Material You Themed Icons (Android 13+):**
  - Layer `<background>` otomatis menyesuaikan tema sistem (`#F4F6F9` di Light Mode, `#0E1116` di Dark Mode).
  - Layer `<foreground>` berbasis vector tajam dengan kontras tinggi (`#111827` di Light Mode, `#E2E8F0` di Dark Mode).
  - Layer `<monochrome>` (`ic_launcher_monochrome.xml`) mendukung penuh fitur **Themed Icons / Ikon Bertema** Android 13+ sehingga warna ikon DocPix otomatis mengikuti palet wallpaper HP.
- **Ikon Adaptif di Layar Settings / About & Splash:** Kartu **About DocPix** dan latar splash kini menampilkan ikon DP baru yang otomatis menyesuaikan tema Light/Dark aplikasi.

## Highlights in v1.4.5 ("60/120fps Smooth Startup, Batch ZIP Export, Ekstrak Teks PDF / OCR & Liquid Glass Fallback")
- **Cold Start & Navigasi 60/120fps Bebas Patah-Patah:**
  - Inisialisasi berat saat buka aplikasi (`PDFBoxResourceLoader`, pembacaan `EncryptedSharedPreferences`, pemindaian riwayat *Recent Creations*, serta pengecekan *Auto-Update* GitHub API) dipindahkan ke `Dispatchers.IO` dengan penundaan `800ms` setelah frame UI pertama ter-render.
  - `HorizontalPager` menggunakan *lazy composition* (`beyondViewportPageCount = 0`), *sliding pill* dock bawah membaca offset langsung di fase layout (0 rekomposisi per piksel geser), dan animasi *infinite* pada latar belakang dihapus.
  - Pemisahan tegas *Liquid Glass*: efek blur GPU (`RenderEffect` via Haze) hanya aktif pada chrome navigasi mengambang di **Android 12+ (API 31+)** dengan fallback frosted polos ringan untuk **Android 8–11 (API 26–30)**, sedangkan kartu konten statis memakai kaca transparan polos tanpa blur overdraw. Build rilis tetap dioptimalkan penuh dengan R8 (`isMinifyEnabled = true`, `isShrinkResources = true`).
- **Kompresi Batch ke ZIP & Share Langsung (Media Lab):** Tambahan tombol **"Simpan sebagai ZIP"** di Compressor untuk mengemas banyak foto terkompresi menjadi satu file `.zip` rapi di `Documents/DocPix` yang langsung siap dibagikan ke WhatsApp/Telegram.
- **Ekstrak Teks PDF & OCR Offline (PDF Suite · 14 Tools):** Alat baru **Ekstrak Teks PDF** untuk menyalin teks dari PDF digital maupun hasil scan (via ML Kit OCR offline) beserta tombol **"Ringkas di AI Studio"** satu ketukan.
- **Quick Paste ("Tempel") & Reset ("Bersihkan") di AI Studio:** Tombol ringkas di atas kolom catatan produk Copywriter dan kolom pertanyaan PDF AI agar pengguna dapat menempel atau mengosongkan teks dengan cepat.

## Highlights in v1.4.4 ("Recent Creations, Image-to-PDF Reorder & Orientasi, Preset Kompresi & Haptic Feedback")
- **Daftar File Terakhir (*Recent Creations*) di Media Lab & PDF Suite:** Kartu kaca ringkas di bagian bawah Media Lab dan PDF Suite yang menampilkan hingga 5 file terakhir beserta ukuran dan waktu pembuatan, lengkap dengan tombol ikon cepat untuk **Buka file** (`Intent.ACTION_VIEW` via `FileProvider`), **Bagikan file** (`Intent.ACTION_SEND`), atau hapus dari riwayat.
- **Pengaturan Urutan Foto & Orientasi Halaman Image-to-PDF:** Pratinjau bernomor urut (`1, 2, 3…`) dengan tombol panah naik/turun untuk mengatur urutan halaman serta pilihan ukuran/orientasi ringkas (**Sesuai Ukuran Foto**, **A4 Portrait**, **A4 Landscape**) sebelum dialog rename & simpan PDF.
- **Preset Kompresi Cepat & Sakelar Hapus EXIF di Media Lab:** Tiga tombol *Liquid Glass Pill* cepat (**Kecil 40%**, **Seimbang 70%**, **Tajam 85%**) di atas slider kualitas Compressor beserta sakelar **Strip EXIF Metadata** (aktif secara default) untuk menghapus lokasi GPS & metadata kamera.
- **Audit Konsistensi *Liquid Glass* Polos & *Haptic Feedback*:** Penyeragaman permukaan kaca transparan polos (`alpha = 0.06f` Dark / `0.70f` Light, border tipis `1.dp` monokromatik tanpa gradasi mencolok) pada kartu, dialog rename, dropdown AI model, dan modal sheet, ditambah `LocalHapticFeedback` ringan saat berpindah halaman via swipe/navbar maupun saat proses kompresi/PDF selesai.

## Highlights in v1.4.3 ("PDF Rename Dialog, Swipe Navigation, Multi-Ratio Collage & Modern Device Mockups")
- **Opsi Rename File PDF Sebelum Simpan (PDF Suite):** Seluruh pemroses PDF (Merge, Split, Compress, Images to PDF, Document Scanner ke PDF, Word to PDF, Rotate & Delete, Page Numbers, Watermark, Protect, dan Unlock) kini menampilkan **Liquid Glass Rename Dialog** pre-terisi rapi (mis. `DocPix_Merged_20261123`) beserta penambahan otomatis `.pdf` sebelum disimpan ke `Documents/DocPix`.
- **Navigasi Swipe / Slide Antar Menu (`HorizontalPager`):** Pindah mulus antar **Media Lab**, **PDF Suite**, **AI Studio**, dan **Settings** dengan geser kiri/kanan, sinkronisasi 1:1 pada *sliding pill* indikator dock bawah, serta proteksi **Anti-Bentrok Gesture** agar seret slider kualitas/radius dan strip horizontal tidak memicu perpindahan tab utama secara tidak sengaja.
- **Kolase / Grid Foto Multi-Rasio & Mode Fit/Fill:** Dukungan penuh **Square (`1:1`)**, **Portrait (`4:5` & `9:16`)**, dan **Landscape (`16:9` & `4:3`)** lewat *Liquid Glass Pill Selector*, plus opsi **Fill (Penuh)** vs **Fit (Utuh)** tanpa pemotongan paksa, kontrol *Grid Spacing* dan *Corner Radius*.
- **Peningkatan Device Mockup Studio:** Empat pilihan frame realistis (**Smartphone Punch-Hole**, **Frameless Glass**, **Browser Window**, dan **Tablet**), latar belakang polos estetik (**Obsidian Dark**, **Pure White**, **Soft Pastel Pink `#FFD1DC`**, **Slate Gray**, serta **Blurred Photo** yang mengambil warna dominan foto secara otomatis), pantulan kaca tipis, slider padding kanvas, dan rasio ekspor `1:1`, `4:5`, `9:16`, serta `16:9`.

## Highlights in v1.4.2 ("DocPix Rebrand, Document Scanner, Auto-Update & Monochrome Liquid Glass")
- **Document Scanner Offline (ML Kit Document Scanner API):** Tambahan fitur **Scan Document** di **PDF Suite** (beserta pintasan langsung di **Media Lab**) dengan deteksi tepi kertas otomatis, auto-crop perspektif, penghapus bayangan, filter dokumen tajam, dukungan multi-halaman & impor galeri, serta ekspor langsung sebagai **PDF (`Documents/DocPix`)** atau **Gambar JPG (`Pictures/DocPix`)**.
- **Complete Rebrand to DocPix & `DocPix.apk`:** Rebranding menyeluruh nama aplikasi, judul header layar, direktori penyimpanan (`Documents/DocPix` & `Pictures/DocPix`), ikon aplikasi resmi `logo_docpix.png` (adaptif + mipmap penuh di `#0E1116`), serta aset rilis **`DocPix.apk`**.
- **In-App Auto-Update Checker (`UpdateChecker`):** Pengecekan versi otomatis saat aplikasi dibuka (plus tombol manual **"Cek Pembaruan"** di Settings) melalui GitHub Releases API (`rtbrnjn/DocPix` dengan fallback otomatis ke `rtbrnjn/NexaKit`), lengkap dengan **Liquid Glass Update Dialog** berisi catatan rilis dan unduh langsung `DocPix.apk`.
- **Monochrome Clean Liquid Glass UI:** Penyempurnaan UI/UX dengan latar belakang solid tenang (`#0B0E13` Dark / `#F4F6F9` Light), ambient mist minimal tanpa gradasi mencolok, serta kartu, dialog, segmented bar, dan floating bottom bar kaca transparan bersih.

## Previous Highlights (v1.4.1)
- **Clean Upload-First Media Lab:** Layar awal Media Lab fokus menampilkan area unggah foto bersih + pintasan scan dokumen tanpa menu bertumpuk — opsi Compressor, Mockup, dan Collage langsung muncul setelah foto dipilih.
- **Dagger Hilt Dependency Injection & Modular Architecture:** Seluruh ViewModel, DataStore, Room DAO, client AI (`AiRouter`), dan koordinasi Share Target diinjeksi via Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`).
- **Optimized On-Device ML Kit OCR:** Re-use `TextRecognizer` dan buffer bitmap adaptif (`1120px`, batas tinggi `2000px`).
- **Bug Report & Suggestion Menu:** Kartu **"Laporkan Bug atau Kirim Saran"** di Settings mendukung format laporan Markdown otomatis ke GitHub Issues atau salin cepat.
- **Automated Compose UI Tests & Unit Tests:** Suite Compose UI Test dan unit test JUnit terotomasi.

## Highlights in v1.4.0 ("Dual-Engine AI Studio & True Liquid Glass")
- **Dual-Engine AI Studio (Groq LPU Ultra-Fast + Google Gemini):**
  - Mendukung penuh **Groq REST API** (`https://api.groq.com/openai/v1/chat/completions`) dengan SSE streaming real-time:
    - **PDF Summarizer & Chat:** `llama-3.3-70b-versatile` (respons kilat & akurat).
    - **AI Product Copywriter & Vision:** `meta-llama/llama-4-scout-17b-16e-instruct` (otomatis fallback ke `llama-3.2-11b-vision-preview`) dengan kompresi gambar `768px` / `75%` JPEG.
  - **Smart Auto-Routing & Auto-Fallback:** Default otomatis memakai **Groq (Ultra-Fast)** saat Groq API Key tersedia, menampilkan badge dinamis (`Groq LPU · Llama 3.3` / `Gemini`), dan otomatis beralih ke mesin cadangan jika terjadi gangguan (`503`/rate-limit).
- **Dual Key Encrypted Vault & Panduan Interaktif API Key di Settings:**
  - Kolom terpisah untuk **Groq API Key (`gsk_...`)** (verifikasi ping ke `/openai/v1/models`) dan **Google Gemini API Key (`AIza...`)** (`gemini-3.8-flash` / `gemini-3.5-flash-lite`), tersimpan terenkripsi via `EncryptedSharedPreferences`.
  - Kartu **"Cara Mendapatkan API Key Gratis?"** yang membuka panduan langkah Bahasa Indonesia + tombol langsung ke **Groq Console** (`console.groq.com`) dan **Google AI Studio** (`aistudio.google.com/apikey`).
- **Penyempurnaan True Liquid Glass:**
  - `LiquidGlassBackdrop` ambient mesh berpadu kartu transparan (`alpha = 0.06f` Dark / `0.60f` Light), frosted blur nyata, garis refleksi gradasi diagonal `1.dp`, *sliding spring pill*, dan padding aman bawah `120.dp` di semua layar.

## Previous Highlights (v1.3.0)
- **Animated Ambient Mesh Backdrop (`LiquidGlassBackdrop`)** — Pendaran cahaya radial lembut (biru safir, teal zamrud, dan indigo di Dark Mode; biru langit & mint lembut di Light Mode) bergerak perlahan di balik seluruh layar dan membias melalui kartu kaca di atasnya.
- **Layered Translucent Glass Material (`LiquidGlassCard` & `LiquidGlassPill`)** — Kartu kaca berlapis dengan opasitas adaptif (`0.08f` Dark / `0.65f` Light), frosted blur nyata via `Haze`, garis tepi pantulan cahaya gradasi diagonal (`35%` -> `6%`), kilau atas tipis, tata letak lega, serta tombol aksi kapsul kaca.
- **Floating Frosted Top Header, Navbar & Smooth Transitions** — Dock navigasi atas & bawah mengambang dengan efek blur latar nyata, spring sliding pill (`dampingRatio = 0.8f`, `stiffness = 360f`), animasi transisi `fadeIn + scaleIn(0.98f)`, serta padding aman bawah (`118.dp`).
- **Gemini 3.8 Default & Auto-Migration** — Model bawaan diperbarui ke `gemini-3.8-flash` (ditambah `gemini-3.8-flash-lite` dan `gemini-4-hydrogen` + opsi custom model di **Dropdown Selector** Settings), migrasi otomatis dari `gemini-2.5-flash` di DataStore, kompresi foto otomatis (`768px`, `75%` JPEG), dan streaming SSE real-time.
- **Updated Liquid Glass App Icon** — Ikon aplikasi baru beresolusi tinggi dengan prism kaca tembus pandang dan ikon dokumen/media untuk semua densitas launcher Android.

---

## Core Modules

### 1. Media Lab (100% Offline)
- **Batch Image Compressor, ZIP Packager & EXIF Privacy Cleaner** — Multi-select gambar, preset cepat (`40%`, `70%`, `85%`), slider kualitas (`10%–95%`), resolusi maksimum (`Original`, `1080p`, `720p`), format (`WEBP`, `JPEG`), estimasi ukuran real-time, penghapusan tag GPS/EXIF via `ExifInterface`, serta opsi **Simpan sebagai ZIP** untuk kirim massal ke WhatsApp/Telegram.
- **Modern Device Mockup Framer** — Pilihan frame *Smartphone (Punch-Hole)*, *Frameless Glass*, *Browser Window*, dan *Tablet* di kanvas `1:1`, `4:5`, `9:16`, atau `16:9` dengan backdrop *Blurred Photo*, warna solid bersih (*Obsidian Dark*, *Pure White*, *Soft Pastel Pink `#FFD1DC`*, *Slate Gray*), pantulan kaca opsional, shadow, dan watermark.
- **Clean Grid Collage Maker** — Gabungkan 2–4 foto dalam rasio `1:1`, `4:5`, `9:16`, `16:9`, atau `4:3` dengan mode *Fill / Fit (Utuh)*, pengaturan spasi & radius ke `Pictures/DocPix`.

### 2. PDF24-Style Pocket Suite (100% Offline · 14 Tools)
1. **Scan Document** — Pemindai dokumen kamera berbasis ML Kit dengan auto-crop, hapus bayangan, dan ekspor langsung ke **PDF (`Documents/DocPix`)** atau **Gambar JPG (`Pictures/DocPix`)**.
2. **Ekstrak Teks PDF & OCR Offline** — Ekstrak teks dari PDF digital maupun dokumen scan (ML Kit OCR lokal), salin semua teks, atau kirim langsung ke **AI Studio** dengan satu ketukan.
3. **PDF to Word (`.docx`)** — Ekstrak teks dengan `PDFTextStripper` dan kemas menjadi `.docx` standar OOXML via `ZipOutputStream`.
4. **Word (`.docx`) & Text to PDF** — Parsing `word/document.xml` via `ZipInputStream` + `XmlPullParser` (atau Markdown/teks) menjadi PDF A4 via `PdfDocument`.
5. **Images to PDF** — Susun & atur ulang urutan foto menjadi satu dokumen PDF (`Sesuai Ukuran Foto`, `A4 Portrait`, `A4 Landscape`).
6. **PDF to Images** — Render seluruh atau sebagian halaman PDF menjadi JPG/PNG (`100–300 DPI`).
7. **Merge PDFs** — Gabungkan dan atur ulang urutan beberapa file PDF.
8. **Split / Extract Pages** — Pilih halaman lewat thumbnail visual atau rentang (`1-3, 6`).
9. **Compress PDF** — Perkecil ukuran PDF scan/gambar dengan preset `Low`, `Balanced`, atau `High`.
10. **Rotate & Delete Pages** — Putar (`90°`/`180°`/`270°`) atau hapus halaman tertentu.
11. **Add Page Numbers** — Stempel nomor halaman (`Page 1 of N`, `1 / N`, `1`) yang sadar rotasi halaman.
12. **Add Text Watermark** — Watermark teks diagonal transparan dengan pengaturan opasitas & warna.
13. **Protect / Encrypt PDF** — Enkripsi kata sandi 128-bit (`StandardProtectionPolicy`) beserta izin cetak/salin.
14. **Unlock / Decrypt PDF** — Hapus proteksi kata sandi pada PDF milik pengguna.

### 3. AI Studio (Dual-Engine Groq LPU + Gemini)
- **Chat & Tanya PDF** — Chat AI langsung atau lampirkan PDF dengan ekstraksi halaman selektif, **ML Kit Local OCR** untuk scanned PDF + opsi **Vision Mode**, budget karakter (`12K` / `30K` / `80K`), tombol cepat **Tempel / Bersihkan**, rendering **Markdown** (*bold*, *italic*, bullet list, *inline code*), dan streaming SSE real-time.
- **Prompt Generator** — Buat prompt Bahasa Inggris terstruktur + *Negative Prompt* untuk Midjourney, Flux, Imagen/Gemini, dan AI Video lengkap dengan gaya visual, pencahayaan, dan rasio aspek.
- **AI History Vault** — Riwayat Chat, Ringkasan PDF, dan Prompt tersimpan offline di Room Database (`nexakit_ai_vault.db`).
- **Android Share Target** — Kirim gambar/PDF langsung dari WhatsApp, Galeri, atau File Manager ke DocPix.

---

## Build from Source

```bash
./gradlew assembleDebug testDebugUnitTest
./gradlew assembleRelease
```
