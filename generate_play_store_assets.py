import os
import math
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageOps

# Ensure directories exist
PHONE_DIR = "play_store_assets/phone"
COMPUTER_DIR = "play_store_assets/computer"
ARTIFACTS_DIR = os.environ.get("PLAY_STORE_OUTPUT_DIR", "play_store_assets/output")
os.makedirs(ARTIFACTS_DIR, exist_ok=True)

os.makedirs(PHONE_DIR, exist_ok=True)
os.makedirs(COMPUTER_DIR, exist_ok=True)

# Helper for loading fonts
def get_font(size, bold=False):
    font_path = "C:/Windows/Fonts/segoeuib.ttf" if bold else "C:/Windows/Fonts/segoeui.ttf"
    if not os.path.exists(font_path):
        font_path = "C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf"
    return ImageFont.truetype(font_path, int(size))

# Colors
C_DARK_BG_TOP = (11, 9, 20)
C_DARK_BG_BOT = (22, 17, 41)
C_CCTV_BG_TOP = (6, 14, 23)
C_CCTV_BG_BOT = (15, 29, 43)

C_PURPLE_PRIMARY = (139, 119, 214)
C_PURPLE_SOFT = (167, 139, 250)
C_PURPLE_LIGHT = (230, 225, 249)
C_PURPLE_SURFACE = (26, 22, 40)
C_PURPLE_SURFACE_VAR = (37, 34, 52)

C_CYAN_PRIMARY = (0, 180, 216)
C_CYAN_SURFACE = (18, 31, 43)

C_GOLD = (255, 179, 0)
C_GREEN = (34, 197, 94)
C_WHITE = (255, 255, 255)
C_LIGHT_TXT = (224, 224, 224)
C_MUTED_TXT = (160, 160, 180)

# Load Mascot image if available
MASCOT_PATH = "app/src/main/res/drawable/ic_launcher_foreground.jpg"
mascot_img = None
if os.path.exists(MASCOT_PATH):
    try:
        mascot_img = Image.open(MASCOT_PATH).convert("RGBA")
    except Exception as e:
        print(f"Could not load mascot image: {e}")

def create_gradient_background(width, height, color_top, color_bot):
    bg = Image.new("RGBA", (width, height))
    draw = ImageDraw.Draw(bg)
    for y in range(height):
        r = int(color_top[0] + (color_bot[0] - color_top[0]) * (y / height))
        g = int(color_top[1] + (color_bot[1] - color_top[1]) * (y / height))
        b = int(color_top[2] + (color_bot[2] - color_top[2]) * (y / height))
        draw.line([(0, y), (width, y)], fill=(r, g, b, 255))

    # Add ambient radial glow in the center/behind phone
    glow = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    glow_draw = ImageDraw.Draw(glow)
    cx, cy = width // 2, int(height * 0.55)
    max_r = int(min(width, height) * 0.45)
    for r in range(max_r, 0, -8):
        alpha = int(35 * (1 - r / max_r))
        glow_draw.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(139, 119, 214, alpha))
    bg = Image.alpha_composite(bg, glow)
    return bg

def draw_chilean_flag(draw, x, y, width, height):
    # Chilean Flag: top left blue square with white star, top right white, bottom red
    square_size = height // 2
    # Top white bar
    draw.rectangle([x, y, x + width, y + square_size], fill=(255, 255, 255, 255))
    # Bottom red bar
    draw.rectangle([x, y + square_size, x + width, y + height], fill=(213, 43, 30, 255))
    # Blue square
    draw.rectangle([x, y, x + square_size, y + square_size], fill=(0, 57, 166, 255))

    # White star in blue square center
    scx = x + square_size / 2
    scy = y + square_size / 2
    r_outer = square_size * 0.35
    r_inner = r_outer * 0.4
    points = []
    for i in range(10):
        angle = i * math.pi / 5 - math.pi / 2
        r = r_outer if i % 2 == 0 else r_inner
        px = scx + r * math.cos(angle)
        py = scy + r * math.sin(angle)
        points.append((px, py))
    draw.polygon(points, fill=(255, 255, 255, 255))

def draw_rounded_rect(draw, bbox, radius, fill=None, outline=None, width=1):
    draw.rounded_rectangle(bbox, radius=radius, fill=fill, outline=outline, width=width)

