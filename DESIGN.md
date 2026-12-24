---
name: "DocPix — Crystal Clear Liquid Glass (Zero Blur · iOS 26 Style)"
description: "100% colorless transparent crystal Liquid Glass design system where ONLY the ambient background carries color, featuring a bright transparent iPhone-style scrubbable Liquid Glass bottom navbar with instant haptics and centered-icon PDF Suite."
---

# Design System: DocPix — Crystal Clear Liquid Glass (Zero Blur · iOS 26 Style)

Mobile Android utility suite (`DocPix`) for offline photo processing (Media Lab), 14-tool offline PDF Suite, Dual-Engine AI Studio (Chat & Tanya PDF + Prompt Generator), and Settings.

## 1. Visual Theme & Atmosphere

**Color Lives ONLY in the Background — Every Glass Layer is 100% Colorless Transparent Crystal.**
Just like Apple iOS 26 Clear Liquid Glass:
- **Zero Blur (`0px` backdrop-filter), Zero Colored Glass Fills, Zero Dark/Black Opaque Pills:** Every glass surface is 100% optically clear (`backdrop-filter: none`, zero frosted/milky blur) with razor-sharp specular highlights and crisp glass rims so the colorful aurora background and micro-dot grid shine completely unblurred right through every header, card, button, and navbar. Every floating header (`DocPix · Media Lab`, `DocPix · PDF Suite`, `DocPix · AI Studio`, `DocPix · Settings`), every card, every button, every chip, every icon medallion, every chat bubble, every segmented tab, and the floating bottom navbar MUST use **pure neutral colorless white-refraction glass (`rgba(255, 255, 255, ...)` ONLY)** — NEVER blue/cyan/emerald/purple tinted card fills, NEVER opaque dark-navy backgrounds, and **NEVER a blackened active tab pill**.
- **Color Comes Exclusively from the Ambient Backdrop:**
  - **Dark Mode — Vivid Aurora Backdrop**: Deep cosmos `#070B14` illuminated by rich, luminous multi-point aurora light orbs (Cyan `#06B6D4`, Royal Blue `#2563EB`, Emerald `#10B981`, Violet `#7C3AED`, Magenta-Indigo `#6366F1`) plus faint `22px` architectural micro-dots. Because every glass element above it is colorless clear glass, the vibrant background colors naturally refract and shine right through the headers, cards, buttons, and bottom navbar.
  - **Light Mode — Vivid Daylight Pastel Backdrop**: Luminous ice base `#EAF2FB` lit by vibrant translucent pastel aurora pools (Sky `#38BDF8`, Mint `#34D399`, Lavender `#A78BFA`, Soft Rose-Periwinkle `#818CF8`) visibly shining through pure colorless crystal-white glass panels.
- **iPhone iOS 26 Bright Transparent Active Lens (NEVER Blackened!)**:
  - When a tab is selected in the floating bottom navbar or segmented switcher, the active indicator is NEVER dark or black. It is a **brighter, higher-sheen transparent crystal glass droplet lens** (`rgba(255,255,255,0.26 -> 0.12 -> 0.18)` Dark; `rgba(255,255,255,0.82 -> 0.46 -> 0.62)` Light) with a crisp white top specular reflection crescent and subtle glass brightness lift (`0px blur crystal-clear glass specular rim`) so the colorful background still shines right through it while unmistakably showing which tab is active.
- **iPhone-Style Scrubbable Bottom Navbar & Instant Haptic Feedback (Android Implementation Contract)**:
  - The floating bottom dock supports both **instant tap** AND **direct horizontal finger drag/scrubbing directly across the bottom navbar** (just like iPhone iOS 26 Tab Bar): dragging left/right across the dock dynamically lifts, stretches, and slides the translucent Liquid Glass lens under your finger 1:1 while syncing `HorizontalPager` smoothly.
  - **Zero-Delay Instant Haptics**: Haptic ticks (`HapticFeedbackType.TextHandleMove` / `EFFECT_TICK`) fire **immediately on tap down / the exact millisecond a finger drag crosses into a new tab boundary** — never deferred until `pagerState.settledPage` finishes animating.

## 2. Color Palette & Pure Colorless Glass Tokens

### Ambient Background ONLY (Carries All Color)
- **Dark Aurora Canvas**: Base `#070B14` with vibrant radial blooms: Cyan `rgba(6, 182, 212, 0.36)`, Royal Blue `rgba(37, 99, 235, 0.38)`, Violet `rgba(124, 58, 237, 0.30)`, Emerald `rgba(16, 185, 129, 0.28)`, plus `rgba(255, 255, 255, 0.045)` `22px` micro-dots.
- **Light Aurora Canvas**: Base `#EAF2FB` with vibrant pastel radial blooms: Sky `rgba(56, 189, 248, 0.36)`, Mint `rgba(52, 211, 153, 0.30)`, Lavender `rgba(167, 139, 250, 0.32)`, plus `rgba(15, 23, 42, 0.045)` `22px` micro-dots.

