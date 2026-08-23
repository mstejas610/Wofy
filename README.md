# WofY (Wallpaper of the Year) 📱⏳

**A lock screen that reminds you time matters.**

WofY is an Android-native lock-screen wallpaper app inspired by the Life Calendar concept. It turns time into a quiet, visual reminder — a grid that shows where you are, how much has passed, and how much is left.

Unlike existing solutions that hide basic functionality behind subscriptions, WofY is built to be lightweight, transparent, and efficient, while still becoming a paid product users genuinely want.

<p align="center">
  <a href="https://github.com/mstejas610/WofY/actions/workflows/ci.yml">
    <img src="https://github.com/mstejas610/WofY/actions/workflows/ci.yml/badge.svg?branch=dev" alt="CI status" />
  </a>
  <img src="https://img.shields.io/badge/tests-17%20simulations-brightgreen" alt="Tests" />
</p>

---

## ✨ What WofY Does

- Displays a time-based grid wallpaper on the lock screen
- **Three grid styles:**
  - 🕐 **Weeks of Life** — 52 columns × life-expectancy rows (~80 years of life in weeks)
  - 📅 **Days of Year** — 20-column grid of the current year (leap-year aware)
  - 🔢 **Weeks of Year** — compact 13×4 year-progress grid
- **Six built-in color themes:** Default Dark, OLED Pure, Warm Sepia, Cool Blue, Forest Green, Sunset Orange
- Optional text overlays: days lived, days remaining, percentage complete (6 position options)
- Highlights the current day clearly
- Updates automatically with minimal background work
- Works fully offline after setup
- Requires no unnecessary permissions

---

## 🎯 The Problem

Most lock-screen wallpaper apps today:

- Charge subscriptions for basic updates
- Rely on constant background services
- Use bloated frameworks for static visuals
- Add ads, trackers, or analytics

**Time is personal.**  
**Seeing it shouldn't come with friction.**

---

## 🚀 Why WofY Is Different

- **Android-native** (not a web wrapper)
- **No subscriptions** for basic functionality
- **No ads, trackers, or analytics SDKs**
- **No always-running background services**
- **One render per update** — then exit

---

## 🧠 Design Philosophy

- Minimalism over noise
- Static wallpapers, not live surfaces
- Local-first generation
- Battery and memory efficiency first
- Honest monetization — pay for value, not access

> The lock screen is glanced at dozens of times a day.  
> WofY respects that attention.

---

## ⚙️ How It Works

1. User configures their birth date and display preferences (grid style, theme, text overlay).
2. Configuration is persisted in Jetpack DataStore (with automatic migration from legacy SharedPreferences).
3. Time data is computed locally by `TimeCalculator` — a pure Kotlin class with zero Android dependencies.
4. A single bitmap is rendered using Android's Canvas API.
5. WorkManager schedules minimal updates (daily).
6. The lock-screen wallpaper is updated.
7. The process exits — no background services remain.

---

## 🧪 Testing

WofY keeps all date/grid math in pure Kotlin so it can be simulated without an emulator:

```bash
# Run the JVM unit test suite
./gradlew :app:testDebugUnitTest
```

`TimeCalculatorSimulationTest` runs 17 simulation scenarios: leap-year birthdays, future birth dates, past-life-expectancy clamping, week-53 folding, century leap rules, and a full-life monotonic sweep (~29,200 simulated days).

---

## 🌿 Git Workflow

- `main` — stable baseline
- `dev` — integration branch; feature branches merge here first
- `feature/*` — one branch per feature
- `test/*` — test & simulation branches

---

## 🛠️ Tech Stack (Efficiency-First)

- **Language:** Kotlin
- **Rendering:** Android Canvas + Bitmap
- **Background Tasks:** WorkManager (constraint-aware)
- **Storage:** DataStore + file cache
- **Networking:** OkHttp (optional, minimal use)
- **Architecture:** Task-oriented modules

**No Compose.**  
**No WebView.**  
**No database.**

---

## 🔋 Performance Principles

- One bitmap render per update
- No observers or long-running flows
- No polling APIs
- Minimal wakeups
- Fully Doze-friendly
- Predictable memory usage

---

## 🚫 Non-Goals

- Live wallpapers
- Animations or effects
- Ads or analytics
- Social features
- Always-on background processes
- Excessive permissions

---

## 🗺️ Roadmap

**Recently shipped ✅**
- Multiple grid styles (weeks of life / days of year / weeks of year)
- Six custom color themes (incl. OLED-friendly mode)
- Optional text overlays (days left, days remaining, percentage) with position control
- DataStore-backed config with legacy migration
- Pure-Kotlin `TimeCalculator` + 17-test simulation suite

**Coming next 🚧**
- In-app theme & style picker UI
- Premium aesthetic packs
- One-time purchase or simple premium tier
- Home-screen wallpaper toggle wiring (`WofyConfig.setHomeScreen`)

---

## 💰 Monetization Philosophy

**Core functionality remains free and fully usable.**

Users pay for:
- Advanced customization
- Premium designs
- Additional visualization styles

**No ads.**  
**No dark patterns.**  
**No forced subscriptions.**

---

## 📸 Preview

Initial lock-screen designs and grid styles will be added as the UI stabilizes.

---

## 🤝 Contributing

WofY is under active development.  
Feedback, ideas, and contributions are welcome.

---

## 📄 License

MIT License (subject to change before public release)

---

## 👤 Author

Built by Tejas  
Android • Product • Systems Thinking

---

## 🧭 Vision

**Making time visible — quietly, honestly, and efficiently.**