def render_app_screen_content(screen_type, screen_w, screen_h):
    # Render phone internal display screen (e.g. 380x680)
    img = Image.new("RGBA", (screen_w, screen_h), (15, 13, 21, 255) if screen_type != "cctv" else (10, 20, 29, 255))
    draw = ImageDraw.Draw(img)

    accent_color = C_CYAN_PRIMARY if screen_type == "cctv" else C_PURPLE_PRIMARY
    surface_color = C_CYAN_SURFACE if screen_type == "cctv" else C_PURPLE_SURFACE

    # 1. Status Bar
    font_status = get_font(11, bold=True)
    draw.text((16, 8), "9:41", font=font_status, fill=C_WHITE)
    draw.text((screen_w - 45, 8), "100%", font=font_status, fill=C_MUTED_TXT)

    # 2. App Top Bar
    draw.ellipse([16, 32, 38, 54], fill=accent_color)
    draw.text((22, 34), "🛡️" if screen_type != "cctv" else "🎥", font=get_font(13), fill=C_WHITE)
    draw.text((46, 34), "OS-10 SEGURIDAD", font=get_font(13, bold=True), fill=C_WHITE)
    draw.text((screen_w - 36, 34), "⚙️", font=get_font(14), fill=accent_color)

    y_offset = 68

    if screen_type == "home":
        # Mode selector pill
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 34], radius=10, fill=surface_color)
        draw_rounded_rect(draw, [20, y_offset + 4, screen_w//2 - 4, y_offset + 30], radius=8, fill=accent_color)
        draw.text((36, y_offset + 9), "OS-10", font=get_font(11, bold=True), fill=C_WHITE)
        draw.text((screen_w//2 + 20, y_offset + 9), "Módulo CCTV", font=get_font(11), fill=C_MUTED_TXT)
        y_offset += 46

        # Hero Card: Simulacro de examen
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 120], radius=16, fill=surface_color, outline=accent_color, width=1)
        draw.text((32, y_offset + 14), "🛡️", font=get_font(22), fill=accent_color)
        draw.text((68, y_offset + 14), "Simulacro de examen OS-10", font=get_font(15, bold=True), fill=C_WHITE)
        draw.text((68, y_offset + 36), "60 Preguntas V/F • Ley 21.659", font=get_font(11), fill=C_LIGHT_TXT)

        draw_rounded_rect(draw, [32, y_offset + 64, screen_w - 32, y_offset + 104], radius=10, fill=accent_color)
        draw.text((screen_w//2 - 50, y_offset + 74), "INICIAR SIMULACRO", font=get_font(11, bold=True), fill=C_WHITE)
        y_offset += 134

        # Cuestionario Exprés Card
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 80], radius=14, fill=surface_color)
        draw.text((30, y_offset + 16), "⚡", font=get_font(20), fill=C_GOLD)
        draw.text((62, y_offset + 16), "Cuestionario Exprés", font=get_font(13, bold=True), fill=C_WHITE)
        draw.text((62, y_offset + 36), "15 Preguntas para repaso rápido", font=get_font(11), fill=C_MUTED_TXT)
        y_offset += 92

        # Survival Challenge Card
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 80], radius=14, fill=surface_color)
        draw.text((30, y_offset + 16), "🏆", font=get_font(20), fill=C_GOLD)
        draw.text((62, y_offset + 16), "Modo Supervivencia", font=get_font(13, bold=True), fill=C_WHITE)
        draw.text((62, y_offset + 36), "Racha Actual: 18 aciertos seguidos", font=get_font(11), fill=C_GOLD)

    elif screen_type == "quiz":
        # Progress & Score
        draw.text((16, y_offset), "Pregunta 12 de 60", font=get_font(11, bold=True), fill=C_LIGHT_TXT)
        draw.text((screen_w - 75, y_offset), "Nota: 6.8", font=get_font(12, bold=True), fill=C_GREEN)
        y_offset += 20

        # Progress Bar
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 8], radius=4, fill=(40, 35, 55, 255))
        draw_rounded_rect(draw, [16, y_offset, 16 + int((screen_w-32)*0.4), y_offset + 8], radius=4, fill=accent_color)
        y_offset += 20

        # Question Card
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 110], radius=14, fill=surface_color)
        q_text = "¿La Ley 21.659 exige que los guardias de\nseguridad cuenten con curso de formación\nvigente certificado por OS-10?"
        draw.text((28, y_offset + 16), q_text, font=get_font(12, bold=True), fill=C_WHITE, spacing=4)
        y_offset += 124

        # Option True (Selected Correct)
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 48], radius=12, fill=C_GREEN)
        draw.text((32, y_offset + 14), "VERDADERO", font=get_font(12, bold=True), fill=C_WHITE)
        draw.text((screen_w - 48, y_offset + 14), "✓", font=get_font(14, bold=True), fill=C_WHITE)
        y_offset += 58

        # Option False
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 48], radius=12, fill=surface_color, outline=(80, 70, 110, 255), width=1)
        draw.text((32, y_offset + 14), "FALSO", font=get_font(12, bold=True), fill=C_MUTED_TXT)
        y_offset += 66

        # Explanation Box
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 100], radius=12, fill=(20, 50, 30, 255), outline=C_GREEN, width=1)
        draw.text((28, y_offset + 12), "¡CORRECTO! (Base Legal)", font=get_font(11, bold=True), fill=C_GREEN)
        exp_text = "La Ley 21.659 y la normativa OS-10 de Carabineros\nestablecen la capacitación obligatoria y acreditación\npara todo personal de seguridad privada."
        draw.text((28, y_offset + 32), exp_text, font=get_font(10), fill=C_LIGHT_TXT, spacing=3)

    elif screen_type == "survival":
        # Trophy Header
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 110], radius=16, fill=surface_color, outline=C_GOLD, width=1)
        draw.text((screen_w//2 - 18, y_offset + 14), "🏆", font=get_font(32))
        draw.text((screen_w//2 - 65, y_offset + 54), "RACHA ACTUAL: 18", font=get_font(14, bold=True), fill=C_WHITE)
        draw.text((screen_w//2 - 80, y_offset + 78), "Racha Máxima Histórica: 24 aciertos", font=get_font(10), fill=C_GOLD)
        y_offset += 126

        # Question Card
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 100], radius=14, fill=surface_color)
        draw.text((28, y_offset + 16), "¿Las empresas de seguridad privada deben\ncontar con autorización previa de la autoridad\nfiscalizadora OS-10?", font=get_font(12, bold=True), fill=C_WHITE, spacing=4)
        y_offset += 116

        # Big Buttons
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 52], radius=12, fill=accent_color)
        draw.text((screen_w//2 - 40, y_offset + 16), "VERDADERO", font=get_font(13, bold=True), fill=C_WHITE)
        y_offset += 62

        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 52], radius=12, fill=surface_color, outline=(80, 70, 110, 255), width=1)
        draw.text((screen_w//2 - 24, y_offset + 16), "FALSO", font=get_font(13, bold=True), fill=C_MUTED_TXT)

    elif screen_type == "glossary":
        # Search Box
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 42], radius=12, fill=surface_color, outline=accent_color, width=1)
        draw.text((28, y_offset + 11), "🔍  Directiva de Funcionamiento", font=get_font(11), fill=C_WHITE)
        y_offset += 54

        # Glossary Item 1
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 115], radius=14, fill=surface_color)
        draw.text((28, y_offset + 14), "Directiva de Funcionamiento", font=get_font(13, bold=True), fill=accent_color)
        item1 = "Documento legal que detalla las medidas de seguridad,\npersonal, horarios y elementos de protección que\nimplementa una entidad obligada o empresa."
        draw.text((28, y_offset + 38), item1, font=get_font(10), fill=C_LIGHT_TXT, spacing=3)
        y_offset += 128

        # Glossary Item 2
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 105], radius=14, fill=surface_color)
        draw.text((28, y_offset + 14), "Prefectura OS-10", font=get_font(13, bold=True), fill=accent_color)
        item2 = "Unidad especial de Carabineros de Chile encargada de\nla fiscalización y control de la seguridad privada a\nnivel nacional según Ley 21.659."
        draw.text((28, y_offset + 38), item2, font=get_font(10), fill=C_LIGHT_TXT, spacing=3)

    elif screen_type == "flashcards":
        draw.text((16, y_offset), "Tarjeta 5 de 40", font=get_font(11, bold=True), fill=C_LIGHT_TXT)
        draw.text((screen_w - 85, y_offset), "Ley 21.659", font=get_font(11, bold=True), fill=accent_color)
        y_offset += 20

        # Card Flip Graphic
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 210], radius=18, fill=surface_color, outline=accent_color, width=2)
        draw.text((32, y_offset + 24), "CONCEPTO CLAVE", font=get_font(10, bold=True), fill=C_GOLD)
        fc_text = "¿Cuál es el rol principal de las\nEntidades Obligadas según la nueva\nLey 21.659 de Seguridad Privada?"
        draw.text((32, y_offset + 54), fc_text, font=get_font(13, bold=True), fill=C_WHITE, spacing=4)

        draw_rounded_rect(draw, [screen_w//2 - 60, y_offset + 150, screen_w//2 + 60, y_offset + 186], radius=10, fill=accent_color)
        draw.text((screen_w//2 - 45, y_offset + 160), "Ver Respuesta 🔄", font=get_font(10, bold=True), fill=C_WHITE)
        y_offset += 226

        # Self Evaluation Buttons
        draw.text((16, y_offset), "¿Qué tan bien te lo sabías?", font=get_font(11, bold=True), fill=C_MUTED_TXT)
        y_offset += 20
        bw = (screen_w - 48) // 3
        draw_rounded_rect(draw, [16, y_offset, 16 + bw, y_offset + 40], radius=10, fill=(180, 50, 50, 255))
        draw.text((28, y_offset + 12), "Difícil", font=get_font(10, bold=True), fill=C_WHITE)

        draw_rounded_rect(draw, [24 + bw, y_offset, 24 + 2*bw, y_offset + 40], radius=10, fill=surface_color)
        draw.text((32 + bw, y_offset + 12), "Normal", font=get_font(10, bold=True), fill=C_WHITE)

        draw_rounded_rect(draw, [32 + 2*bw, y_offset, 32 + 3*bw, y_offset + 40], radius=10, fill=C_GREEN)
        draw.text((44 + 2*bw, y_offset + 12), "Fácil", font=get_font(10, bold=True), fill=C_WHITE)

    elif screen_type == "cctv":
        # CCTV Special Banner
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 95], radius=14, fill=surface_color, outline=C_CYAN_PRIMARY, width=1)
        draw.text((28, y_offset + 14), "🎥 Módulo Técnico CCTV", font=get_font(14, bold=True), fill=C_CYAN_PRIMARY)
        draw.text((28, y_offset + 38), "Sistemas de Videovigilancia, Monitoreo y\nGrabación DVR/NVR según normativa vigente.", font=get_font(10), fill=C_LIGHT_TXT, spacing=3)
        y_offset += 108

        # Topic 1
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 75], radius=12, fill=surface_color)
        draw.text((28, y_offset + 14), "1. Cámaras IP y Analógicas PTZ", font=get_font(12, bold=True), fill=C_WHITE)
        draw.text((28, y_offset + 36), "Lentes, resolución, visión nocturna e infrarrojos.", font=get_font(10), fill=C_MUTED_TXT)
        y_offset += 85

        # Topic 2
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 75], radius=12, fill=surface_color)
        draw.text((28, y_offset + 14), "2. Protocolos de Monitoreo Central", font=get_font(12, bold=True), fill=C_WHITE)
        draw.text((28, y_offset + 36), "Procedimientos de alerta y respuesta rápida.", font=get_font(10), fill=C_MUTED_TXT)
        y_offset += 85

        # Topic 3
        draw_rounded_rect(draw, [16, y_offset, screen_w - 16, y_offset + 75], radius=12, fill=surface_color)
        draw.text((28, y_offset + 14), "3. Grabación y Custodia de Video", font=get_font(12, bold=True), fill=C_WHITE)
        draw.text((28, y_offset + 36), "Plazos legales de almacenamiento de imágenes.", font=get_font(10), fill=C_MUTED_TXT)

    # Bottom Navigation Bar
    nav_y = screen_h - 48
    draw.rectangle([0, nav_y, screen_w, screen_h], fill=(12, 10, 18, 255) if screen_type != "cctv" else (8, 16, 24, 255))
    nav_items = [("🏠", "Inicio"), ("📝", "Simulacro"), ("📚", "Estudio"), ("👤", "Perfil")]
    item_w = screen_w // 4
    for idx, (icon, label) in enumerate(nav_items):
        cx = idx * item_w + item_w // 2
        col = accent_color if idx == (0 if screen_type in ["home", "quiz"] else 2) else C_MUTED_TXT
        draw.text((cx - 8, nav_y + 6), icon, font=get_font(12), fill=col)
        draw.text((cx - 12, nav_y + 26), label, font=get_font(8), fill=col)

    return img

