# Aquí está el criterio para saber si una zona es de gravedad alta, media o baja.
# La idea es que siempre se pueda explicar el "por qué".
#
#  Criterio                          Alta                    Media         Baja
#  Personas afectadas                más de 100              21 a 100      20 o menos
#  Heridos/desaparecidos/fallecidos  desaparecidos o muertos solo heridos  ninguno
#  Recursos cubiertos                menos del 50 %          50 % a 80 %   más del 80 %
#
# La zona se queda con el nivel MÁS ALTO de los tres.
# La emergencia se queda con el nivel de su zona más grave.

NIVELES = {"baja": 1, "media": 2, "alta": 3}

CRITERIOS = [
    {"nombre": "Personas afectadas", "alta": "Más de 100", "media": "De 21 a 100", "baja": "20 o menos"},
    {"nombre": "Heridos, desaparecidos o fallecidos", "alta": "Hay desaparecidos o fallecidos",
     "media": "Solo hay heridos", "baja": "Ninguno"},
    {"nombre": "Recursos cubiertos", "alta": "Menos del 50 %", "media": "Del 50 % al 80 %", "baja": "Más del 80 %"},
]

REGLA = "La zona toma el nivel más alto que cumpla en cualquiera de los criterios."


def porcentaje_recursos(disponibles, requeridos):
    if not requeridos:
        return 100
    return round(disponibles * 100 / requeridos)


def calcular_gravedad(personas, heridos, desaparecidos, fallecidos, disponibles, requeridos):
    """Devuelve (nivel, motivos). Los motivos son las razones que llevaron a ese nivel."""
    revisiones = []  # (nivel, texto)

    # 1. personas afectadas
    if personas > 100:
        revisiones.append(("alta", f"{personas} personas afectadas (más de 100)"))
    elif personas > 20:
        revisiones.append(("media", f"{personas} personas afectadas (entre 21 y 100)"))
    else:
        revisiones.append(("baja", f"{personas} personas afectadas (20 o menos)"))

    # 2. víctimas
    if desaparecidos > 0 or fallecidos > 0:
        partes = []
        if desaparecidos:
            partes.append(f"{desaparecidos} personas desaparecidas")
        if fallecidos:
            partes.append(f"{fallecidos} personas fallecidas")
        revisiones.append(("alta", " y ".join(partes)))
    elif heridos > 0:
        revisiones.append(("media", f"{heridos} personas heridas"))
    else:
        revisiones.append(("baja", "No hay heridos, desaparecidos ni fallecidos"))

    # 3. recursos
    pct = porcentaje_recursos(disponibles, requeridos)
    if pct < 50:
        revisiones.append(("alta", f"Solo el {pct} % de los recursos cubiertos"))
    elif pct <= 80:
        revisiones.append(("media", f"{pct} % de los recursos cubiertos"))
    else:
        revisiones.append(("baja", f"{pct} % de los recursos cubiertos"))

    nivel = max(revisiones, key=lambda r: NIVELES[r[0]])[0]
    motivos = [texto for n, texto in revisiones if n == nivel]
    return nivel, motivos


def gravedad_zona(zona):
    return calcular_gravedad(
        zona.personas_afectadas, zona.heridos, zona.desaparecidos, zona.fallecidos,
        zona.recursos_disponibles, zona.recursos_requeridos,
    )


def gravedad_emergencia(emergencia):
    """La emergencia toma el nivel de su zona más grave."""
    if not emergencia.zonas:
        return "baja", ["Todavía no hay zonas afectadas registradas"]

    peor_zona, peor_nivel, peores_motivos = None, "baja", []
    for z in emergencia.zonas:
        nivel, motivos = gravedad_zona(z)
        if peor_zona is None or NIVELES[nivel] > NIVELES[peor_nivel]:
            peor_zona, peor_nivel, peores_motivos = z, nivel, motivos

    motivos = [f"La zona más grave es {peor_zona.nombre}"] + peores_motivos
    return peor_nivel, motivos


def motivo_corto(nivel, motivos):
    """Frase corta para mostrar debajo de cada tarjeta en las listas."""
    if nivel == "baja":
        return "Baja: pocos afectados y recursos cubiertos"
    # el primer motivo que no sea el de "la zona más grave"
    razon = next((m for m in motivos if not m.startswith("La zona")), motivos[0])
    return f"{nivel.capitalize()} porque: {razon[0].lower()}{razon[1:]}"
