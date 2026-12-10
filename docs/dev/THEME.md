# Theme tokens and measured contrast

The shell theme lives in `app/src/main/java/com/shilapi/xcertplay/ui/shell/design/V2Colors.kt`
(`V2ColorsNight`, `V2ColorsDay`). Every screen reads the `V2Colors` data class through
`LocalV2Colors`, so a palette change applies to the whole shell.

## Rules

1. The night canvas is a **deep slate** (`#0E1219`), never pure black: pure black makes OLED
   glare and hides the edge of the cards. Cards sit at `#262F3E`, about **1.39:1** above the
   canvas, so the card outline reads even on a dim screen.
2. Primary text is a **soft white** (`#EDEFF3`) at roughly **16:1** against the canvas. Pure
   white would push the same text past 17:1 and read harsh at night.
3. Hierarchy comes from **surface steps plus hairlines**, not drop shadows. In the night theme
   `shadow` is transparent; `background < surface < surface2 < surface3 < control` get
   progressively lighter. The day theme keeps its soft shadow.
4. The brand blue is **softened** (`#3F6AA5`): about **3.4:1** against the night canvas, while
   white button labels on it still reach **5.5:1**. Alert red follows the same idea
   (`#A94F4F`, 3.5:1 on the canvas, 5.4:1 white labels).
5. Controls keep a **visible outline**: `controlStroke` (`#6E7C90`) is 4.4:1 on the canvas, and
   every card carries a 24% white hairline so the edge never disappears.
6. `ThemeContrastTest` pins these numbers; update this table together with the palette.

## Night palette "曜夜"

| Token | Hex | Contrast vs `#0E1219` |
| --- | --- | --- |
| `background` | `#0E1219` | — |
| `backgroundAlt` | `#090C11` | canvas gradient bottom |
| `surface` | `#262F3E` | 1.39:1 (card step) |
| `surface2` | `#313B4B` | 1.66:1 (control step) |
| `surface3` | `#3A4556` | 1.93:1 (floating step) |
| `control` | `#424E61` | 2.23:1 (fills on floating layers) |
| `controlStroke` | `#6E7C90` | 4.42:1 (control outline) |
| `hairline` | `#3DFFFFFF` | 24% white card outline |
| `stroke` | `#49545F` | 2.43:1 row divider |
| `strokeStrong` | `#6B7889` | 4.18:1 dialog outline |
| `text` | `#EDEFF3` | **16.30:1** |
| `text2` | `#A3ADBB` | 8.27:1 |
| `text3` | `#8E99A8` | 6.50:1 |
| `accent` | `#3F6AA5` | **3.41:1** · white label 5.50:1 |
| `accent2` | `#315A90` | 2.68:1 · white label 7.01:1 |
| `danger` | `#A94F4F` | 3.50:1 · white label 5.36:1 |
| `ok` | `#67B493` | 7.62:1 |
| `cyan` | `#79C0D8` | 9.24:1 |
| `shadow` | transparent | no drop shadow in night |

2026-12-11 readability pass: darkened the canvas, lifted the card and control steps, raised
the hairlines from 20% to 24% white, and darkened icon-badge fills while brightening their
outline (58% tint) and glyph (36% toward white). The result is a card that visibly floats and
content that keeps its contrast.

## Typography on car screens

`V2Size` keeps two independent scales:

- `readability` scales the authored 1440x1920 geometry (gaps, paddings, icon boxes) and is
  `1.16` for portrait car screens.
- `V2Size.fontBoost(sizeDp)` scales **text only**, and it is non-linear on purpose: small copy
  (labels, subtitles, badges) grows the most, headlines almost not at all. A uniform multiplier
  left the 9-14dp labels too small while pushing the hero title over its box.

  | Authored size | Boost |
  | --- | --- |
  | ≤ 12dp | 1.42 |
  | ≤ 16dp | 1.36 |
  | ≤ 20dp | 1.30 |
  | ≤ 28dp | 1.26 |
  | bigger | 1.22 |

`V2Text`, `V2WideText` and `V2MonoText` apply `fontBoost`; size helpers (`w/h/px/py`) do not.
If a new screen authors its own `Text`, use the shared text composables instead.

## Day palette "晴昼"

| Token | Hex | Contrast vs `#EEF2F9` |
| --- | --- | --- |
| `background` | `#EEF2F9` | — |
| `surface` | `#FFFFFF` | 1.12:1 (white cards on a cool canvas) |
| `text` | `#10172B` | 15.86:1 |
| `text2` | `#66748F` | 4.19:1 |
| `text3` | `#8A96AB` | 2.66:1 (decorative only) |
| `accent` | `#2F6BE6` | 4.28:1 · white label 4.81:1 |
| `danger` | `#D92D20` | 4.30:1 · white label 4.83:1 |
| `shadow` | `#33000000` | soft card shadow |

## Surfaces at a glance

```
night:  #0E1219  page
        #262F3E  card
        #313B4B  row / inner step
        #3A4556  dialog
        #424E61  control on dialog
day:    #EEF2F9  page
        #FFFFFF  card
        #F3F6FB  control
        #FFFFFF  dialog
        #F1F4F9  control on dialog
```
