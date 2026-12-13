"""Generate the Rehoflames logo suite as SVG (text converted to outlines).

Usage:  python3 brand/tools/build_logos.py
Needs:  pip install fonttools uharfbuzz
Writes: brand/logo/*.svg
"""
from pathlib import Path

import uharfbuzz as hb
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

ROOT = Path(__file__).resolve().parents[1]
FONTS = ROOT / "fonts"
OUT = ROOT / "logo"
OUT.mkdir(exist_ok=True)

# ---- Brand colours (keep in sync with tokens/tokens.json) -------------------
EMBER = "#B8441E"
KINDLING = "#E0662B"
GLOW = "#E9A54B"
CLAY = "#7A2E14"
NIGHT = "#161B19"
PARCHMENT = "#EFE7DA"

# ---- The flame mark ----------------------------------------------------------
# Redrawn as clean curves from the original Rehoflames flame.
FLAME_D = (
    "M632,128 C655,260 675,410 748,560 C825,700 885,800 882,930 "
    "C878,1100 740,1235 545,1235 C350,1235 205,1110 205,900 "
    "C205,740 290,600 345,500 C370,455 385,430 392,408 "
    "C410,470 400,530 375,600 C345,690 318,760 322,840 "
    "C326,905 355,945 398,960 C385,900 378,840 382,760 "
    "C386,660 405,605 440,570 C470,640 510,720 560,790 "
    "C610,860 640,910 642,972 C690,930 710,860 705,780 "
    "C700,700 670,640 625,598 C605,625 602,670 590,698 "
    "C575,700 545,650 520,600 C495,545 495,470 512,380 "
    "C540,280 590,190 632,128 Z"
)
FX, FY, FW, FH = 205, 128, 677, 1107  # tight bounds of FLAME_D


def flame(x, y, h, fill):
    """Flame placed with its top-left at (x, y) and the given height."""
    s = h / FH
    return (f'<path transform="translate({x:.2f} {y:.2f}) scale({s:.5f}) '
            f'translate({-FX} {-FY})" fill="{fill}" d="{FLAME_D}"/>')


def flame_width(h):
    return FW * h / FH


# ---- Text to outlines --------------------------------------------------------
def load(fontfile, wght):
    tt = TTFont(FONTS / fontfile)
    inst = instantiateVariableFont(tt, {"wght": wght})
    blob = hb.Blob.from_file_path(str(FONTS / fontfile))
    face = hb.Face(blob)
    hbfont = hb.Font(face)
    hbfont.set_variations({"wght": wght})
    return inst, hbfont, inst["head"].unitsPerEm


def text_path(text, fontfile, wght, size, x, y, tracking=0.0):
    """Return (svg path d, advance width) for text with baseline at (x, y).
    tracking is in em (e.g. 0.2 = 200/1000)."""
    tt, hbfont, upem = load(fontfile, wght)
    buf = hb.Buffer()
    buf.add_str(text)
    buf.guess_segment_properties()
    hb.shape(hbfont, buf, {"kern": True, "liga": True})
    glyphset = tt.getGlyphSet()
    order = tt.getGlyphOrder()
    s = size / upem
    pen = SVGPathPen(glyphset)
    cx = 0.0
    n = len(buf.glyph_infos)
    for i, (info, pos) in enumerate(zip(buf.glyph_infos, buf.glyph_positions)):
        name = order[info.codepoint]
        tpen = TransformPen(pen, (s, 0, 0, -s, x + (cx + pos.x_offset) * s, y - pos.y_offset * s))
        glyphset[name].draw(tpen)
        cx += pos.x_advance
        if i < n - 1:
            cx += tracking * upem
    return pen.getCommands(), cx * s


SERIF = "LibreCaslonText-Variable.ttf"
SANS = "HankenGrotesk-Variable.ttf"


def svg(w, h, body, title):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w:.0f} {h:.0f}" '
            f'width="{w:.0f}" height="{h:.0f}" role="img" aria-label="{title}">\n'
            f'<title>{title}</title>\n{body}\n</svg>\n')


def write(name, content):
    (OUT / name).write_text(content)
    print("wrote", name)


GRAD_ID = "rfEmber"
GRADIENT = (f'<defs><linearGradient id="{GRAD_ID}" x1="0" y1="1" x2="0.35" y2="0">'
            f'<stop offset="0" stop-color="{CLAY}"/><stop offset="0.45" stop-color="{EMBER}"/>'
            f'<stop offset="1" stop-color="{KINDLING}"/></linearGradient></defs>')


