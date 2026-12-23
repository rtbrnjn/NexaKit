---
name: "DocPix — Liquid Glass 2.0"
description: "Editorial Precision Liquid Glass 2.0 design system for DocPix Android utility suite."
---

# Design System: DocPix — Liquid Glass 2.0 (Editorial Precision)

Mobile Android utility suite (`DocPix`) for offline photo processing (Compressor, Mockup, Collage), 14-tool offline PDF Suite (Document Scanner, OCR Text Extract, Convert, Organize, Security), and Dual-Engine AI Studio (Chat & PDF Q&A, Prompt Generator).

## 1. Visual Theme & Atmosphere

**Editorial Precision meets True Clear Liquid Glass.**
DocPix treats everyday document and photo workflows like precision studio instruments — never generic SaaS bloat or muddy opaque dark cards. Translucent glass panes float with crisp `1px` diagonal specular rims over a calm, luminous architectural atmosphere:

- **Dark Mode — Obsidian Aurora Studio**: Deep Midnight Slate base (`#0B111E` to `#090E18`) lit by restrained peripheral aurora blooms (Cobalt `#2563EB`, Cyan `#06B6D4`, Indigo `#6366F1`) and a faint `22px` architectural micro-dot grid so frosted navigation chrome and clear glass cards exhibit real optical depth without compromising text legibility.
- **Light Mode — Daylight Glass Atelier**: Crisp Ice Alabaster base (`#F3F7FC` to `#EBF1F8`) warmed by soft translucent pastel pools (Sky `#60A5FA`, Mint `#34D399`, Periwinkle `#A78BFA`) beneath luminous frosted white glass sheets with pure white top-edge highlights.
- **Density & Restraint**: Airy, structured editorial rhythm. Clear visual separation between *floating frosted chrome* (top header, segmented switcher, bottom liquid dock), *translucent content cards* (subtle clear glass sheen, zero heavy drop shadows), and *tactile action controls* (high-contrast primary pills, tinted glass icon badges, tabular numeric readouts).

## 2. Color Palette & Roles

### Primary Foundation (Dark Mode / Light Mode)
- **Obsidian Canvas (`#0B111E`) / Alabaster Canvas (`#F3F7FC`)**: Root app backdrop beneath ambient mesh lighting.
- **Deep Slate Surface (`#11192B`) / Cloud White Surface (`#FFFFFF`)**: Sheet, modal, and non-blur Android 8–11 fallback base.
- **Clear Glass Fill**: Dark `rgba(255, 255, 255, 0.065)` top to `rgba(255, 255, 255, 0.022)` bottom; Light `rgba(255, 255, 255, 0.72)` top to `rgba(255, 255, 255, 0.44)` bottom.
- **Elevated Glass Inset**: Dark `rgba(255, 255, 255, 0.04)` / Light `rgba(15, 23, 42, 0.035)` for nested list rows, input wells, and stat tiles.
- **Specular Rim Border**: `1px` diagonal gradient — Dark `rgba(255, 255, 255, 0.34)` top-left to `rgba(255, 255, 255, 0.07)` bottom-right; Light `rgba(255, 255, 255, 0.96)` top-left to `rgba(15, 23, 42, 0.10)` bottom-right.

### Accent & Interactive
- **Precision Cyan (`#38BDF8` Dark / `#1D4ED8` Light)**: Primary brand accent, active focus borders, interactive links, sliders, and primary Media/PDF highlights.
- **Studio Emerald (`#34D399` Dark / `#047857` Light)**: Offline privacy readiness, storage savings telemetry, Groq LPU status, and positive completion badges.
- **Editorial Indigo (`#818CF8` Dark / `#4338CA` Light)**: AI Studio Prompt Generator & structured document workflows.
- **Signal Amber (`#FBBF24` Dark / `#B45309` Light)**: API key prompts, offline warnings, PDF security/split cues, and feedback actions.
- **Alert Rose (`#FB7185` Dark / `#BE123C` Light)**: Error states, destructive actions, and stop-streaming controls.

### Typography & Text Hierarchy (All WCAG AA >= 4.5:1 Verified)
- **Ink Primary (`#F8FAFC` Dark / `#0B1324` Light)**: Screen titles, card headlines, primary values, and active nav labels.
- **Ink Secondary (`#CBD5E1` Dark / `#334155` Light)**: Descriptions, supporting metadata, and inactive labels.
- **Ink Muted (`#9FB1C8` Dark / `#475569` Light)**: Timestamps, file paths, subtle hints, and technical labels.