### Pure Colorless Glass Surfaces (Zero Colored Fills, Zero Black Fills!)
- **Floating Transparent Chrome (Top Header, Floating Bottom Navbar, Composer Bar)**:
  - Dark: `linear-gradient(180deg, rgba(255, 255, 255, 0.12) 0%, rgba(255, 255, 255, 0.03) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.25)` + `inset 0 1.5px 0 rgba(255, 255, 255, 0.48), inset 0 -1px 0 rgba(255, 255, 255, 0.08)`.
  - Light: `linear-gradient(180deg, rgba(255, 255, 255, 0.50) 0%, rgba(255, 255, 255, 0.20) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.86)` + `inset 0 1.5px 0 rgba(255, 255, 255, 0.98), 0 10px 28px rgba(15, 23, 42, 0.06)`.
- **Active iPhone Liquid Glass Lens Pill (Navbar Active Tab & Segmented Active Tab)**:
  - Dark (BRIGHT TRANSPARENT GLASS — NEVER BLACK!): `linear-gradient(180deg, rgba(255, 255, 255, 0.28) 0%, rgba(255, 255, 255, 0.12) 55%, rgba(255, 255, 255, 0.18) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.56)` + `inset 0 1.5px 1px rgba(255, 255, 255, 0.80), inset 0 -1px 1px rgba(255, 255, 255, 0.22), 0 4px 16px rgba(255, 255, 255, 0.08)`.
  - Light (BRIGHT TRANSPARENT GLASS): `linear-gradient(180deg, rgba(255, 255, 255, 0.84) 0%, rgba(255, 255, 255, 0.46) 58%, rgba(255, 255, 255, 0.64) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.98)` + `inset 0 1.5px 1px rgba(255, 255, 255, 1), 0 4px 14px rgba(15, 23, 42, 0.08)`.
- **Transparent Content Cards & Chat Bubbles**:
  - Dark: `linear-gradient(165deg, rgba(255, 255, 255, 0.09) 0%, rgba(255, 255, 255, 0.022) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.22)` + `inset 1px 1px 0 rgba(255, 255, 255, 0.34), inset -1px -1px 0 rgba(255, 255, 255, 0.06)`.
  - Light: `linear-gradient(165deg, rgba(255, 255, 255, 0.50) 0%, rgba(255, 255, 255, 0.20) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.84)` + `inset 1px 1px 0 rgba(255, 255, 255, 0.98)`.
- **Pure Colorless Liquid Glass Buttons**:
  - **Primary Glass Pill** (`Pilih Foto dari Galeri`, `Cek Pembaruan`, `Send`): Dark `linear-gradient(180deg, rgba(255, 255, 255, 0.26) 0%, rgba(255, 255, 255, 0.11) 55%, rgba(255, 255, 255, 0.16) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.56)` + `inset 0 1.5px 1px rgba(255, 255, 255, 0.78)` + crisp `#FFFFFF` bold text; Light `linear-gradient(180deg, rgba(255, 255, 255, 0.80) 0%, rgba(255, 255, 255, 0.44) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.98)` + crisp `#0B1324` bold text.
  - **Secondary Glass Pill & Status Pills** (`Offline`, `Groq LPU`, `Tempel`, `Bersihkan`, `Clear`, `Kamera`, `OCR Offline`): Pure colorless glass `Dark: rgba(255, 255, 255, 0.11 -> 0.03)` / `Light: rgba(255, 255, 255, 0.52 -> 0.24)` with `1px` crisp white specular rim — NO colored pill fill! Only a tiny `6px` dot uses minimal neutral/status indication.
- **Pure Colorless Glass Orb Icon Medallions (Centered PDF Tools & Hero)**:
  - Dark: `radial-gradient(circle at 35% 18%, rgba(255, 255, 255, 0.32) 0%, rgba(255, 255, 255, 0.11) 55%, rgba(255, 255, 255, 0.03) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.40)` + `inset 0 1.5px 1px rgba(255, 255, 255, 0.72)` + crisp `#FFFFFF` icon.
  - Light: `radial-gradient(circle at 35% 18%, rgba(255, 255, 255, 0.92) 0%, rgba(255, 255, 255, 0.48) 60%, rgba(255, 255, 255, 0.24) 100%)` + `border: 1px solid rgba(255, 255, 255, 0.96)` + crisp `#0B1324` icon.

### Typography Ink Hierarchy (Neutral Monochrome Ink Over Clear Glass — WCAG AA >= 4.5:1)
- **Dark Mode Ink**: Primary `#FFFFFF`, Secondary `rgba(255, 255, 255, 0.84)`, Muted `rgba(255, 255, 255, 0.68)`.
- **Light Mode Ink**: Primary `#0B1324`, Secondary `#283548`, Muted `#475569`.
- **Tiny Semantic Dots Only**: `6px` status dot (`#34D399` online/offline-ready in Dark, `#047857` in Light) — keeping all glass panels, icons, cards, and buttons 100% pure colorless crystal glass.

