# HumanType

React + TypeScript + Vite rewrite of the HumanType Android companion app (Stage 1 foundation build).

## Features

- **Home screen**: Brand header, app description, static keyboard status card, non-interactive QWERTY keyboard preview, in-memory text editor, disabled Start Typing button, and Settings entry.
- **Settings screen**: Sections for Keyboard (disabled enable item), Appearance (follows system light/dark preference), Privacy (offline by design), and About.
- **About screen**: App version/build metadata, original Android package and SDK targets, current browser platform description, Stage 1 build notes, and offline privacy statement.
- **Theming**: Light and dark color schemes ported directly from the original Material 3 palette, following `prefers-color-scheme`.

## Development

```bash
npm install
npm run dev
```

## Build & Type Check

```bash
npm run lint
npm run build
```

## Notes

- Text typed in the Home screen editor is held in memory only and is not saved or transmitted.
- The keyboard service (`InputMethodService`) and Start Typing action are intentionally unimplemented, matching the Stage 1 Android build.
