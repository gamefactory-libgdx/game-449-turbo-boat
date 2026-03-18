# Turbo Boat — Figma AI Design Brief

---

## 1. Art Style & Color Palette

**Art Style:** Flat cartoon aesthetic with bold outlines and playful proportions. Water and environmental elements use soft, flowing gradients. All UI elements feature rounded corners (8–16px radius) and subtle drop shadows (2px blur, 30% opacity) for depth without realism. Game UI prioritizes readability with high contrast and primary colors that pop against backgrounds.

**Primary Color Palette:**
- Water/Primary Background: `#1E3A8A` (deep ocean blue)
- Accent/Turbo Highlight: `#FF6B35` (vibrant orange-red)
- Success/Coins: `#FFD700` (gold)
- Secondary UI: `#2A5F8D` (medium-dark blue)

**Accent Colors:**
- Danger/Collision: `#E63946` (crimson red)
- Safe/Collectible: `#06D6A0` (mint green)

**Typography:** Use sans-serif bold weights (700–900) for titles and buttons to convey speed and energy. Body text in regular weight (400–500) for readability. Font mood: modern, energetic, arcade-inspired but accessible.

---

## 2. App Icon — icon_512.png (512×512px)

**Composition:**
- **Background:** Radial gradient from `#1E3A8A` (center) to `#0F1E4D` (edges), with a subtle wave pattern overlay suggesting water movement.
- **Central Symbol:** A stylized speedboat in flat design, viewed from above at a 45° angle, centered horizontally and positioned in upper-middle area. Boat hull in `#FF6B35` with a white windshield/cabin. Two turbo flames (yellow-orange gradient, `#FFD700` to `#FF6B35`) streaming behind the boat.
- **Effects:** 
  - Inner glow around the boat: `#06D6A0` soft halo (12px blur, 40% opacity).
  - Three dots below the boat in `#FFD700` representing speed lines or water current.
  - Subtle outer shadow at bottom edge (3px blur, 25% opacity, `#000000`).
- **Safe Zone:** All artwork contained within central 400×400px circle; corners remain part of gradient background.
- **Overall Mood:** Dynamic energy, sense of speed, playful yet polished arcade racing.

---

## 3. UI Screens (480×854 portrait)

### **mainmenu_screen.png (480×854)**
Full-screen background is a vertical gradient from `#1E3A8A` (top 40%) to `#0F4C81` (bottom 60%), with subtle animated wave sprites near the bottom suggesting flowing water. Large "TURBO BOAT" title centered near top (y: 80px) in `#FF6B35`, bold weight, 48px size. Four primary buttons arranged vertically in center (y: 280–480px): "START" (width: 240px, `#06D6A0` fill), "GARAGE" (`#2A5F8D` fill), "LEADERBOARD" (`#2A5F8D` fill), "SETTINGS" (`#2A5F8D` fill). Each button is 56px tall with rounded corners (12px). Small coin counter and current high score display in top-right corner (x: 400px, y: 20px) showing coin icon and numeric value in `#FFD700`. Logo/branding stamp in bottom-right (64×64px area).

---

### **courseselect_screen.png (480×854)**
Background: vertical gradient `#1E3A8A` to `#0F4C81` with wave overlay. Header "SELECT COURSE" centered at top (y: 40px) in `#FF6B35`, 36px bold. Three course cards arranged vertically (y: 120–720px, 140px tall each) with semi-transparent overlays (`#000000`, 20% opacity):
- **Card 1 (Amazon):** Background image showing river jungle aesthetic, title "AMAZON DELTA" in white, difficulty indicator "⭐⭐" in `#FFD700`, "SELECT" button (120×40px, `#06D6A0` fill, rounded 8px, bottom-right of card).
- **Card 2 (Arctic):** Icy blue background, "ARCTIC FJORD", difficulty "⭐⭐⭐", "SELECT" button same style.
- **Card 3 (Neon):** Neon purple/cyan synthwave aesthetic, "NEON CANAL", difficulty "⭐⭐⭐⭐", "SELECT" button.
Back button (circular, 48×48px) in top-left corner.

---

### **game_amazon.png (480×854)**
**Gameplay Screen — Amazon Delta Variant**
Full-screen background: river scene with jungle banks (greens `#2D5016` to `#4A7023`), water gradient `#1E6B47` to `#0F4035`. Player's speedboat fixed at bottom-center (y: 780px). Three vertical lanes clearly demarcated (lane width: ~140px each, x: 60–420px). HUD elements: top-left shows "SCORE" label with numeric value in `#FFD700` (y: 20px). Top-right shows current turbo meter bar (width: 140px, height: 16px, fill color transitions from `#06D6A0` (empty) through `#FFD700` to `#FF6B35` (full)), labeled "TURBO" above in white (8px). Obstacle spawns (boats, rocks, buoys) scroll downward toward player. Fuel can collectibles display with brief glow pulse. Collision particles and score popups appear on-screen dynamically (e.g., "+100" in `#FFD700` rising upward).

---

### **game_arctic.png (480×854)**
**Gameplay Screen — Arctic Fjord Variant**
Full-screen background: glacial fjord with icy whites (`#E8F4F8`), deep blues (`#0A2F51`), mountains in background. Water gradient `#1E5A7A` to `#0D3A5C`. Player boat same position (y: 780px). Three lanes identical layout. HUD identical layout and colors as game_amazon.png. Obstacle types feature icebergs and ice floes (white and light blue). Snow/ice particle effects occasionally drift across screen. Turbo meter and score display unchanged positioning.

