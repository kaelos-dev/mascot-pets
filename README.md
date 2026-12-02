<p align="center">
  <img src="assets/banner.svg" alt="Mascot Pets Banner" width="100%"/>
</p>

<p align="center">
  <b>English</b> | <a href="README.ru.md">Русский</a>
</p>

Animated pixel-art mascot pets (**Clawd** & **Gemini Cat**) floating transparently inside IntelliJ IDEA, inspired by [RMvdesi/obsidian-prism](https://github.com/RMvdesi/obsidian-prism).

Built with **Java 21** + **Groovy Gradle** for IntelliJ IDEA **2024.1+**.

---

## Features
- **Transparent click-through overlay**: floats directly inside the IDE window (bottom-right corner by default) without taking up editor space or blocking popups/autocomplete.
- **Bidirectional Drag & Drop stacking**:
  - Drag **Clawd onto Gemini** or **Gemini onto Clawd** to stack them.
  - Drag whichever mascot is on top to pull them off; drag whichever is on bottom to move the whole stack together.
  - Drop either mascot anywhere in the IDE window — positions are saved automatically.
- **Lively autonomous walking**: each mascot periodically strolls around its home spot, hops, and greets the other with a heart when nearby.
- **Interactive coffee cup**: smoothly follows the bottom mascot; click the cup for an espresso break with rising steam.
- **Spontaneous banter & error trolling (RU / EN)**:
  - Random solo quips and two-turn **Clawd ↔ Gemini** mini-dialogues.
  - Playfully trolls you when red errors appear in the editor and celebrates when errors drop back to `0`.
- **Easter eggs & controls**:
  - Left-click a mascot to pet (`♥` + hop).
  - Double-click **Clawd** to toggle pixel sunglasses.
  - Double-click **Gemini** to toggle the **Rainbow Aurora Cape**.
  - Right-click either mascot for the settings menu (Stack Pose, Autonomous Walking, Speech Bubbles, Chatter & Error Trolling, Size `3x–6x`, Language `RU / EN`, Reset Position, Hide).
- **Low CPU**: dirty-rect repainting and automatic quiet-sleep mode (`Zzz...` at 10 FPS) after 45s of inactivity with instant wake-up.

## Controls

| Action | Result |
| --- | --- |
| **Left-click mascot** | Pet (`♥` + joyful hop) |
| **Left-click coffee cup** | Espresso break with steam |
| **Drag top mascot** | Unstack & move independently |
| **Drag bottom mascot** | Move the whole stack together |
| **Drop mascot on the other's head** | Snap into stack (`Clawd on Gemini` or `Gemini on Clawd`) |
| **Double-click Clawd** | Toggle pixel shades |
| **Double-click Gemini** | Toggle Rainbow Aurora Cape |
| **Right-click** | Open settings & language menu |

## Build & Install

Requires **JDK 21**.

```bash
./gradlew buildPlugin
```

The installable archive will be created at:
```text
build/distributions/mascot-pets-1.0.0.zip
```

### Install in IntelliJ IDEA
1. Open **Settings → Plugins**.
2. Click **⚙ → Install Plugin from Disk...**
3. Select `build/distributions/mascot-pets-1.0.0.zip`.
4. Restart IntelliJ IDEA.

To show/hide or reset position anytime: **View → Mascot Pets Overlay** / **Reset Mascot Pets Position** (or `Ctrl+Shift+A` → `Mascot Pets`).

### Run in Sandbox IDE
```bash
./gradlew runIde
```

## Project Structure

```text
src/main/java/dev/kaelos/mascotpets/
├── actions/    # View menu toggle & reset actions
├── chatter/    # RU/EN dialogue catalog & chatter/trolling engine
├── ide/        # Startup activity & editor typing/save/error monitor
├── model/      # MascotActor, MascotKind, MascotMood, Particle, SpeechBubble
├── render/     # Procedural crisp pixel-art renderer
├── settings/   # Persistent settings, StackMode, MascotLanguage
├── ui/         # Transparent overlay panel, context menu, overlay service
└── util/       # Shared callback interfaces
```

## License

[MIT](LICENSE)