### Functional States
- **Primary CTA Fill**: High-contrast editorial inversion — Dark `#F8FAFC` fill with `#090E18` ink (or Precision Cyan tint for contextual hero actions); Light `#0F172A` fill with `#FFFFFF` ink.
- **Status Pills**: Tinted translucent capsule (`14%` accent fill + `38%` accent hairline border + `6px` crisp status indicator dot).

```yaml
colors:
  light:
    canvas: "#F3F7FC"
    surface: "#FFFFFF"
    surface-container: "#EBF1F8"
    on-surface: "#0B1324"
    on-surface-variant: "#334155"
    on-surface-muted: "#475569"
    primary: "#1D4ED8"
    on-primary: "#FFFFFF"
    secondary: "#047857"
    on-secondary: "#FFFFFF"
    tertiary: "#4338CA"
    on-tertiary: "#FFFFFF"
    warning: "#B45309"
    on-warning: "#FFFFFF"
    error: "#BE123C"
    on-error: "#FFFFFF"
    cta: "#0F172A"
    on-cta: "#FFFFFF"
    outline: "#CBD5E1"
  dark:
    canvas: "#0B111E"
    surface: "#11192B"
    surface-container: "#162036"
    on-surface: "#F8FAFC"
    on-surface-variant: "#CBD5E1"
    on-surface-muted: "#9FB1C8"
    primary: "#38BDF8"
    on-primary: "#090E18"
    secondary: "#34D399"
    on-secondary: "#090E18"
    tertiary: "#818CF8"
    on-tertiary: "#090E18"
    warning: "#FBBF24"
    on-warning: "#090E18"
    error: "#FB7185"
    on-error: "#090E18"
    cta: "#F8FAFC"
    on-cta: "#090E18"
    outline: "#334155"
```

## 3. Typography Rules

- **Primary Sans (`Plus Jakarta Sans` / Android System Sans with refined weights)**:
  - **Screen Header Title**: `20px / 24px`, Weight `700`, Tracking `-0.025em` (brand prefix `DocPix` muted/accented + section title crisp).
  - **Hero Display Title**: `22px / 28px`, Weight `700`, Tracking `-0.03em`.
  - **Card Title**: `15.5px / 21px`, Weight `600`, Tracking `-0.01em`.
  - **Body Copy**: `14px / 20px`, Weight `400`, crisp line rhythm.
  - **Caption / Metadata**: `12px / 17px`, Weight `400–500`.
  - **Section Eyebrow**: `11px / 14px`, Weight `700`, Uppercase, Tracking `+0.08em`.
- **Numeric / Technical Readouts (`JetBrains Mono` / Tabular Figures `tnum`)**:
  - Used for compression percentages (`70%`), byte savings (`142.8 MB`), page counts (`12p`), timestamps, API key prefixes (`gsk_`, `AIza`), and inline Markdown code pills.

```yaml
typography:
  headline-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.03em
  headline-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: -0.025em
  title-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 15.5px
    fontWeight: 600
    lineHeight: 21px
    letterSpacing: -0.01em
  title-sm:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 19px
    letterSpacing: -0.01em
  body-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0em
  body-sm:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 17px
    letterSpacing: 0em
  label-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0em
  label-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.01em
  label-sm:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 12px
    fontWeight: 700
    lineHeight: 14px
    letterSpacing: 0.08em
  mono-lg:
    fontFamily: "JetBrains Mono"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.02em
    fontFeature: "tnum"
  mono-sm:
    fontFamily: "JetBrains Mono"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0em
    fontFeature: "tnum"
```

## 4. Component Stylings

- **Floating Top Header (`LiquidGlassTopHeader`)**: `24px` radius frosted glass bar (`14px` backdrop blur on API 31+, clean translucent sheet fallback on API 26–30), `16px` horizontal / `12px` vertical padding, compact status pill on the right, hairline specular rim.
- **Floating Bottom Dock (`LiquidGlassBottomBar`)**: `28px` radius floating frosted glass capsule (`16px` side margin, `12px` bottom inset), `56px` inner track height, hosting 4 equal tabs (**Media Lab**, **PDF Suite**, **AI Studio**, **Settings**) with a spring-animated liquid glass active pill (`22px` radius) that stretches subtly during horizontal swipes and lifts the active icon/label.
- **Clear Glass Cards (`LiquidGlassCard`)**: `22px`–`24px` radius translucent glass pane with diagonal `1px` specular rim, optional subtle top-left accent glaze (`6%` radial/linear wash when accented), generous `16px`–`20px` padding, and tactile `0.982x` spring press feedback on clickable cards.
- **Segmented Pill Switcher (`GlassSegmentedBar`)**: `24px` outer track with `4px` inset and a crisp elevated sliding capsule (`20px` radius) for 2–3 sub-modes (e.g., `Chat & Tanya PDF` | `Prompt Generator`).
- **Tactile Buttons (`LiquidGlassPill`)**: `50px` default height (`40px` compact), pill radius (`9999px`), primary inverted high-contrast fill with crisp subtle rim; secondary tinted translucent glass fill (`rgba(255,255,255,0.09)` dark / `rgba(15,23,42,0.06)` light) clearly distinct from passive cards.
- **Icon Badges**: `42px`–`46px` squircle (`14px` radius) with `14%` accent fill + `28%` accent `1px` inner border so every tool tile reads like an engraved glass instrument.
- **Recent Creations Card**: Compact glass module displaying up to 5 recent exports in inset `14px` rows with thumbnail/file-type squircle, tabular file size + timestamp, and 3 quick icon actions (Open, Share, Remove).
- **Inputs & Chat Composer**: `18px` radius glass input well with clear focus ring (`Precision Cyan`), subtle inset background, quick `Tempel` / `Bersihkan` pill strip, and inline `Lampirkan PDF` + circular Send action.

