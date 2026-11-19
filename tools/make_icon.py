#!/usr/bin/env python3
"""Generate iOS-style calendar launcher icons for All Year Calendar."""

import calendar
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
IOS_GRAY = (142, 142, 147, 255)
IOS_WEEKEND = (255, 122, 112, 255)
DOT_GRAY = (209, 209, 214, 255)
PREVIEW_BORDER = (229, 229, 234, 255)

FONT_REGULAR_CANDIDATES = (
    "/usr/share/fonts/rsms-inter-fonts/InterDisplay-Regular.ttf",
    "/usr/share/fonts/rsms-inter-fonts/Inter-Regular.ttf",
    "/usr/share/fonts/google-noto/NotoSans-Regular.ttf",
    "/usr/share/fonts/open-sans/OpenSans-Regular.ttf",
    "/usr/share/fonts/liberation-sans-fonts/LiberationSans-Regular.ttf",
)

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


def new_preview_card(w, h, radius=48):
    """Create rounded white card with subtle border for widget picker."""
    img = Image.new("RGBA", (w, h), TRANSPARENT)
    draw = ImageDraw.Draw(img)
    draw.rounded_rectangle(
        [0, 0, w - 1, h - 1],
        radius=radius,
        fill=WHITE,
        outline=PREVIEW_BORDER,
        width=2,
    )
    return img, draw


def draw_month_block(draw, x0, x1, top_y, bottom_y, year, month, highlight_day):
    """Draw a month grid aligned to top_y within [x0, x1]."""
    font_title = ImageFont.truetype(pick_font(FONT_BOLD_CANDIDATES), 28)
    font_wd = ImageFont.truetype(pick_font(FONT_BOLD_CANDIDATES), 15)
    font_day = ImageFont.truetype(pick_font(FONT_REGULAR_CANDIDATES), 20)
    font_day_bold = ImageFont.truetype(pick_font(FONT_BOLD_CANDIDATES), 20)

    cx_mid = (x0 + x1) / 2.0
    title = calendar.month_name[month].upper()
    draw_centered_text(draw, cx_mid, top_y + 20, title, font_title, IOS_RED)

    col_w = (x1 - x0) / 7.0
    wd_y = top_y + 56
    for i, label in enumerate(("M", "T", "W", "T", "F", "S", "S")):
        cx = x0 + i * col_w + col_w / 2.0
        draw_centered_text(draw, cx, wd_y, label, font_wd, IOS_GRAY)

    div_y = top_y + 72
    draw.line([(x0, div_y), (x1, div_y)], fill=PREVIEW_BORDER, width=2)

    grid_top = top_y + 84
    weeks = calendar.monthcalendar(year, month)
    row_h = (bottom_y - grid_top) / max(len(weeks), 5)
    circle_r = min(col_w, row_h) / 2.0 - 4.0
    event_days = {8, 15, 22} if month == 1 else {4, 18}

    for r, week in enumerate(weeks):
        cy = grid_top + r * row_h + row_h / 2.0
        for col, day in enumerate(week):
            if day == 0:
                continue
            cx = x0 + col * col_w + col_w / 2.0
            if day == highlight_day:
                box = [cx - circle_r, cy - circle_r, cx + circle_r, cy + circle_r]
                draw.ellipse(box, fill=IOS_RED)
                draw_centered_text(
                    draw, cx, cy, str(day), font_day_bold, WHITE
                )
            else:
                color = IOS_WEEKEND if col >= 5 else IOS_INK
                draw_centered_text(draw, cx, cy, str(day), font_day, color)
                if day in event_days:
                    dot_y = cy + row_h / 2.0 - 5.0
                    draw.ellipse(
                        [cx - 3, dot_y - 3, cx + 3, dot_y + 3], fill=IOS_RED
                    )


def make_widget_preview_month():
    """Generate 440x440 preview for the Month Calendar widget."""
    img, draw = new_preview_card(440, 440)
    draw_month_block(draw, 32, 408, 28, 412, 2026, 1, 13)
    return img