def render_phone_mockup(screen_img, scale=1.0):
    sw, sh = screen_img.size
    border_w = 12
    mw, mh = sw + 2 * border_w, sh + 2 * border_w + 16
    pad = 16
    full_w, full_h = mw + 2 * pad, mh + 2 * pad

    shadow = Image.new("RGBA", (full_w, full_h), (0, 0, 0, 0))
    s_draw = ImageDraw.Draw(shadow)
    s_draw.rounded_rectangle([pad + 4, pad + 6, pad + mw + 4, pad + mh + 6], radius=32, fill=(0, 0, 0, 160))
    shadow = shadow.filter(ImageFilter.GaussianBlur(8))

    mockup = Image.new("RGBA", (full_w, full_h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(mockup)
    draw_rounded_rect(draw, [pad, pad, pad + mw, pad + mh], radius=30, fill=(35, 30, 48, 255), outline=(139, 119, 214, 200), width=2)
    draw_rounded_rect(draw, [pad + 2, pad + 2, pad + mw - 2, pad + mh - 2], radius=28, fill=(18, 15, 26, 255))

    draw_rounded_rect(draw, [pad + mw//2 - 25, pad + 6, pad + mw//2 + 25, pad + 12], radius=3, fill=(40, 35, 55, 255))

    screen_mask = Image.new("L", (sw, sh), 0)
    sm_draw = ImageDraw.Draw(screen_mask)
    sm_draw.rounded_rectangle([0, 0, sw, sh], radius=20, fill=255)

    mockup.paste(screen_img, (pad + border_w, pad + border_w + 8), screen_mask)

    res = Image.alpha_composite(shadow, mockup)
    if scale != 1.0:
        res = res.resize((int(res.width * scale), int(res.height * scale)), Image.Resampling.LANCZOS)
    return res

# Configuration for 6 Phone Screenshots
PHONE_CONFIGS = [
    {
        "filename": "screenshot_phone_1.png",
        "badge": "100% GRATIS Y LIBRE",
        "title": "TEST GUARDIA OS-10\nLEY 21.659 SEGURIDAD PRIVADA",
        "subtitle": "Sin registros ni cobros. Prepara tu examen gratis.",
        "screen_type": "home",
        "cctv": False
    },
    {
        "filename": "screenshot_phone_2.png",
        "badge": "CORRECCIÓN INSTANTÁNEA",
        "title": "SIMULACRO Y EVALUACIÓN\nRESPUESTAS CON EXPLICACIÓN",
        "subtitle": "Feedback de respuestas con base legal al instante.",
        "screen_type": "quiz",
        "cctv": False
    },
    {
        "filename": "screenshot_phone_3.png",
        "badge": "DESAFÍO Y RACHAS",
        "title": "MODO SUPERVIVENCIA\nPON A PRUEBA TUS LÍMITES",
        "subtitle": "Rachas de respuestas correctas sin fallar.",
        "screen_type": "survival",
        "cctv": False
    },
    {
        "filename": "screenshot_phone_4.png",
        "badge": "ESTUDIO COMPLETO",
        "title": "GLOSARIO Y MATERIAL LEY 21.659\nTODO LO QUE NECESITAS SABER",
        "subtitle": "Términos legales explicados de forma clara y directa.",
        "screen_type": "glossary",
        "cctv": False
    },
    {
        "filename": "screenshot_phone_5.png",
        "badge": "REPASO ÁGIL FLASHCARDS",
        "title": "TARJETAS DE ESTUDIO\nMEMORIZACIÓN RÁPIDA",
        "subtitle": "Memoriza artículos clave y conceptos importantes.",
        "screen_type": "flashcards",
        "cctv": False
    },
    {
        "filename": "screenshot_phone_6.png",
        "badge": "ESPECIALIZACIÓN TÉCNICA",
        "title": "MÓDULO CCTV & VIDEOVIGILANCIA\nNORMATIVA Y MONITOREO",
        "subtitle": "Cámaras IP, grabadores DVR/NVR y procedimientos.",
        "screen_type": "cctv",
        "cctv": True
    }
]

def generate_phone_screenshots():
    print("Generating Phone Screenshots (1080 x 1920)...")
    W, H = 1080, 1920

    for cfg in PHONE_CONFIGS:
        top_col = C_CCTV_BG_TOP if cfg["cctv"] else C_DARK_BG_TOP
        bot_col = C_CCTV_BG_BOT if cfg["cctv"] else C_DARK_BG_BOT
        accent_col = C_CYAN_PRIMARY if cfg["cctv"] else C_PURPLE_PRIMARY

        base = create_gradient_background(W, H, top_col, bot_col)
        draw = ImageDraw.Draw(base)

        # Chilean flag accent top right
        flag_w, flag_h = 120, 72
        draw_chilean_flag(draw, W - flag_w - 40, 40, flag_w, flag_h)

        # Top Header Container Card
        draw_rounded_rect(draw, [50, 120, W - 50, 410], radius=28, fill=(30, 25, 45, 230) if not cfg["cctv"] else (18, 32, 46, 230), outline=accent_col, width=2)

        # Badge Pill
        draw_rounded_rect(draw, [W//2 - 130, 140, W//2 + 130, 180], radius=12, fill=accent_col)
        draw.text((W//2 - 110, 150), cfg["badge"], font=get_font(13, bold=True), fill=C_WHITE)

        # Title
        draw.text((W//2, 240), cfg["title"], font=get_font(24, bold=True), fill=C_WHITE, anchor="mm", align="center", spacing=8)

        # Subtitle
        draw.text((W//2, 360), cfg["subtitle"], font=get_font(16), fill=C_PURPLE_LIGHT if not cfg["cctv"] else C_LIGHT_TXT, anchor="mm", align="center")

        # Phone Screen & Frame
        screen_w, screen_h = 480, 880
        app_screen = render_app_screen_content(cfg["screen_type"], screen_w, screen_h)
        mockup = render_phone_mockup(app_screen)

        mx = (W - mockup.width) // 2
        my = 440
        base.paste(mockup, (mx, my), mockup)

        # Mascot character overlay near header if available
        if mascot_img is not None:
            m_size = 140
            m_cropped = mascot_img.resize((m_size, m_size), Image.Resampling.LANCZOS)
            m_mask = Image.new("L", (m_size, m_size), 0)
            mdraw = ImageDraw.Draw(m_mask)
            mdraw.ellipse([0, 0, m_size, m_size], fill=255)

            # Draw glow ring behind mascot
            draw.ellipse([50, 40, 50 + m_size, 40 + m_size], outline=accent_col, width=3)
            base.paste(m_cropped, (50, 40), m_mask)

        # Bottom Feature Highlights
        b_y = H - 120
        draw_rounded_rect(draw, [50, b_y, W - 50, b_y + 70], radius=18, fill=(20, 17, 32, 230), outline=accent_col, width=1)

        highlights = [("📖 Glosario", "Términos Clave"), ("🃏 Tarjetas", "Memorización"), ("📜 Ley 21.659", "Actualizado")]
        col_w = (W - 100) // 3
        for idx, (h_title, h_sub) in enumerate(highlights):
            cx = 50 + idx * col_w + col_w // 2
            draw.text((cx, b_y + 20), h_title, font=get_font(13, bold=True), fill=C_WHITE, anchor="mm")
            draw.text((cx, b_y + 44), h_sub, font=get_font(11), fill=C_MUTED_TXT, anchor="mm")

        out_path = os.path.join(PHONE_DIR, cfg["filename"])
        base.save(out_path, "PNG")

        # Copy to artifacts directory
        artifact_out = os.path.join(ARTIFACTS_DIR, cfg["filename"])
        base.save(artifact_out, "PNG")
        print(f"Saved: {out_path}")

def generate_computer_screenshots():
    print("Generating Computer Screenshots (1920 x 1080)...")
    W, H = 1920, 1080

    for idx, cfg in enumerate(PHONE_CONFIGS):
        fn = f"screenshot_computer_{idx+1}.png"
        top_col = C_CCTV_BG_TOP if cfg["cctv"] else C_DARK_BG_TOP
        bot_col = C_CCTV_BG_BOT if cfg["cctv"] else C_DARK_BG_BOT
        accent_col = C_CYAN_PRIMARY if cfg["cctv"] else C_PURPLE_PRIMARY

        base = create_gradient_background(W, H, top_col, bot_col)
        draw = ImageDraw.Draw(base)

        # Chilean flag accent
        flag_w, flag_h = 140, 84
        draw_chilean_flag(draw, 100, 70, flag_w, flag_h)

        # Left Side: Marketing Content & Features
        left_x = 100
        y_curr = 180

        # Badge Pill
        draw_rounded_rect(draw, [left_x, y_curr, left_x + 280, y_curr + 42], radius=14, fill=accent_col)
        draw.text((left_x + 20, y_curr + 10), cfg["badge"], font=get_font(15, bold=True), fill=C_WHITE)
        y_curr += 65

        # Main Title
        draw.text((left_x, y_curr), cfg["title"], font=get_font(34, bold=True), fill=C_WHITE, spacing=10)
        y_curr += 120

        # Subtitle
        draw.text((left_x, y_curr), cfg["subtitle"], font=get_font(20), fill=C_PURPLE_LIGHT if not cfg["cctv"] else C_LIGHT_TXT)
        y_curr += 70

        # Feature Bullets List
        bullets = [
            "✓ Contenido 100% Gratis y Libre sin Registros ni Pagos",
            "✓ Actualizado a la Ley 21.659 de Seguridad Privada",
            "✓ Evaluación Instantánea con Explicación Legal de Respuestas",
            "✓ Modo Supervivencia, Glosario Técnico y Módulo CCTV"
        ]
        for b in bullets:
            draw.text((left_x, y_curr), b, font=get_font(17, bold=True), fill=C_WHITE)
            y_curr += 42

        # Mascot illustration box left bottom
        if mascot_img is not None:
            m_size = 200
            m_cropped = mascot_img.resize((m_size, m_size), Image.Resampling.LANCZOS)
            m_mask = Image.new("L", (m_size, m_size), 0)
            mdraw = ImageDraw.Draw(m_mask)
            mdraw.ellipse([0, 0, m_size, m_size], fill=255)

            draw.ellipse([left_x, H - 260, left_x + m_size, H - 260 + m_size], outline=accent_col, width=4)
            base.paste(m_cropped, (left_x, H - 260), m_mask)

            # Badge next to mascot
            draw_rounded_rect(draw, [left_x + m_size + 30, H - 210, left_x + m_size + 380, H - 140], radius=16, fill=(30, 25, 45, 230), outline=accent_col, width=1)
            draw.text((left_x + m_size + 50, H - 195), "Preparación examen OS-10", font=get_font(16, bold=True), fill=C_WHITE)
            draw.text((left_x + m_size + 50, H - 170), "Acreditada para Guardias en Chile", font=get_font(13), fill=C_GOLD)

        # Right Side: Phone Mockup Frame Display
        screen_w, screen_h = 440, 810
        app_screen = render_app_screen_content(cfg["screen_type"], screen_w, screen_h)
        mockup = render_phone_mockup(app_screen)

        mx = W - mockup.width - 150
        my = (H - mockup.height) // 2
        base.paste(mockup, (mx, my), mockup)

        out_path = os.path.join(COMPUTER_DIR, fn)
        base.save(out_path, "PNG")

        # Copy to artifacts directory
        artifact_out = os.path.join(ARTIFACTS_DIR, fn)
        base.save(artifact_out, "PNG")
        print(f"Saved: {out_path}")

if __name__ == "__main__":
    generate_phone_screenshots()
    generate_computer_screenshots()
    print("All Play Store screenshots generated successfully!")
