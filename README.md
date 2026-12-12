# ARROW CUBE

A 100% offline, portrait-first mobile arrow puzzle game wrapped as an Android app with a `window.GameBridge` AdMob contract and ad-only progression (no coins/tokens).

## Features
- **Snake-Polyline Arrow Gameplay**: Tap directional multi-bend arrows on a dot-grid board to slide them cleanly off the screen. Blocked paths shake red and cost 1 heart (3 hearts per level, 1–3 stars).
- **300+ Deterministic Solvable Levels**: Reverse-constructed seeded puzzles including shaped silhouette stages (Heart, Leaf, Diamond, Circle) verified by a forward solver.
- **Ad-Only Power-Ups & Progression**: Hints (after starter hints), Undo, Continue (+2 Hearts), and Skip Level are unlocked via rewarded ads with zero coin/token currency.
- **Dual Banner Bars & 2-Level Interstitials**: 2 top banner ad slots and 2 bottom banner ad slots remain visible across Home, Level Map, and Game screens without overlapping controls. Interstitial ads trigger after every 2 completed levels.
- **Zero-Network Audio & Graphics**: HTML5 Canvas 2D (`devicePixelRatio`-scaled at 60fps), inline SVG, CSS gradients, Web Audio API SFX/music, and haptic feedback.

## Where `window.GameBridge` Is Used
- **Android Wrapper (`app/src/main/java/com/example/MainActivity.kt`)**:
  - Serves `app/src/main/assets/game/` completely offline and injects `window.GameBridge` (`isNative: true`) before game scripts execute.
  - Renders the native top 2-slot (`50.dp`) and bottom 2-slot (`60.dp`) AdMob banner bars (`DualBannerBar`) and dispatches `--top-ad-h` and `--ad-h` via `gamebridge:banner`.
  - Dispatches `gamebridge:back`, `gamebridge:pause`, and `gamebridge:resume` lifecycle events.
- **Game Adapter (`app/src/main/assets/game/bridge.js` & `app/src/main/assets/game/app.js`)**:
  - Creates a browser mock bridge (`createMockBridge()`) if `window.GameBridge` is absent.
  - Interstitials run after every 2 completed levels (`interstitialEvery: 2`, `firstInterstitialLevel: 2`, `interstitialMinGapSec: 0`).

## How to Change Settings in Config
Edit `app/src/main/assets/game/config.js` (`window.ArrowCubeConfig`):
- `GAME_NAME`, `VERSION`, `PRIVACY_URL`: App identity and Privacy Policy link.
- `COLORS`, `PROMPTS`: Theme palette and board header prompts.
- `DIFFICULTY_TABLE`, `BOSS_INTERVAL`: Grid dimensions, arrow counts, and special shape cadence.
- `AD_DEFAULTS`: Default `window.GameBridge.config` values.
