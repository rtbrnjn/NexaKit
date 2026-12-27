#!/usr/bin/env python3
"""Generates the DocPix F-Droid GitHub Pages landing page & scannable QR code."""

from __future__ import annotations

import html
import json
import os
import shutil
from pathlib import Path

import qrcode

REPO_BASE_URL = "https://rtbrnjn.github.io/NexaKit/fdroid/repo"
GITHUB_REPO_URL = "https://github.com/rtbrnjn/NexaKit"
APP_ID = "com.mediaforge.studio"


def format_fingerprint_spaced(fp: str) -> str:
    clean = fp.replace(":", "").replace(" ", "").upper()
    return " ".join(clean[i : i + 4] for i in range(0, len(clean), 4))


def read_latest_package_meta(repo_dir: Path) -> dict:
    info = {
        "versionName": os.environ.get("LATEST_VERSION_NAME", "1.6.4"),
        "versionCode": os.environ.get("LATEST_VERSION_CODE", "22"),
        "apkFile": "",
        "sizeMB": "",
        "sha256": "",
        "minSdk": "26",
        "targetSdk": "36",
    }
    idx_v2 = repo_dir / "index-v2.json"
    if idx_v2.exists():
        data = json.loads(idx_v2.read_text(encoding="utf-8"))
        pkg = data.get("packages", {}).get(APP_ID, {})
        versions = pkg.get("versions", {})
        if versions:
            best = max(
                versions.values(),
                key=lambda v: int(v.get("manifest", {}).get("versionCode", 0)),
            )
            manifest = best.get("manifest", {})
            file_meta = best.get("file", {})
            info["versionName"] = str(manifest.get("versionName", info["versionName"]))
            info["versionCode"] = str(manifest.get("versionCode", info["versionCode"]))
            uses_sdk = manifest.get("usesSdk", {})
            if uses_sdk.get("minSdkVersion"):
                info["minSdk"] = str(uses_sdk["minSdkVersion"])
            if uses_sdk.get("targetSdkVersion"):
                info["targetSdk"] = str(uses_sdk["targetSdkVersion"])
            raw_name = str(file_meta.get("name", "")).lstrip("/")
            info["apkFile"] = raw_name
            size_bytes = int(file_meta.get("size", 0) or 0)
            if size_bytes > 0:
                info["sizeMB"] = f"{size_bytes / (1024 * 1024):.2f} MB"
            info["sha256"] = str(file_meta.get("sha256", ""))
    return info