---

### **game_neon.png (480×854)**
**Gameplay Screen — Neon Canal Variant**
Full-screen background: cyberpunk synthwave aesthetic with neon pink (`#FF10F0`), cyan (`#00F0FF`), and deep purple (`#2D1B4E`) gradient bands. Water surface features grid pattern overlay suggesting digital realm (cyan lines, 10% opacity). Player boat same position (y: 780px, but with neon glow effect in `#00F0FF`). Three lanes marked with neon cyan vertical dividers. HUD: score in top-left with matching neon cyan color (`#00F0FF`); turbo meter bar (top-right) fills with neon pink `#FF10F0` at full. Obstacles are geometric, stylized versions (neon-outlined boats, cubic rocks). Collectibles glow in complementary neon colors. Pulsing grid background effect subtle but present.

---

### **gameovermenu_screen.png (480×854)**
Semi-transparent dark overlay (`#000000`, 60% opacity) covers full screen. Centered modal dialog (width: 320px, height: 480px, rounded corners 16px, background `#1E3A8A` with border `#FF6B35` 3px). Large "GAME OVER" header in `#FF6B35`, 40px bold, centered at top of modal (y: 40px). Score display "SCORE: [value]" in white, 24px, centered (y: 120px). Coins earned display "COINS +[value]" in `#FFD700`, 20px, centered (y: 160px). Two buttons aligned horizontally below (y: 380px): "RESTART" (140×48px, `#06D6A0` fill, left-aligned), "MENU" (140×48px, `#2A5F8D` fill, right-aligned). Both buttons rounded 8px. Optional small leaderboard rank indicator ("You ranked #X") in light gray text below buttons.

---

### **leaderboard_screen.png (480×854)**
Background: vertical gradient `#1E3A8A` to `#0F4C81`. Header "LEADERBOARD" centered at top (y: 40px) in `#FF6B35`, 36px bold. Scrollable list starts at y: 120px, ends at y: 760px. Each leaderboard entry is a horizontal bar (width: 440px, height: 52px, rounded corners 8px, background `#2A5F8D` with 1px border `#06D6A0`):
- **Left (rank number):** `#FFD700` bold, 20px (e.g., "1.", "2.", "3.").
- **Center (player name):** white, 16px regular.
- **Right (score value):** `#FF6B35`, 18px bold.
Rank 1 entry has subtle gold/yellow tint background (`#FFD700`, 15% opacity). Back button (48×48px, circular) in top-left. Small "Local Scores" label (light gray, 12px) below header subtitle.

---

### **garage_screen.png (480×854)**
Background: vertical gradient `#1E3A8A` to `#0F4C81`. Header "GARAGE" centered at top (y: 40px) in `#FF6B35`, 36px bold. Coin balance display in top-right (x: 380px, y: 20px) showing "COINS: [value]" in `#FFD700`. Grid of boat skin cards (2 columns, 3 rows visible with scroll) starting at y: 120px:
- **Each card:** 200×200px, rounded corners 12px, background image/preview of boat skin, dark overlay (`#000000`, 25% opacity).
- **Card elements:** Boat skin name at bottom in white (16px bold), "OWNED" or "BUY [price]" button below name. "OWNED" button is `#06D6A0` fill; "BUY" button is `#FF6B35` fill with coin icon and price in `#FFD700`.
- **Selected skin:** Border glow in `#FF6B35` (3px).
Back button (48×48px, circular) in top-left. Smooth scroll animation for card grid.

---

### **settings_screen.png (480×854)**
Background: vertical gradient `#1E3A8A` to `#0F4C81`. Header "SETTINGS" centered at top (y: 40px) in `#FF6B35`, 36px bold. Settings list begins at y: 120px with grouped sections:

**Section 1 — Audio (y: 120–180px):**
- Label "SOUND" in white, 14px bold (y: 120px).
- "Music" toggle (y: 140px): label left-aligned, toggle switch right-aligned (48×28px, fill `#06D6A0` if on, `#2A5F8D` if off).
- "SFX" toggle (y: 170px): same layout as Music.

**Section 2 — Difficulty (y: 200–260px):**
- Label "DIFFICULTY" in white, 14px bold (y: 200px).
- Three radio buttons: "EASY" (y: 220px), "NORMAL" (y: 240px), "HARD" (y: 260px). Selected button circle filled `#FF6B35`, labels white 14px.

**Section 3 — Data (y: 280–320px):**
- Label "DATA" in white, 14px bold (y: 280px).
- "Reset All Data" button (240×44px, rounded 8px, border `#E63946` 2px, text `#E63946` bold 14px, centered, y: 300px).

Back button (48×48px, circular) in top-left.

---

## 4. Export Checklist

- icon_512.png (512×512)
- mainmenu_screen.png (480×854)
- courseselect_screen.png (480×854)
- game_amazon.png (480×854)
- game_arctic.png (480×854)
- game_neon.png (480×854)
- gameovermenu_screen.png (480×854)
- leaderboard_screen.png (480×854)
- garage_screen.png (480×854)
- settings_screen.png (480×854)

---

**End of Brief**
