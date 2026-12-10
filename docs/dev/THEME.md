# Theme tokens and measured contrast

The shell theme lives in `app/src/main/java/com/shilapi/xcertplay/ui/shell/design/V2Colors.kt`
(`V2ColorsNight`, `V2ColorsDay`). Every screen reads the `V2Colors` data class through
`LocalV2Colors`, so a palette change applies to the whole shell.

## Rules

1. The night canvas is a **deep gray** (`#14181F`), never pure black: pure black makes OLED
   glare and hides the edge of the cards.
2. Primary text is a **soft white** (`#EDEFF3`) at roughly **15:1** against the canvas. Pure
   white would push the same text past 17:1 and read harsh at night.
3. Hierarchy comes from **surface steps plus hairlines**, not drop shadows. In the night theme
   `shadow` is transparent; `background < surface < surface2 < surface3 < control` get
   progressively lighter. The day theme keeps its soft shadow.
4. The brand blue is **softened** (`#3F6AA5`): about **3.3:1** against the night canvas, while
   white button labels on it still reach **5.5:1**. Alert red follows the same idea
   (`#A94F4F`, 3.3:1 on the canvas, 5.4:1 white labels).
5. `ThemeContrastTest` pins these numbers; update this table together with the palette.

## Night palette "曜夜"

| Token | Hex | Contrast vs `#14181F` |
| --- | --- | --- |
| `background` | `#14181F` | — |
| `backgroundAlt` | `#10141A` | canvas gradient bottom |
| `surface` | `#1F2530` | 1.16:1 (card step) |
| `surface2` | `#2A323D` | 1.37:1 (control step) |
| `surface3` | `#333C49` | 1.63:1 (floating step) |
| `control` | `#394556` | 1.86:1 (fills on floating layers) |
| `controlStroke` | `#5B6878` | 2.98:1 (control outline) |
| `hairline` | `#33FFFFFF` | 20% white card outline |
| `stroke` | `#39434F` | row divider |
| `strokeStrong` | `#5E6A7A` | dialog outline |
| `text` | `#EDEFF3` | **15.46:1** |
| `text2` | `#A3ADBB` | 7.84:1 |
| `text3` | `#8E99A8` | 6.16:1 |
| `accent` | `#3F6AA5` | **3.23:1** · white label 5.50:1 |
| `accent2` | `#315A90` | 2.54:1 · white label 7.01:1 |
| `danger` | `#A94F4F` | 3.32:1 · white label 5.36:1 |
| `ok` | `#67B493` | 7.22:1 |
| `cyan` | `#79C0D8` | 8.77:1 |
| `shadow` | transparent | no drop shadow in night |

The 2026-12-10 readability pass raised the night surface steps and outlines: card fills sit
clearly above the canvas, every card keeps a 20% white hairline, icon badges carry a visible
tinted border, and small badges (推荐/上次连接) got a 55% tinted outline. Icons on dark
backgrounds are blended 22% toward white so the glyph does not sink into the tinted badge.

## Typography on car screens

`V2Size` keeps two independent scales:

- `readability` scales the authored 1440x1920 geometry (gaps, paddings, icon boxes) and is
  `1.16` for portrait car screens.
- `fontScale` scales **text only** so the driver can read at a glance without making the
  layout overflow: `1.22` for portrait car screens, `1.10` for wide landscape, `1.08` for
  square panels, `1.02` for phone previews.

`V2Text`, `V2WideText` and `V2MonoText` apply `fontScale`; size helpers (`w/h/px/py`) do not.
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
night:  #14181F  page
        #1C2129  card
        #242B35  control
        #2C333E  dialog
        #313A46  control on dialog
day:    #EEF2F9  page
        #FFFFFF  card
        #F3F6FB  control
        #FFFFFF  dialog
        #F1F4F9  control on dialog
```
