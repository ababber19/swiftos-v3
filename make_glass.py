from PIL import Image, ImageDraw
import sys, os

WIDTH, HEIGHT = 384, 216
RADIUS = 34

def make_glass_card(icon_path, output_path, icon_size=120):
    card = Image.new("RGBA", (WIDTH, HEIGHT), (0, 0, 0, 0))
    draw = ImageDraw.Draw(card)

    # Dark navy gradient matching GlassArtwork.java colors
    # LinearGradient: top-left #414C61 -> center #1D2A40 -> bottom-right #1C2945
    for y in range(HEIGHT):
        for x in range(WIDTH):
            t = (x / WIDTH + y / HEIGHT) / 2.0
            if t < 0.5:
                t2 = t * 2
                r = int(0x41 + (0x1D - 0x41) * t2)
                g = int(0x4C + (0x2A - 0x4C) * t2)
                b = int(0x61 + (0x40 - 0x61) * t2)
            else:
                t2 = (t - 0.5) * 2
                r = int(0x1D + (0x1C - 0x1D) * t2)
                g = int(0x2A + (0x29 - 0x2A) * t2)
                b = int(0x40 + (0x45 - 0x40) * t2)
            card.putpixel((x, y), (r, g, b, 255))

    # Round corners by masking
    mask = Image.new("L", (WIDTH, HEIGHT), 0)
    mask_draw = ImageDraw.Draw(mask)
    mask_draw.rounded_rectangle([0, 0, WIDTH - 1, HEIGHT - 1], radius=RADIUS, fill=255)
    card.putalpha(mask)

    # Load and resize icon
    icon = Image.open(icon_path).convert("RGBA")
    aspect = icon.width / icon.height
    if aspect >= 1:
        new_w = icon_size
        new_h = int(icon_size / aspect)
    else:
        new_h = icon_size
        new_w = int(icon_size * aspect)
    icon = icon.resize((new_w, new_h), Image.LANCZOS)

    # Center icon on card
    x = (WIDTH - new_w) // 2
    y = (HEIGHT - new_h) // 2
    card.paste(icon, (x, y), icon)

    card.save(output_path, "PNG")
    print(f"Saved {output_path} ({WIDTH}x{HEIGHT}, icon {new_w}x{new_h})")

if __name__ == "__main__":
    icon_path = sys.argv[1]
    output_path = sys.argv[2]
    icon_size = int(sys.argv[3]) if len(sys.argv) > 3 else 120
    make_glass_card(icon_path, output_path, icon_size)
