# Datos de ejemplo para que la app tenga algo que mostrar desde el primer momento.
# Se cargan solo si la base de datos está vacía.

import hashlib
from datetime import datetime, timedelta
from modelos import Usuario, Emergencia, Zona


def cifrar(clave):
    return hashlib.sha256(clave.encode()).hexdigest()


def cargar_datos(db):
    if db.query(Usuario).first():
        return  # ya hay datos

    ahora = datetime.now()

    db.add(Usuario(
        nombre="Coordinación CMGRD",
        entidad="Alcaldía de Ocaña",
        correo="gestion.riesgo@ocana.gov.co",
        clave=cifrar("sentir2026"),
    ))

    melissa = Emergencia(nombre="Huracán Melissa", tipo="huracan", municipio="Ocaña",
                         descripcion="Vientos fuertes y lluvias que afectan varios barrios del casco urbano",
                         direccion="Casco urbano", latitud=8.2400, longitud=-73.3560,
                         fecha_inicio=datetime(2026, 9, 20), zonas_monitoreadas=15, personas_registradas=3500)
    tejo = Emergencia(nombre="Inundación Río Tejo", tipo="inundacion", municipio="Ocaña",
                      descripcion="Desbordamiento del río Tejo por lluvias continuas",
                      direccion="Ribera del río Tejo", latitud=8.2370, longitud=-73.3465,
                      fecha_inicio=datetime(2026, 9, 18), zonas_monitoreadas=6, personas_registradas=400)
    esperanza = Emergencia(nombre="Deslizamiento La Esperanza", tipo="deslizamiento", municipio="Ocaña",
                           descripcion="Deslizamiento de tierra que bloquea la vía y afecta viviendas",
                           direccion="Vereda La Esperanza", latitud=8.2602, longitud=-73.3391,
                           fecha_inicio=datetime(2026, 9, 15), zonas_monitoreadas=3, personas_registradas=60)
    incendio = Emergencia(nombre="Incendio forestal Cerro Tamaco", tipo="incendio", municipio="Ocaña",
                          descripcion="Incendio de cobertura vegetal en el cerro",
                          direccion="Cerro Tamaco", latitud=8.2189, longitud=-73.3702,
                          fecha_inicio=datetime(2026, 9, 12), zonas_monitoreadas=2, personas_registradas=30)
    sismo = Emergencia(nombre="Sismo Zona Norte", tipo="sismo", municipio="Ocaña",
                       descripcion="Sismo de baja magnitud con daños menores",
                       direccion="Zona norte", latitud=8.2550, longitud=-73.3550,
                       fecha_inicio=datetime(2026, 8, 30), zonas_monitoreadas=4, personas_registradas=120,
                       activa=False)  # ya se cerró, no debe salir en la lista
    db.add_all([melissa, tejo, esperanza, incendio, sismo])
    db.flush()

    zonas = [
        # emergencia, nombre, lat, lon, personas, heridos, desaparecidos, fallecidos, viviendas, rec_disp, rec_req, necesidades, minutos
        (melissa, "La Vega", 8.2441, -73.3529, 482, 11, 3, 0, 126, 4, 10, "Vehículos,Agua,Alimentos", 15),
        (melissa, "El Carmen", 8.2365, -73.3610, 230, 4, 0, 0, 58, 6, 8, "Agua,Medicamentos", 25),
        (melissa, "San Francisco", 8.2310, -73.3505, 75, 0, 0, 0, 20, 7, 10, "Alimentos,Cobijas", 40),
        (melissa, "Cristo Rey", 8.2482, -73.3620, 40, 2, 0, 0, 9, 9, 10, "Medicamentos", 60),
        (melissa, "Útica", 8.2255, -73.3570, 14, 0, 0, 0, 3, 5, 5, "Agua", 90),
        (tejo, "La Primavera", 8.2398, -73.3478, 64, 0, 0, 0, 17, 5, 8, "Bombas de agua,Alimentos", 30),
        (tejo, "La Ondina", 8.2337, -73.3452, 30, 0, 0, 0, 8, 4, 4, "Cobijas", 120),
        (esperanza, "Vereda La Esperanza", 8.2602, -73.3391, 18, 2, 0, 0, 5, 3, 3, "Maquinaria,Carpas", 45),
        (incendio, "Cerro Tamaco", 8.2189, -73.3702, 12, 0, 0, 0, 0, 4, 4, "Agua", 180),
        (sismo, "Barrio Norte", 8.2550, -73.3550, 25, 1, 0, 0, 6, 5, 5, "Carpas", 3000),
    ]
    for e, nombre, lat, lon, per, her, des, fal, viv, rd, rr, nec, mins in zonas:
        db.add(Zona(emergencia_id=e.id, nombre=nombre, latitud=lat, longitud=lon,
                    personas_afectadas=per, heridos=her, desaparecidos=des, fallecidos=fal,
                    viviendas_afectadas=viv, recursos_disponibles=rd, recursos_requeridos=rr,
                    necesidades=nec, actualizado=ahora - timedelta(minutes=mins)))
    db.commit()