def main() -> None:
    root = Path(__file__).resolve().parent.parent
    repo_dir = root / "fdroid" / "repo"
    public_dir = root / "public"
    public_fdroid_repo = public_dir / "fdroid" / "repo"

    if public_dir.exists():
        shutil.rmtree(public_dir)
    public_fdroid_repo.parent.mkdir(parents=True, exist_ok=True)
    shutil.copytree(repo_dir, public_fdroid_repo)

    # Copy DocPix icon for landing page
    icon_src = root / "fdroid" / "repo-icon.png"
    if icon_src.exists():
        shutil.copy2(icon_src, public_dir / "icon.png")

    # Disable Jekyll processing on GitHub Pages
    (public_dir / ".nojekyll").write_text("", encoding="utf-8")

    fingerprint = os.environ["FDROID_REPO_FINGERPRINT"].replace(":", "").replace(" ", "").upper()
    spaced_fp = format_fingerprint_spaced(fingerprint)
    repo_add_https = f"{REPO_BASE_URL}?fingerprint={fingerprint}"
    repo_add_scheme = repo_add_https.replace("https://", "fdroidrepos://", 1)

    # Generate high-contrast scannable QR code PNG
    qr = qrcode.QRCode(
        version=None,
        error_correction=qrcode.constants.ERROR_CORRECT_M,
        box_size=8,
        border=3,
    )
    qr.add_data(repo_add_https)
    qr.make(fit=True)
    img = qr.make_image(fill_color="#070B14", back_color="#FFFFFF")
    img.save(public_dir / "fdroid-qr.png")

    meta = read_latest_package_meta(repo_dir)
    apk_href = f"fdroid/repo/{meta['apkFile']}" if meta["apkFile"] else f"{GITHUB_REPO_URL}/releases/latest"
    size_chip = f" · {meta['sizeMB']}" if meta["sizeMB"] else ""

    page_html = f"""<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>DocPix — Official F-Droid Repository</title>
  <meta name="description" content="Tambahkan DocPix ke aplikasi F-Droid, Droid-ify, atau Neo Store untuk pembaruan otomatis 19 alat PDF offline, Scanner Dokumen, Media Lab Pro & AI Studio." />
  <link rel="icon" type="image/png" href="icon.png" />
  <style>
    :root {{
      --bg: #070B14;
      --card: rgba(255, 255, 255, 0.06);
      --card-border: rgba(255, 255, 255, 0.18);
      --text: #F8FAFC;
      --muted: #CBD5E1;
      --dim: #94A3B8;
      --cyan: #38BDF8;
      --blue: #2563EB;
      --emerald: #34D399;
    }}
    * {{ box-sizing: border-box; margin: 0; padding: 0; }}
    body {{
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Inter, sans-serif;
      background:
        radial-gradient(circle at 15% 12%, rgba(6, 182, 212, 0.28), transparent 46%),
        radial-gradient(circle at 86% 16%, rgba(37, 99, 235, 0.34), transparent 48%),
        radial-gradient(circle at 52% 84%, rgba(124, 58, 237, 0.24), transparent 52%),
        var(--bg);
      color: var(--text);
      min-height: 100vh;
      line-height: 1.55;
      padding: 28px 16px 56px;
    }}
    .wrap {{
      max-width: 780px;
      margin: 0 auto;
      display: grid;
      gap: 18px;
    }}
    .glass {{
      background: linear-gradient(180deg, rgba(255,255,255,0.09), rgba(255,255,255,0.03));
      border: 1px solid var(--card-border);
      border-radius: 24px;
      padding: 24px;
      box-shadow: inset 0 1px 0 rgba(255,255,255,0.22);
    }}
    .hero {{
      display: flex;
      gap: 18px;
      align-items: center;
      flex-wrap: wrap;
    }}
    .app-icon {{
      width: 78px;
      height: 78px;
      border-radius: 20px;
      border: 1px solid rgba(255,255,255,0.3);
      flex-shrink: 0;
    }}
    h1 {{
      font-size: 1.75rem;
      letter-spacing: -0.02em;
      line-height: 1.2;
    }}
    .subtitle {{
      color: var(--muted);
      margin-top: 4px;
      font-size: 0.96rem;
    }}
    .badges {{
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-top: 10px;
    }}
    .pill {{
      font-size: 0.78rem;
      font-weight: 600;
      padding: 4px 11px;
      border-radius: 999px;
      background: rgba(255,255,255,0.08);
      border: 1px solid rgba(255,255,255,0.18);
      color: var(--text);
    }}
    .pill.green {{
      color: var(--emerald);
      border-color: rgba(52, 211, 153, 0.35);
      background: rgba(52, 211, 153, 0.12);
    }}
    .grid-2 {{
      display: grid;
      grid-template-columns: 1fr 220px;
      gap: 22px;
      align-items: center;
    }}
    @media (max-width: 640px) {{
      .grid-2 {{ grid-template-columns: 1fr; }}
    }}
    .btn-row {{
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
      margin-top: 14px;
    }}
    .btn {{
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      padding: 12px 18px;
      border-radius: 999px;
      font-weight: 700;
      font-size: 0.92rem;
      text-decoration: none;
      cursor: pointer;
      border: 1px solid rgba(255,255,255,0.28);
      color: #fff;
      background: rgba(255,255,255,0.10);
      transition: transform 0.15s ease, background 0.15s ease;
    }}
    .btn:hover {{ transform: translateY(-1px); background: rgba(255,255,255,0.16); }}
    .btn.primary {{
      background: linear-gradient(135deg, #06B6D4, #2563EB);
      border-color: rgba(255,255,255,0.42);
    }}
    .qr-box {{
      background: #fff;
      padding: 12px;
      border-radius: 20px;
      text-align: center;
      color: #0F172A;
    }}
    .qr-box img {{
      width: 192px;
      height: 192px;
      display: block;
      margin: 0 auto;
    }}
    .qr-box span {{
      display: block;
      margin-top: 6px;
      font-size: 0.78rem;
      font-weight: 700;
      color: #334155;
    }}
    .label {{
      font-size: 0.75rem;
      text-transform: uppercase;
      letter-spacing: 0.08em;
      color: var(--dim);
      font-weight: 700;
      margin-bottom: 6px;
    }}
    .code-row {{
      display: flex;
      gap: 8px;
      align-items: center;
      background: rgba(7, 11, 20, 0.55);
      border: 1px solid rgba(255,255,255,0.14);
      border-radius: 14px;
      padding: 10px 12px;
      margin-bottom: 12px;
    }}
    code {{
      font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
      font-size: 0.82rem;
      color: var(--cyan);
      word-break: break-all;
      flex: 1;
    }}
    .copy-btn {{
      background: rgba(255,255,255,0.12);
      border: 1px solid rgba(255,255,255,0.22);
      color: #fff;
      border-radius: 10px;
      padding: 6px 11px;
      font-size: 0.78rem;
      font-weight: 600;
      cursor: pointer;
      flex-shrink: 0;
    }}
    ol {{
      padding-left: 20px;
      color: var(--muted);
      display: grid;
      gap: 6px;
      font-size: 0.92rem;
    }}
    footer {{
      text-align: center;
      color: var(--dim);
      font-size: 0.82rem;
      margin-top: 6px;
    }}
    footer a {{ color: var(--cyan); text-decoration: none; }}
  </style>
</head>
<body>
  <main class="wrap">
    <section class="glass hero">
      <img src="icon.png" alt="DocPix Icon" class="app-icon" />
      <div style="flex:1; min-width:220px;">
        <h1>DocPix F-Droid Repository</h1>
        <p class="subtitle">Repository F-Droid resmi untuk <strong>DocPix</strong> — 19 alat PDF offline, Scanner Dokumen, Media Lab Pro &amp; AI Studio.</p>
        <div class="badges">
          <span class="pill green">v{html.escape(meta['versionName'])} (Build {html.escape(meta['versionCode'])}){html.escape(size_chip)}</span>
          <span class="pill">Android {html.escape(meta['minSdk'])}+</span>
          <span class="pill">MIT License</span>
          <span class="pill">Index V2 Signed</span>
        </div>
      </div>
    </section>

    <section class="glass grid-2">
      <div>
        <div class="label">Tambah Cepat ke F-Droid / Droid-ify / Neo Store</div>
        <p class="subtitle" style="margin-bottom:12px;">
          Ketuk tombol di bawah dari HP Android Anda (atau pindai kode QR) untuk menambahkan repository DocPix beserta kunci verifikasi SHA-256 secara otomatis.
        </p>
        <div class="btn-row">
          <a class="btn primary" href="{html.escape(repo_add_scheme)}">+ Tambah ke F-Droid</a>
          <a class="btn" href="{html.escape(apk_href)}">Unduh APK Langsung</a>
          <a class="btn" href="{html.escape(GITHUB_REPO_URL)}">GitHub Repo</a>
        </div>
      </div>
      <div class="qr-box">
        <img src="fdroid-qr.png" alt="QR Code F-Droid Repository DocPix" />
        <span>Pindai di Aplikasi F-Droid</span>
      </div>
    </section>

    <section class="glass">
      <div class="label">Alamat Repository F-Droid (Salin Manual)</div>
      <div class="code-row">
        <code id="repo-url">{html.escape(REPO_BASE_URL)}</code>
        <button class="copy-btn" onclick="copyText('repo-url', this)">Salin</button>
      </div>

      <div class="label">Sidik Jari Sertifikat (SHA-256 Fingerprint)</div>
      <div class="code-row">
        <code id="repo-fp">{html.escape(spaced_fp)}</code>
        <button class="copy-btn" onclick="copyText('repo-fp', this)">Salin</button>
      </div>

      <div class="label" style="margin-top:16px;">Cara Pasang lewat F-Droid</div>
      <ol>
        <li>Pasang klien <strong>F-Droid</strong>, <strong>Droid-ify</strong>, atau <strong>Neo Store</strong> di HP Android Anda.</li>
        <li>Buka halaman ini di HP lalu ketuk <strong>+ Tambah ke F-Droid</strong> (atau buka menu <em>Repositories → +</em> lalu pindai kode QR di atas).</li>
        <li>Tunggu sinkronisasi selesai, cari <strong>DocPix</strong>, lalu tekan <strong>Install</strong>. Setiap rilis GitHub baru akan otomatis muncul di F-Droid!</li>
      </ol>
    </section>

    <footer>
      Dikelola otomatis oleh GitHub Actions &amp; <code>fdroidserver</code> ·
      <a href="fdroid/repo/index-v2.json">index-v2.json</a> ·
      <a href="{html.escape(GITHUB_REPO_URL)}/releases">Semua Rilis</a>
    </footer>
  </main>

  <script>
    function copyText(id, btn) {{
      const val = document.getElementById(id).textContent.trim();
      navigator.clipboard.writeText(val).then(() => {{
        const orig = btn.textContent;
        btn.textContent = 'Tersalin!';
        setTimeout(() => btn.textContent = orig, 1600);
      }});
    }}
  </script>
</body>
</html>
"""
    (public_dir / "index.html").write_text(page_html, encoding="utf-8")
    print(f"Built DocPix F-Droid Pages site in {public_dir} (version {meta['versionName']} build {meta['versionCode']})")


if __name__ == "__main__":
    main()
