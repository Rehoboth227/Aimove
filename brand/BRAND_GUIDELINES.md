# Rehoflames: Brand Guidelines (v1.0, December 2026)

Open `brand/index.html` in a browser for the full visual guide. This is the short written version.

## 1. Story
**Rehoflames** joins two pictures from Scripture:
- **Rehoboth** (Genesis 26:22), the well God gave Isaac: *"For now the LORD hath made room for us, and we shall be fruitful in the land."* A broad place with room to grow.
- **Flames**: the altar fire that never goes out (Leviticus 6:13) and the tongues of fire at Pentecost (Acts 2:3).

**Purpose:** to kindle a single-hearted devotion to Christ, so that people want the Lord more than anything He gives.
**Tagline:** *Burning for Him Alone.*
**Anchor verse:** *"Let this mind be in you, which was also in Christ Jesus."* (Philippians 2:5)

**Pillars:** Him alone · Living fire · Room · The Word.

## 2. Voice
Warm, reverent, personal and scripture-first. Write like a testimony, not a slogan.

| We say | We avoid |
|---|---|
| "Once it was the gift I wanted. Now it's Him alone." | "10 SECRETS to unlock your breakthrough 🔥🔥🔥" |
| "He asked me a question I couldn't answer." | "You NEED to hear this!!!" |
| Scripture quoted exactly, with its reference | Paraphrases presented as quotes |

## 3. Logo
- **Mark:** the Rehoflames flame (`logo/rehoflames-mark.svg`), redrawn as a clean vector from the original artwork (`logo/source/original-post.jpg`).
- **Wordmark:** "Rehoflames" in Libre Caslon Text Bold with the *fl* ligature. Always one word with a capital R. Use the artwork; don't retype it.
- **Primary logo:** horizontal lockup. **Secondary:** stacked lockup. The logo is the flame and the name only; no descriptor.
- **Clear space:** x = ¼ of the flame's height on every side.
- **Minimum size:** flame 16 px / 6 mm tall; horizontal logo 120 px / 30 mm wide.
- **Don't** stretch, rotate, recolour, add effects, or place it on low-contrast colours.

## 4. Colour
| Name | Hex | Use |
|---|---|---|
| Ember | `#B8441E` | Primary: flame, headlines, buttons |
| Kindling | `#E0662B` | Bright flame: text and buttons on dark, app icon |
| Glow | `#E9A54B` | Accent: scripture references, labels on dark |
| Clay | `#7A2E14` | Deep accent text on light |
| Night | `#161B19` | Primary dark background |
| Ash | `#2A2623` | Body text on light; cards on dark |
| Parchment | `#EFE7DA` | Primary light background; text on dark |
| Linen | `#F8F4EC` | Lightest surface |

**Altar gradient** (signature background): `linear-gradient(100deg, #161B19, #3A2416 38%, #7A3614 72%, #A24A12)` with a fine film grain.
**Proportion:** about 45 Night · 30 Parchment · 17 Ember · 5 Kindling · 3 Glow.

**Contrast (WCAG):** Parchment on Night 14.2:1 · Clay on Parchment 7.7:1 · Ember on white 5.4:1 · Ember on Parchment 4.4:1 (headlines 24 px+ only) · Kindling on Night 5.1:1 · Glow on Night 8.3:1 · Ember on Night 3.2:1 (the flame only, never text).

## 5. Typography
- **Libre Caslon Text** (Regular, Italic, Bold): wordmark, headlines, quotes, scripture.
- **Hanken Grotesk** (Regular, Medium, SemiBold): body, UI, captions. References and labels in SemiBold capitals with +0.32em letter-spacing.
- **Signature move:** in quotes, bold the two to four words that carry the message, e.g. *"Once it was the **Gift** I wanted, but now **Him Alone**."*
- Both fonts are SIL Open Font License and are included in `fonts/`.

## 6. Imagery
Use candlelight, embers, dawn, hands in worship, open Bibles: warm, real and low-lit, with room for text. Grade warm, lay it under the altar gradient at 60 to 80%, and add grain. Avoid cold blue tones, glossy stock, cartoon fire and lens flares.

## 7. Templates
In `templates/`, each one an editable HTML file with a PNG preview in `templates/previews/`:
quote post (1080×1350) · story (1080×1920) · channel banner (2560×1440) · business card · A4 letterhead (+PDF) · email signature.

Export: `node brand/tools/render.js brand/templates/quote-post.html out.png 1080 1350`
Rebuild logos after editing colours or the flame path: `python3 brand/tools/build_logos.py` (needs `pip install fonttools uharfbuzz`).