```yaml
colors:
  light:
    canvas: "#EAF2FB"
    surface: "#FFFFFF"
    surface-container: "#E2ECF7"
    on-surface: "#0B1324"
    on-surface-variant: "#283548"
    on-surface-muted: "#475569"
    primary: "#0B1324"
    on-primary: "#FFFFFF"
    secondary: "#047857"
    on-secondary: "#FFFFFF"
    outline: "#CBD5E1"
  dark:
    canvas: "#070B14"
    surface: "#0E1525"
    surface-container: "#141E33"
    on-surface: "#FFFFFF"
    on-surface-variant: "#DCE6F2"
    on-surface-muted: "#B4C3D6"
    primary: "#FFFFFF"
    on-primary: "#070B14"
    secondary: "#34D399"
    on-secondary: "#070B14"
    outline: "#334155"
```

## 3. Typography Rules

- **Primary Sans (`Plus Jakarta Sans`)**:
  - **Screen Header Title**: `19px / 23px`, Weight `700`, Tracking `-0.025em` (`DocPix` crisp bold + `· Media Lab` / `· PDF Suite` / `· AI Studio` / `· Settings` in pure white Dark / deep ink Light).
  - **Hero Display Title**: `22px / 28px`, Weight `700`, Tracking `-0.03em`.
  - **Centered PDF / Card Title**: `14.5px / 19px`, Weight `600`, Tracking `-0.01em`.
  - **Body Copy**: `13.5px / 19px`, Weight `400`.
  - **Section Eyebrow**: `12px / 15px`, Weight `700`, Uppercase, Tracking `+0.08em`.
- **Tabular Monospace (`JetBrains Mono`, `font-variant-numeric: tabular-nums`)**: File sizes, storage saved (`142.8 MB`), page counts (`12p`), timestamps, API key masks, inline code pills.

## 4. Component Stylings

- **Floating Top Header**: `26px` radius colorless crystal glass bar, glossy top highlight, crisp monochrome title (`DocPix · Media Lab`, etc.), transparent colorless status pill (`Offline` / `Groq LPU`) with tiny `6px` dot.
- **Floating iOS 26 Scrubbable Bottom Dock**: `32px` radius (`rounded-full`) crystal-clear floating glass capsule (`60px` tall) with 4 tabs (`Media Lab`, `PDF Suite`, `AI Studio`, `Settings`). The active tab sits inside a **bright transparent Liquid Glass droplet lens pill** (NEVER black or darkened!) with luminous white specular highlight rim, slightly lifted crisp icon & bold label; supports direct horizontal finger sliding/scrubbing across tabs with instant zero-delay haptic ticks.
- **Centered PDF Suite Tool Cards**: Every single one of the 14 PDF tools uses `flex-col items-center text-center` layout with a centered circular colorless Liquid Glass orb icon medallion (`54px` featured spotlight, `46px` grid tiles), centered crisp title, and centered concise tagline.
- **Pure Colorless Buttons & Inputs**: Every button (`Pilih Foto dari Galeri`, `Cek Pembaruan`, `Clear`, `Tempel`, `Bersihkan`, `Send`) and input well uses pure transparent white-refraction glass — zero colored boxes, zero solid opaque fills.

## 5. Layout Principles

- **Mobile Viewport**: `390x884px` portrait canvas (`16px` outer margin, `12px` card gutters, `8px` spacing grid, `112px` dock clearance so scrolled glass cards visibly refract behind the transparent bottom dock).
- **PDF Suite Categorized Centered Grid**:
  1. **Featured 2-Up Spotlight** (`Scan Document` + `Kamera` glass pill, `Ekstrak Teks PDF` + `OCR Offline` glass pill) — centered.
  2. **CONVERT · 4** (`PDF to Word`, `Word to PDF`, `Images to PDF`, `PDF to Images`) — centered 2x2 grid.
  3. **ORGANIZE & OPTIMIZE · 4** (`Merge PDFs`, `Split / Extract`, `Compress PDF`, `Rotate & Delete`) — centered 2x2 grid.
  4. **ANNOTATE & SECURITY · 4** (`Page Numbers`, `Text Watermark`, `Protect PDF`, `Unlock PDF`) — centered 2x2 grid.
  5. **Recent Creations** colorless glass footer module.

## 6. Design System Notes for Stitch Generation

- **NON-NEGOTIABLE RULE #1**: ONLY the ambient background has color! ZERO blue/cyan/green/purple/indigo fills on cards, buttons, status pills, chat bubbles, icon medallions, or stat tiles! Every UI surface is 100% colorless transparent `rgba(255,255,255,...)` crystal glass refracting the colorful aurora behind it.
- **NON-NEGOTIABLE RULE #2**: NEVER make the active tab pill in the bottom navbar or segmented bar black or dark navy (`rgba(15,23,42,0.84)` is STRICTLY FORBIDDEN!). The active tab lens MUST be a bright, luminous, transparent crystal glass capsule (`rgba(255,255,255,0.28 -> 0.12 -> 0.18)` with bright white top reflection `rgba(255,255,255,0.80)` and `rgba(255,255,255,0.56)` glass rim) — unmistakably transparent AND unmistakably active like iPhone iOS 26!
- **NON-NEGOTIABLE RULE #3**: Keep all 14 PDF Suite menu cards cleanly centered (`items-center text-center`) with centered circular colorless Liquid Glass orb medallions.
