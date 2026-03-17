# 🔐 Password Shield

A production-grade Java password strength checker with a modern JavaFX UI.

---

## Features

| Feature | Details |
|---|---|
| Real-time Strength Meter | Animated 8px gradient bar (Red → Green) |
| Score & Label | Circular gauge, 0–100 numeric score |
| Criteria Checklist | 6 rules with ✅/❌ live indicators |
| Entropy Calculation | `log₂(charsetSize) × length` formula with tooltip |
| Crack Time Estimator | 3 scenarios: Online, Offline (bcrypt), GPU (MD5) |
| Show/Hide Password | 👁 toggle, keyboard shortcut Alt+V |
| Password Generator | SecureRandom, length 8–64, configurable charset |
| Copy to Clipboard | "Copied!" feedback for 2 seconds |
| Common Password Detection | ~500 breached passwords, local check |
| Pattern Detection | Keyboard walks, repetition, sequential numbers |
| Improvement Tips | Contextual, max 3, with "Why?" tooltips |
| Dark / Light Mode | Animated toggle, persists in `user.properties` |
| Accessibility | Focus rings, screen reader labels, WCAG-friendly |
| Custom Policy | `config/policy.yaml` loaded on startup |

---

## Prerequisites

- **Java 17+** (tested on Java 25)
- **Apache Maven 3.6+**

---

## Build & Run

```bash
# Option 1 — Run script (from WORDPASS folder)
bash run.sh

# Option 2 — Manual
cd /path/to/WORDPASS
mvn package -DskipTests
mvn javafx:run
```

---

## Run Tests

```bash
mvn test
```

Expected output: `BUILD SUCCESS`, all tests green.

---

## Configuration

### `config/policy.yaml`
Default password policy. Edit to change rules:
```yaml
passwordPolicy:
  minLength: 8
  requireUppercase: true
  requireSpecial: false  # change to false for digit-only systems
```

### `config/commonPasswords.txt`
One password per line. Add entries to extend breach detection.

### `user.properties` (auto-created)
Stores your theme preference (`dark` or `light`). Persists across sessions.

---

## Keyboard Shortcuts

| Shortcut | Action |
|---|---|
| `Alt + V` | Toggle password visibility |
| `Ctrl + G` | Open/close generator panel |
| `Ctrl + C` | Copy password (when field focused) |
| `T` | Toggle dark/light theme |

---

## Project Structure

```
WORDPASS/
├── pom.xml
├── run.sh
├── config/
│   ├── policy.yaml
│   └── commonPasswords.txt
└── src/
    ├── main/java/com/passstrength/
    │   ├── model/         # Scoring, entropy, patterns, generator
    │   ├── theme/         # ColorPalette, ThemeManager
    │   └── ui/
    │       ├── components/ # JavaFX UI components
    │       └── MainWindow.java, PasswordShieldApp.java
    └── main/resources/
        └── styles/        # light-theme.css, dark-theme.css, components.css
```
