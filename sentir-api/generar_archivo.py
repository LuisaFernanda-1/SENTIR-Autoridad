# Crea el archivo del reporte (PDF o CSV) con la información de la emergencia.

import csv
import os
from fpdf import FPDF
from gravedad import gravedad_emergencia, gravedad_zona, porcentaje_recursos

CARPETA = "reportes_generados"
os.makedirs(CARPETA, exist_ok=True)


def datos_resumen(emergencia):
    zonas = emergencia.zonas
    return {
        "personas": sum(z.personas_afectadas for z in zonas),
        "heridos": sum(z.heridos for z in zonas),
        "desaparecidos": sum(z.desaparecidos for z in zonas),
        "fallecidos": sum(z.fallecidos for z in zonas),
        "viviendas": sum(z.viviendas_afectadas for z in zonas),
        "disponibles": sum(z.recursos_disponibles for z in zonas),
        "requeridos": sum(z.recursos_requeridos for z in zonas),
    }


def crear_pdf(reporte, emergencia, usuario):
    r = datos_resumen(emergencia)
    nivel, motivos = gravedad_emergencia(emergencia)

    pdf = FPDF()
    pdf.add_page()
    pdf.set_font("Helvetica", "B", 16)
    pdf.cell(0, 10, "SENTIR - " + reporte.tipo, new_x="LMARGIN", new_y="NEXT")
    pdf.set_font("Helvetica", "", 11)
    pdf.cell(0, 7, f"Emergencia: {emergencia.nombre} ({emergencia.municipio})", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(0, 7, f"Generado por: {usuario.nombre} - {usuario.entidad}", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(0, 7, f"Fecha: {reporte.fecha.strftime('%d/%m/%Y %H:%M')}", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(4)

    pdf.set_font("Helvetica", "B", 13)
    pdf.cell(0, 8, f"Gravedad: {nivel.upper()}", new_x="LMARGIN", new_y="NEXT")
    pdf.set_font("Helvetica", "", 11)
    for m in motivos:
        pdf.cell(0, 6, "  - " + m, new_x="LMARGIN", new_y="NEXT")
    pdf.ln(4)

    pdf.set_font("Helvetica", "B", 13)
    pdf.cell(0, 8, "Resumen", new_x="LMARGIN", new_y="NEXT")
    pdf.set_font("Helvetica", "", 11)
    lineas = [
        f"Zonas afectadas: {len(emergencia.zonas)} de {emergencia.zonas_monitoreadas}",
        f"Personas afectadas: {r['personas']} de {emergencia.personas_registradas} registradas",
        f"Heridos: {r['heridos']}   Desaparecidos: {r['desaparecidos']}   Fallecidos: {r['fallecidos']}",
        f"Viviendas afectadas: {r['viviendas']}",
        f"Recursos disponibles: {r['disponibles']} de {r['requeridos']} "
        f"({porcentaje_recursos(r['disponibles'], r['requeridos'])} %)",
    ]
    for l in lineas:
        pdf.cell(0, 6, l, new_x="LMARGIN", new_y="NEXT")

    if reporte.incluir_zonas:
        pdf.ln(4)
        pdf.set_font("Helvetica", "B", 13)
        pdf.cell(0, 8, "Detalle por zona", new_x="LMARGIN", new_y="NEXT")
        pdf.set_font("Helvetica", "B", 10)
        anchos = [45, 22, 25, 30, 68]
        for titulo, w in zip(["Zona", "Gravedad", "Personas", "Recursos", "Necesidades"], anchos):
            pdf.cell(w, 7, titulo, border=1)
        pdf.ln()
        pdf.set_font("Helvetica", "", 10)
        for z in emergencia.zonas:
            nivel_z, _ = gravedad_zona(z)
            fila = [z.nombre, nivel_z.capitalize(), str(z.personas_afectadas),
                    f"{z.recursos_disponibles} de {z.recursos_requeridos}", z.necesidades.replace(",", ", ")]
            for valor, w in zip(fila, anchos):
                pdf.cell(w, 7, valor, border=1)
            pdf.ln()

    ruta = os.path.join(CARPETA, f"reporte_{reporte.id}.pdf")
    pdf.output(ruta)
    return ruta


def crear_csv(reporte, emergencia):
    ruta = os.path.join(CARPETA, f"reporte_{reporte.id}.csv")
    with open(ruta, "w", newline="", encoding="utf-8-sig") as f:
        w = csv.writer(f, delimiter=";")
        w.writerow(["Emergencia", "Zona", "Gravedad", "Personas", "Heridos", "Desaparecidos",
                    "Fallecidos", "Viviendas", "Recursos disponibles", "Recursos requeridos", "Necesidades"])
        for z in emergencia.zonas:
            nivel, _ = gravedad_zona(z)
            w.writerow([emergencia.nombre, z.nombre, nivel, z.personas_afectadas, z.heridos, z.desaparecidos,
                        z.fallecidos, z.viviendas_afectadas, z.recursos_disponibles, z.recursos_requeridos,
                        z.necesidades])
    return ruta