def make_widget_preview_today():
    """Generate 440x440 iOS-style preview for the Today widget."""
    img, draw = new_preview_card(440, 440)
    font_sub = ImageFont.truetype(pick_font(FONT_BOLD_CANDIDATES), 22)
    font_num = ImageFont.truetype(pick_font(FONT_LIGHT_CANDIDATES), 132)
    font_time = ImageFont.truetype(pick_font(FONT_BOLD_CANDIDATES), 22)
    font_ev = ImageFont.truetype(pick_font(FONT_REGULAR_CANDIDATES), 22)

    draw.text((34, 34), "TUESDAY, JAN", font=font_sub, fill=IOS_RED)
    draw.text((32, 66), "13", font=font_num, fill=IOS_INK)
    draw.line([(34, 224), (406, 224)], fill=PREVIEW_BORDER, width=2)

    events = [
        ("09:00", "Team Standup"),
        ("14:30", "Design Review"),
    ]
    y = 256
    for tm, title in events:
        draw.text((34, y), tm, font=font_time, fill=IOS_RED)
        draw.text((120, y), title, font=font_ev, fill=IOS_INK)
        y += 58
    return img


def make_widget_preview_agenda():
    """Generate 880x420 preview for the Upcoming Events widget."""
    img, draw = new_preview_card(880, 420)
    font_hdr = ImageFont.truetype(pick_font(FONT_BOLD_CANDIDATES), 32)
    font_date_hdr = ImageFont.truetype(pick_font(FONT_BOLD_CANDIDATES), 26)
    font_meta = ImageFont.truetype(pick_font(FONT_BOLD_CANDIDATES), 22)
    font_time = ImageFont.truetype(pick_font(FONT_REGULAR_CANDIDATES), 21)
    font_title = ImageFont.truetype(pick_font(FONT_REGULAR_CANDIDATES), 26)

    draw.text((40, 32), "Upcoming Events", font=font_hdr, fill=IOS_INK)
    draw.text((754, 36), "Jan 13", font=font_date_hdr, fill=IOS_RED)
    draw.line([(40, 88), (840, 88)], fill=PREVIEW_BORDER, width=2)

    items = [
        ("Jan 13", "09:00", "Team Standup"),
        ("Jan 13", "14:30", "Design Review"),
        ("Jan 15", "11:00", "Product Roadmap Sync"),
    ]
    y = 114
    for dt, tm, title in items:
        draw.text((40, y), dt, font=font_meta, fill=IOS_RED)
        draw.text((40, y + 30), tm, font=font_time, fill=IOS_GRAY)
        draw.text((156, y + 10), title, font=font_title, fill=IOS_INK)
        y += 96
    return img


def make_widget_preview_two_months():
    """Generate 880x420 preview for the Two Months widget."""
    img, draw = new_preview_card(880, 420)
    draw.line([(440, 32), (440, 388)], fill=PREVIEW_BORDER, width=2)
    draw_month_block(draw, 32, 412, 24, 396, 2026, 1, 13)
    draw_month_block(draw, 468, 848, 24, 396, 2026, 2, None)
    return img


def save_raw(img, folder, name):
    """Save image without resizing into app res folder."""
    target_dir = os.path.join(RES, folder)
    os.makedirs(target_dir, exist_ok=True)
    img.save(os.path.join(target_dir, name))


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

    save_raw(
        make_widget_preview_month(), "drawable-nodpi", "widget_preview_month.png"
    )
    save_raw(
        make_widget_preview_today(), "drawable-nodpi", "widget_preview_today.png"
    )
    save_raw(
        make_widget_preview_agenda(),
        "drawable-nodpi",
        "widget_preview_agenda.png",
    )
    save_raw(
        make_widget_preview_two_months(),
        "drawable-nodpi",
        "widget_preview_two_months.png",
    )

    preview = make_squircle(base, border_color=PREVIEW_BORDER, border_width=2)
    preview_path = os.path.join(BASE_DIR, "..", "icon-preview.png")
    preview.resize((512, 512), Image.LANCZOS).save(preview_path)
    print("icons generated")


if __name__ == "__main__":
    main()