```yaml
rounded:
  sm: 8px
  DEFAULT: 14px
  md: 18px
  lg: 22px
  xl: 24px
  2xl: 28px
  full: 9999px
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  pill-slide:
    duration: 280ms
    delay: 0ms
    timingFunction: cubic-bezier(0.22, 1, 0.36, 1)
```

## 5. Layout Principles

- **Mobile-First Viewport**: `390x884px` standard portrait mobile canvas (`16px` horizontal outer margins, `12px`–`14px` card gap, `8px` base spatial grid).
- **Floating Chrome Safe Zones**: Scrollable content flows seamlessly behind the floating top header and floating bottom dock (`112px`–`124px` bottom inset when keyboard is hidden; collapses cleanly above IME keyboard when typing in AI Studio).
- **Editorial Grouping (PDF Suite & Settings)**: Instead of an undifferentiated wall of cards, group PDF tools into clear scannable sections (**Featured Quick Actions** hero strip for Scan Document & Extract PDF Text, followed by **Convert**, **Organize & Optimize**, and **Annotate & Security** 2-column compact tool tiles). Group Settings into crisp sections (**Appearance**, **AI Engine Vault**, **Export & Storage Telemetry**, **History & About**).
- **Touch Target Ergonomics**: Every interactive button, chip, and icon target maintains `>= 40–48dp` comfortable hit area with clear horizontal spacing (`8px`–`12px`).

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 20px
  section: 24px
  page-margin: 16px
  dock-clearance: 112px
```

## 6. Design System Notes for Stitch Generation

- **Atmosphere keywords**: Editorial Precision Liquid Glass 2.0, translucent clear glass panes with diagonal white specular rim borders, Obsidian Aurora dark mode (`#0B111E` with Cobalt `#2563EB` / Cyan `#06B6D4` / Indigo `#6366F1` ambient glow + `22px` micro-dot grid), crisp floating frosted top bar and 4-tab floating liquid pill bottom dock (`Media Lab`, `PDF Suite`, `AI Studio`, `Settings`).
- **Component prompts**:
  - **Media Lab (Mobile 390x884)**: Upload-first precision hero glass card with circular Cyan glass icon badge, crisp bold headline `"Unggah Foto untuk Memulai"`, primary high-contrast pill CTA `"Pilih Foto dari Galeri"`, compact trust metric pills (`100% Offline`, `EXIF Safe`, `Batch ZIP`), sleek `"Scan Dokumen (Kamera)"` quick action row card, and compact `"Recent Creations"` glass module with inset file rows.
  - **PDF Suite (Mobile 390x884)**: Featured 2-up spotlight cards for `"Scan Document"` & `"Ekstrak Teks PDF"`, followed by neatly categorized 2-column translucent glass tool grid (`Convert`, `Organize & Optimize`, `Annotate & Security`) with engraved squircle accent icon badges, plus `"Recent Creations"` footer module.
  - **AI Studio (Mobile 390x884)**: Floating header with `AI Vault` bookmarks icon & `Groq LPU` emerald status pill, crisp 2-tab sliding glass segmented bar (`Chat & Tanya PDF` | `Prompt Generator`), structured Markdown AI response bubble with bold/bullet/code-pill typography, and pinned compact chat composer with inline PDF attach icon, `Tempel` / `Bersihkan` chips, and circular Send button above the dock.
  - **Settings (Mobile 390x884)**: Sliding 3-way Liquid Glass Theme selector (`System` | `Light` | `Dark`), compact storage-saved emerald telemetry hero tile (`142.8 MB Saved`), clean Dual-Engine AI Vault card (`Groq` + `Gemini`) with masked key fields and verified check badges, and refined About DocPix card featuring the adaptive monochrome `DP` app icon and In-App Update button.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
