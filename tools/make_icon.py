#!/usr/bin/env python3
"""Generate iOS-style calendar launcher icons for All Year Calendar."""

import os
from PIL import Image, ImageDraw, ImageFont

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(BASE_DIR, "..", "app", "src", "main", "res")

S = 1024
SQUIRCLE_RADIUS = 185
ADAPTIVE_SCALE = 0.62

# iOS palette
WHITE = (255, 255, 255, 255)
TRANSPARENT = (0, 0, 0, 0)
IOS_RED = (255, 59, 48, 255)
IOS_INK = (28, 28, 30, 255)
DOT_GRAY = (209, 209, 214, 255)
PREVIEW_BORDER = (229, 229, 234, 255)

FONT_LIGHT_CANDIDATES = (
    "/usr/share/fonts/rsms-inter-fonts/InterDisplay-Light.ttf",
    "/usr/share/fonts/rsms-inter-fonts/Inter-Light.ttf",
    "/usr/share/fonts/rsms-inter-fonts/InterDisplay-Regular.ttf",
    "/usr/share/fonts/google-noto/NotoSans-Light.ttf",
    "/usr/share/fonts/open-sans/OpenSans-Light.ttf",
    "/usr/share/fonts/liberation-sans-fonts/LiberationSans-Regular.ttf",
)

FONT_BOLD_CANDIDATES = (
    "/usr/share/fonts/rsms-inter-fonts/InterDisplay-SemiBold.ttf",
    "/usr/share/fonts/rsms-inter-fonts/Inter-SemiBold.ttf",
    "/usr/share/fonts/rsms-inter-fonts/Inter-Bold.ttf",
    "/usr/share/fonts/google-noto/NotoSans-SemiBold.ttf",
    "/usr/share/fonts/open-sans/OpenSans-Semibold.ttf",
    "/usr/share/fonts/liberation-sans-fonts/LiberationSans-Bold.ttf",
)


def pick_font(candidates):
    """Return the first existing font path from candidates."""
    for path in candidates:
        if os.path.isfile(path):
            return path
    raise FileNotFoundError(f"No font found in: {candidates}")


def draw_tracked_text(draw, center_x, center_y, text, font, fill, tracking):
    """Draw uppercase text centered optically with custom letter spacing."""
    advances = [font.getlength(ch) for ch in text]
    total_w = sum(advances) + tracking * max(0, len(text) - 1)
    x = center_x - total_w / 2.0

    # Measure vertical glyph box to center optically around center_y.
    _, top, _, bottom = font.getbbox(text)
    y = center_y - (top + bottom) / 2.0

    for idx, ch in enumerate(text):
        draw.text((x, y), ch, font=font, fill=fill)
        x += advances[idx] + tracking


def draw_centered_text(draw, center_x, center_y, text, font, fill):
    """Draw text centered by its visual glyph bounding box."""
    left, top, right, bottom = font.getbbox(text)
    x = center_x - (left + right) / 2.0
    y = center_y - (top + bottom) / 2.0
    draw.text((x, y), text, font=font, fill=fill)


def draw_year_dots(draw, center_x, first_row_y):
    """Draw a 2x6 grid of dots representing the 12 months of the year."""
    cols = 6
    rows = 2
    dot_r = 18
    step_x = 68
    step_y = 60
    start_x = center_x - (cols - 1) * step_x / 2.0

    for row in range(rows):
        cy = first_row_y + row * step_y
        for col in range(cols):
            cx = start_x + col * step_x
            idx = row * cols + col
            color = IOS_RED if idx == 0 else DOT_GRAY
            box = [cx - dot_r, cy - dot_r, cx + dot_r, cy + dot_r]
            draw.ellipse(box, fill=color)


def draw_card_content(img):
    """Draw Variant A calendar content onto an existing RGBA image."""
    d = ImageDraw.Draw(img)
    font_header = ImageFont.truetype(pick_font(FONT_BOLD_CANDIDATES), 130)
    font_day = ImageFont.truetype(pick_font(FONT_LIGHT_CANDIDATES), 520)

    draw_tracked_text(d, S / 2.0, 185.0, "JAN", font_header, IOS_RED, 16)
    draw_centered_text(d, S / 2.0, 505.0, "13", font_day, IOS_INK)
    draw_year_dots(d, S / 2.0, 795.0)


def master_white_card():
    """Create full-bleed 1024x1024 pure white card with content."""
    img = Image.new("RGBA", (S, S), WHITE)
    draw_card_content(img)
    return img


def make_squircle(img, border_color=None, border_width=0):
    """Clip image to a rounded squircle with optional subtle outline."""
    mask = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        [0, 0, S - 1, S - 1], radius=SQUIRCLE_RADIUS, fill=255
    )
    out = Image.new("RGBA", (S, S), TRANSPARENT)
    out.paste(img, (0, 0), mask)
    if border_color and border_width > 0:
        ImageDraw.Draw(out).rounded_rectangle(
            [0, 0, S - 1, S - 1],
            radius=SQUIRCLE_RADIUS,
            outline=border_color,
            width=border_width,
        )
    return out


def make_circle(img):
    """Clip image to a circle for legacy round icons."""
    mask = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask).ellipse([0, 0, S - 1, S - 1], fill=255)
    out = Image.new("RGBA", (S, S), TRANSPARENT)
    out.paste(img, (0, 0), mask)
    return out


def make_adaptive_foreground():
    """Render transparent foreground scaled to adaptive safe zone."""
    content = Image.new("RGBA", (S, S), TRANSPARENT)
    draw_card_content(content)

    scaled_size = int(S * ADAPTIVE_SCALE)
    scaled = content.resize((scaled_size, scaled_size), Image.LANCZOS)

    fg = Image.new("RGBA", (S, S), TRANSPARENT)
    offset = (S - scaled_size) // 2
    fg.paste(scaled, (offset, offset), scaled)
    return fg


def save(img, folder, name, size):
    """Resize and save icon PNG into app res folder."""
    target_dir = os.path.join(RES, folder)
    os.makedirs(target_dir, exist_ok=True)
    img.resize((size, size), Image.LANCZOS).save(os.path.join(target_dir, name))


def main():
    """Generate legacy mipmap icons, adaptive foreground, and preview."""
    base = master_white_card()
    card = make_squircle(base)
    round_img = make_circle(base)

    densities = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }
    for folder, px in densities.items():
        save(card, folder, "ic_launcher.png", px)
        save(round_img, folder, "ic_launcher_round.png", px)

    fg = make_adaptive_foreground()
    save(fg, "drawable-nodpi", "ic_launcher_foreground.png", 432)

    preview = make_squircle(base, border_color=PREVIEW_BORDER, border_width=2)
    preview_path = os.path.join(BASE_DIR, "..", "icon-preview.png")
    preview.resize((512, 512), Image.LANCZOS).save(preview_path)
    print("icons generated")


if __name__ == "__main__":
    main()