def main():
    # 1. Mark alone -------------------------------------------------------------
    H = 400
    W = flame_width(H)
    pad = 0
    for name, fill, extra in [
        ("rehoflames-mark.svg", EMBER, ""),
        ("rehoflames-mark-gradient.svg", f"url(#{GRAD_ID})", GRADIENT),
        ("rehoflames-mark-white.svg", "#FFFFFF", ""),
        ("rehoflames-mark-black.svg", "#000000", ""),
        ("rehoflames-mark-parchment.svg", PARCHMENT, ""),
    ]:
        write(name, svg(W + pad * 2, H + pad * 2, extra + flame(pad, pad, H, fill), "Rehoflames flame"))

    # 2. Wordmark ---------------------------------------------------------------
    size = 200
    d, adv = text_path("Rehoflames", SERIF, 700, size, 0, 0)
    asc, desc = 0.74 * size, 0.04 * size  # cap/ascender height & no descenders
    for name, fill in [("rehoflames-wordmark.svg", EMBER),
                       ("rehoflames-wordmark-parchment.svg", PARCHMENT),
                       ("rehoflames-wordmark-black.svg", "#000000"),
                       ("rehoflames-wordmark-white.svg", "#FFFFFF")]:
        body = f'<path fill="{fill}" transform="translate(0 {asc:.1f})" d="{d}"/>'
        write(name, svg(adv, asc + desc, body, "Rehoflames"))

    # 3. Horizontal lockup: flame + wordmark -----------------------------------
    fh = 300
    fw = flame_width(fh)
    gap = 60
    tsize = 160
    td, tadv = text_path("Rehoflames", SERIF, 700, tsize, 0, 0)
    tx = fw + gap
    # centre the capitals on the flame's visual mass (which sits low in the shape)
    base = fh * 0.58 + 0.37 * tsize
    W = tx + tadv
    for name, mark, word in [
        ("rehoflames-lockup-horizontal.svg", EMBER, EMBER),
        ("rehoflames-lockup-horizontal-dark.svg", EMBER, PARCHMENT),
        ("rehoflames-lockup-horizontal-white.svg", "#FFFFFF", "#FFFFFF"),
        ("rehoflames-lockup-horizontal-black.svg", "#000000", "#000000"),
    ]:
        body = (flame(0, 0, fh, mark)
                + f'<path fill="{word}" transform="translate({tx:.1f} {base:.1f})" d="{td}"/>')
        write(name, svg(W, fh, body, "Rehoflames"))

    # 4. Stacked lockup: flame above wordmark ----------------------------------
    fh = 360
    fw = flame_width(fh)
    tsize = 140
    td, tadv = text_path("Rehoflames", SERIF, 700, tsize, 0, 0)
    W = max(tadv, fw)
    ty = fh + 64 + 0.74 * tsize
    H = ty + 0.04 * tsize
    for name, mark, word in [
        ("rehoflames-lockup-stacked.svg", EMBER, EMBER),
        ("rehoflames-lockup-stacked-dark.svg", EMBER, PARCHMENT),
        ("rehoflames-lockup-stacked-white.svg", "#FFFFFF", "#FFFFFF"),
    ]:
        body = (flame((W - fw) / 2, 0, fh, mark)
                + f'<path fill="{word}" transform="translate({(W - tadv) / 2:.1f} {ty:.1f})" d="{td}"/>')
        write(name, svg(W, H, body, "Rehoflames"))

    # 5. App icon / avatar (square, signature gradient) ------------------------
    S = 1024
    fh = 600
    fw = flame_width(fh)
    bg = (f'<defs><radialGradient id="rfBg" cx="0.78" cy="0.72" r="0.95">'
          f'<stop offset="0" stop-color="#A2490F"/><stop offset="0.55" stop-color="#5A2812"/>'
          f'<stop offset="1" stop-color="{NIGHT}"/></radialGradient></defs>'
          f'<rect width="{S}" height="{S}" fill="url(#rfBg)"/>')
    write("rehoflames-app-icon.svg",
          svg(S, S, bg + flame((S - fw) / 2, (S - fh) / 2 - 10, fh, KINDLING), "Rehoflames"))
    write("rehoflames-avatar-round.svg",
          svg(S, S, f'<clipPath id="c"><circle cx="512" cy="512" r="512"/></clipPath><g clip-path="url(#c)">'
              + bg + flame((S - fw) / 2, (S - fh) / 2 - 10, fh, KINDLING) + "</g>", "Rehoflames"))
    # Favicon: solid ember square-free mark scaled for small sizes
    write("favicon.svg",
          svg(64, 64, f'<rect width="64" height="64" rx="14" fill="{NIGHT}"/>'
              + flame((64 - flame_width(46)) / 2, 8, 46, KINDLING), "Rehoflames"))


if __name__ == "__main__":
    main()
