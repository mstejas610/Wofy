# WofY (Wallpaper of the Year) 📱⏳

**A lock screen that reminds you time matters.**

WofY is an Android-native lock-screen wallpaper app inspired by the Life Calendar concept. It turns time into a quiet, visual reminder — a grid that shows where you are, how much has passed, and how much is left.

Unlike existing solutions that hide basic functionality behind subscriptions, WofY is built to be lightweight, transparent, and efficient, while still becoming a paid product users genuinely want.

---

## ✨ What WofY Does

- Displays a time-based grid wallpaper on the lock screen
- Visualizes progress (days / weeks / year) at a glance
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

1. User configures their start date and display preferences.
2. Time data is generated locally on the device.
3. A single bitmap is rendered using Android's Canvas API.
4. The wallpaper is saved to private app storage.
5. WorkManager schedules minimal updates (daily).
6. The lock-screen wallpaper is updated.
7. The process exits — no background services remain.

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

## 🗺️ Planned Enhancements

- Multiple grid styles (days / weeks / year)
- Custom color themes
- Monochrome / OLED-friendly mode
- Optional text overlays (days left, percentage)
- Premium aesthetic packs
- One-time purchase or simple premium tier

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
