import os
import math
from PIL import Image, ImageDraw, ImageFont

# ================= CONFIGURACIÓN =================
CARPETA_BASE = "."  # Carpeta actual (src/img/piezas)
CARPETA_SALIDA = "spritesheets_neochess"
COLOR_FONDO = (173, 216, 230, 255)  # Celeste claro
COLOR_BORDE = (100, 149, 237, 255)  # Borde de celda
COLOR_TEXTO = (15, 23, 42, 255)     # Texto principal oscuro
COLOR_ARCHIVO = (51, 65, 85, 255)   # Texto secundario (nombre archivo)

COLUMNAS = 7
TAM_SPRITE = 180
ANCHO_CELDA = 240
ALTO_CELDA = 260
MARGEN_EXTERIOR = 30
# =================================================

def obtener_fuente(tamano):
    rutas = [
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf",
        "/usr/share/fonts/truetype/freefont/FreeSansBold.ttf"
    ]
    for ruta in rutas:
        if os.path.exists(ruta):
            return ImageFont.truetype(ruta, tamano)
    return ImageFont.load_default()

def formatear_nombre(nombre_archivo):
    base = os.path.splitext(nombre_archivo)[0]
    for sufijo in ["_blanco", "_blanca", "_negro", "_negra"]:
        if base.endswith(sufijo):
            base = base[:-len(sufijo)]
            break
    return base.replace("_", " ").capitalize()

def crear_hoja(lista_archivos, ruta_tema, ruta_destino, nombre_salida):
    if not lista_archivos:
        return

    total = len(lista_archivos)
    cols = min(COLUMNAS, total)
    filas = math.ceil(total / cols)

    ancho_img = MARGEN_EXTERIOR * 2 + cols * ANCHO_CELDA
    alto_img = MARGEN_EXTERIOR * 2 + filas * ALTO_CELDA

    lienzo = Image.new("RGBA", (ancho_img, alto_img), COLOR_FONDO)
    draw = ImageDraw.Draw(lienzo)

    fuente_titulo = obtener_fuente(16)
    fuente_archivo = obtener_fuente(12)

    for idx, archivo in enumerate(lista_archivos, start=1):
        fila = (idx - 1) // cols
        col = (idx - 1) % cols

        x0 = MARGEN_EXTERIOR + col * ANCHO_CELDA
        y0 = MARGEN_EXTERIOR + fila * ALTO_CELDA
        x1 = x0 + ANCHO_CELDA
        y1 = y0 + ALTO_CELDA

        draw.rectangle([x0 + 4, y0 + 4, x1 - 4, y1 - 4], outline=COLOR_BORDE, width=2)

        ruta_pieza = os.path.join(ruta_tema, archivo)
        with Image.open(ruta_pieza) as img:
            img = img.convert("RGBA")
            img.thumbnail((TAM_SPRITE, TAM_SPRITE), Image.Resampling.LANCZOS)
            px = x0 + (ANCHO_CELDA - img.width) // 2
            py = y0 + 15 + (TAM_SPRITE - img.height) // 2
            lienzo.paste(img, (px, py), img)

        etiqueta_principal = f"{idx}- {formatear_nombre(archivo)}"
        bbox1 = draw.textbbox((0, 0), etiqueta_principal, font=fuente_titulo)
        w1 = bbox1[2] - bbox1[0]
        tx1 = x0 + (ANCHO_CELDA - w1) // 2
        ty1 = y0 + TAM_SPRITE + 22
        draw.text((tx1, ty1), etiqueta_principal, fill=COLOR_TEXTO, font=fuente_titulo)

        bbox2 = draw.textbbox((0, 0), archivo, font=fuente_archivo)
        w2 = bbox2[2] - bbox2[0]
        tx2 = x0 + (ANCHO_CELDA - w2) // 2
        ty2 = ty1 + 22
        draw.text((tx2, ty2), archivo, fill=COLOR_ARCHIVO, font=fuente_archivo)

    os.makedirs(ruta_destino, exist_ok=True)
    ruta_final = os.path.join(ruta_destino, nombre_salida)
    lienzo.save(ruta_final, "PNG")
    print(f"[OK] {ruta_final} ({total} piezas)")

def main():
    for carpeta in sorted(os.listdir(CARPETA_BASE)):
        ruta_tema = os.path.join(CARPETA_BASE, carpeta)
        if not os.path.isdir(ruta_tema) or carpeta == CARPETA_SALIDA:
            continue

        nombres = sorted([
            f for f in os.listdir(ruta_tema)
            if f.lower().endswith((".webp", ".png", ".jpg", ".jpeg"))
        ])

        if not nombres:
            continue

        print(f"\nProcesando tema: {carpeta}...")
        blancas = [f for f in nombres if "_blanco" in f.lower() or "_blanca" in f.lower()]
        negras = [f for f in nombres if "_negro" in f.lower() or "_negra" in f.lower()]
        neutrales = [f for f in nombres if f not in blancas and f not in negras]

        destino_tema = os.path.join(CARPETA_SALIDA, carpeta)
        crear_hoja(blancas, ruta_tema, destino_tema, "hoja_blancas.png")
        crear_hoja(negras, ruta_tema, destino_tema, "hoja_negras.png")
        crear_hoja(neutrales, ruta_tema, destino_tema, "hoja_neutrales.png")

if __name__ == "__main__":
    main()
