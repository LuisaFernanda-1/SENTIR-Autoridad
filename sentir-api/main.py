# API de SENTIR - Módulo Autoridad / Organización
# Para correrla:  uvicorn main:app --reload --host 0.0.0.0 --port 8000
# Documentación interactiva: http://localhost:8000/docs

import hashlib
import secrets
from datetime import datetime
from typing import Optional

from fastapi import FastAPI, Depends, HTTPException, Header
from fastapi.responses import FileResponse
from pydantic import BaseModel
from sqlalchemy.orm import Session

from database import Base, engine, get_db, SessionLocal
from modelos import Usuario, Emergencia, Zona, Reporte
from gravedad import (gravedad_zona, gravedad_emergencia, motivo_corto, porcentaje_recursos,
                      CRITERIOS, REGLA, NIVELES)
from datos_iniciales import cargar_datos
from generar_archivo import crear_pdf, crear_csv

app = FastAPI(title="API SENTIR - Autoridad", version="1.0")

# crear tablas y datos de prueba al arrancar
Base.metadata.create_all(bind=engine)
with SessionLocal() as db:
    cargar_datos(db)


# ---------------- Seguridad (token sencillo) ----------------

def usuario_actual(authorization: str = Header(None), db: Session = Depends(get_db)):
    """Revisa el encabezado 'Authorization: Bearer <token>'."""
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Debes iniciar sesión")
    token = authorization.replace("Bearer ", "")
    usuario = db.query(Usuario).filter(Usuario.token == token).first()
    if not usuario:
        raise HTTPException(status_code=401, detail="La sesión no es válida, vuelve a ingresar")
    return usuario


class LoginEntrada(BaseModel):
    correo: str
    clave: str


@app.post("/auth/login")
def login(datos: LoginEntrada, db: Session = Depends(get_db)):
    usuario = db.query(Usuario).filter(Usuario.correo == datos.correo.strip().lower()).first()
    clave_hash = hashlib.sha256(datos.clave.encode()).hexdigest()
    if not usuario or usuario.clave != clave_hash:
        raise HTTPException(status_code=401, detail="Correo o contraseña incorrectos")

    usuario.token = secrets.token_hex(24)
    db.commit()
    return {"token": usuario.token, "nombre": usuario.nombre, "entidad": usuario.entidad}


# ---------------- Funciones de apoyo ----------------

MESES = ["ene.", "feb.", "mar.", "abr.", "may.", "jun.", "jul.", "ago.", "sep.", "oct.", "nov.", "dic."]


def fecha_texto(f, con_hora=False):
    """2026-09-20 -> '20 sep. 2026'  (la app lo muestra tal cual)"""
    texto = f"{f.day} {MESES[f.month - 1]} {f.year}"
    if con_hora:
        texto += f", {f.strftime('%H:%M')}"
    return texto


def hace_cuanto(f):
    minutos = int((datetime.now() - f).total_seconds() // 60)
    if minutos < 1:
        return "Hace un momento"
    if minutos < 60:
        return f"Hace {minutos} minutos" if minutos > 1 else "Hace 1 minuto"
    horas = minutos // 60
    if horas < 24:
        return f"Hace {horas} horas" if horas > 1 else "Hace 1 hora"
    dias = horas // 24
    return f"Hace {dias} días" if dias > 1 else "Hace 1 día"


def zona_corta(z):
    nivel, motivos = gravedad_zona(z)
    return {
        "id": z.id,
        "emergenciaId": z.emergencia_id,
        "emergencia": z.emergencia.nombre,
        "nombre": z.nombre,
        "latitud": z.latitud,
        "longitud": z.longitud,
        "gravedad": nivel,
        "motivo": motivo_corto(nivel, motivos),
        "personasAfectadas": z.personas_afectadas,
    }


def reporte_json(r):
    return {
        "id": r.id,
        "emergenciaId": r.emergencia_id,
        "nombre": f"Reporte - {r.emergencia.nombre}",
        "tipo": r.tipo,
        "formato": r.formato,
        "fecha": fecha_texto(r.fecha, con_hora=True),
    }


def buscar_emergencia(db, emergencia_id):
    e = db.query(Emergencia).filter(Emergencia.id == emergencia_id).first()
    if not e:
        raise HTTPException(status_code=404, detail="La emergencia no existe")
    return e


# ---------------- Inicio ----------------

@app.get("/inicio")
def inicio(usuario: Usuario = Depends(usuario_actual), db: Session = Depends(get_db)):
    return {
        "nombre": usuario.nombre,
        "entidad": usuario.entidad,
        "emergenciasActivas": db.query(Emergencia).filter(Emergencia.activa == True).count(),
        "reportesGenerados": db.query(Reporte).count(),
    }


# ---------------- Emergencias ----------------

@app.get("/emergencias")
def listar_emergencias(gravedad: Optional[str] = None, buscar: Optional[str] = None,
                       usuario: Usuario = Depends(usuario_actual), db: Session = Depends(get_db)):
    consulta = db.query(Emergencia).filter(Emergencia.activa == True)
    if buscar:
        consulta = consulta.filter(Emergencia.nombre.ilike(f"%{buscar}%"))

    lista = []
    for e in consulta.all():
        nivel, motivos = gravedad_emergencia(e)
        if gravedad and gravedad.lower() != nivel:
            continue
        lista.append({
            "id": e.id,
            "nombre": e.nombre,
            "tipo": e.tipo,
            "descripcion": e.descripcion or "",
            "municipio": e.municipio,
            "fechaInicio": fecha_texto(e.fecha_inicio),
            "gravedad": nivel,
            "motivo": motivo_corto(nivel, motivos),
            "zonasAfectadas": len(e.zonas),
            "personasAfectadas": sum(z.personas_afectadas for z in e.zonas),
        })

    # primero las más graves
    lista.sort(key=lambda x: (NIVELES[x["gravedad"]], x["personasAfectadas"]), reverse=True)
    return lista


# ---------------- Registrar emergencia (endpoint de la guía: POST /emergencias) ----------------

TIPOS_VALIDOS = ["huracan", "inundacion", "deslizamiento", "incendio", "sismo", "otro"]


class EmergenciaEntrada(BaseModel):
    nombre: str
    tipo: str
    descripcion: str = ""
    municipio: str = "Ocaña"
    direccion: str = ""
    latitud: float
    longitud: float
    # datos iniciales de la zona donde se reporta (opcionales)
    personasAfectadas: int = 0
    heridos: int = 0
    desaparecidos: int = 0
    fallecidos: int = 0


@app.post("/emergencias", status_code=201)
def registrar_emergencia(datos: EmergenciaEntrada, usuario: Usuario = Depends(usuario_actual),
                         db: Session = Depends(get_db)):
    if not datos.nombre.strip():
        raise HTTPException(status_code=400, detail="El nombre de la emergencia es obligatorio")
    if datos.tipo not in TIPOS_VALIDOS:
        raise HTTPException(status_code=400, detail=f"El tipo debe ser uno de: {', '.join(TIPOS_VALIDOS)}")
    if not (-90 <= datos.latitud <= 90) or not (-180 <= datos.longitud <= 180):
        raise HTTPException(status_code=400, detail="La ubicación no es válida")
    if min(datos.personasAfectadas, datos.heridos, datos.desaparecidos, datos.fallecidos) < 0:
        raise HTTPException(status_code=400, detail="Los números de personas no pueden ser negativos")

    e = Emergencia(
        nombre=datos.nombre.strip(), tipo=datos.tipo, descripcion=datos.descripcion.strip(),
        municipio=datos.municipio.strip() or "Ocaña", direccion=datos.direccion.strip(),
        latitud=datos.latitud, longitud=datos.longitud, fecha_inicio=datetime.now(),
        activa=True, zonas_monitoreadas=1, personas_registradas=max(datos.personasAfectadas, 1),
    )
    db.add(e)
    db.flush()

    # el punto donde se reportó queda como la primera zona afectada
    db.add(Zona(
        emergencia_id=e.id, nombre=datos.direccion.strip() or "Punto del reporte",
        latitud=datos.latitud, longitud=datos.longitud,
        personas_afectadas=datos.personasAfectadas, heridos=datos.heridos,
        desaparecidos=datos.desaparecidos, fallecidos=datos.fallecidos,
        necesidades="",
    ))
    db.commit()
    db.refresh(e)

    nivel, motivos = gravedad_emergencia(e)
    return {
        "id": e.id,
        "nombre": e.nombre,
        "tipo": e.tipo,
        "descripcion": e.descripcion,
        "municipio": e.municipio,
        "fechaInicio": fecha_texto(e.fecha_inicio),
        "gravedad": nivel,
        "motivo": motivo_corto(nivel, motivos),
        "zonasAfectadas": len(e.zonas),
        "personasAfectadas": sum(z.personas_afectadas for z in e.zonas),
    }


@app.get("/emergencias/{emergencia_id}/resumen")
def resumen_emergencia(emergencia_id: int, usuario: Usuario = Depends(usuario_actual),
                       db: Session = Depends(get_db)):
    e = buscar_emergencia(db, emergencia_id)
    nivel, motivos = gravedad_emergencia(e)
    disponibles = sum(z.recursos_disponibles for z in e.zonas)
    requeridos = sum(z.recursos_requeridos for z in e.zonas)
    ultima = max((z.actualizado for z in e.zonas), default=datetime.now())

    return {
        "id": e.id,
        "nombre": e.nombre,
        "tipo": e.tipo,
        "fechaInicio": fecha_texto(e.fecha_inicio),
        "gravedad": nivel,
        "motivos": motivos,
        "zonasAfectadas": len(e.zonas),
        "zonasMonitoreadas": e.zonas_monitoreadas,
        "personasAfectadas": sum(z.personas_afectadas for z in e.zonas),
        "personasRegistradas": e.personas_registradas,
        "recursosDisponibles": disponibles,
        "recursosRequeridos": requeridos,
        "porcentajeRecursos": porcentaje_recursos(disponibles, requeridos),
        "actualizado": ultima.strftime("%H:%M"),
    }


# ---------------- Ubicación (endpoint de la guía: GET /emergencias/{id}/ubicacion) ----------------

@app.get("/emergencias/{emergencia_id}/ubicacion")
def ubicacion_emergencia(emergencia_id: int, usuario: Usuario = Depends(usuario_actual),
                         db: Session = Depends(get_db)):
    e = buscar_emergencia(db, emergencia_id)
    nivel, _ = gravedad_emergencia(e)
    return {
        "idEmergencia": e.id,
        "nombre": e.nombre,
        "tipo": e.tipo,
        "gravedad": nivel,
        "fechaInicio": fecha_texto(e.fecha_inicio),
        "ubicacion": {
            "latitud": e.latitud,
            "longitud": e.longitud,
            "direccion": e.direccion or "",
            "municipio": e.municipio,
        },
        "zonas": [zona_corta(z) for z in e.zonas],
    }


# ---------------- Zonas ----------------

@app.get("/zonas")
def listar_zonas(emergenciaId: Optional[int] = None, gravedad: Optional[str] = None,
                 usuario: Usuario = Depends(usuario_actual), db: Session = Depends(get_db)):
    """Si no se manda emergenciaId devuelve las zonas de todas las emergencias activas (mapa general)."""
    consulta = db.query(Zona).join(Emergencia).filter(Emergencia.activa == True)
    if emergenciaId:
        consulta = consulta.filter(Zona.emergencia_id == emergenciaId)

    lista = [zona_corta(z) for z in consulta.all()]
    if gravedad:
        lista = [z for z in lista if z["gravedad"] == gravedad.lower()]
    lista.sort(key=lambda x: (NIVELES[x["gravedad"]], x["personasAfectadas"]), reverse=True)
    return lista


@app.get("/zonas/{zona_id}")
def detalle_zona(zona_id: int, usuario: Usuario = Depends(usuario_actual), db: Session = Depends(get_db)):
    z = db.query(Zona).filter(Zona.id == zona_id).first()
    if not z:
        raise HTTPException(status_code=404, detail="La zona no existe")
    nivel, motivos = gravedad_zona(z)
    return {
        "id": z.id,
        "emergenciaId": z.emergencia_id,
        "emergencia": z.emergencia.nombre,
        "nombre": z.nombre,
        "latitud": z.latitud,
        "longitud": z.longitud,
        "gravedad": nivel,
        "motivos": motivos,
        "personasAfectadas": z.personas_afectadas,
        "heridos": z.heridos,
        "desaparecidos": z.desaparecidos,
        "fallecidos": z.fallecidos,
        "viviendasAfectadas": z.viviendas_afectadas,
        "recursosDisponibles": z.recursos_disponibles,
        "recursosRequeridos": z.recursos_requeridos,
        "necesidades": [n.strip() for n in z.necesidades.split(",") if n.strip()],
        "actualizado": hace_cuanto(z.actualizado),
    }


# ---------------- Criterio de gravedad ----------------

@app.get("/gravedad/criterios")
def criterios_gravedad():
    # Este no necesita sesión, es información general
    return {"criterios": CRITERIOS, "regla": REGLA}


# ---------------- Reportes ----------------

class ReporteEntrada(BaseModel):
    emergenciaId: int
    tipo: str = "Reporte de situación actual"
    formato: str = "PDF"
    incluirZonas: bool = True


@app.post("/reportes", status_code=201)
def generar_reporte(datos: ReporteEntrada, usuario: Usuario = Depends(usuario_actual),
                    db: Session = Depends(get_db)):
    e = buscar_emergencia(db, datos.emergenciaId)
    formato = datos.formato.upper()
    if formato not in ("PDF", "CSV"):
        raise HTTPException(status_code=400, detail="El formato debe ser PDF o CSV")

    reporte = Reporte(emergencia_id=e.id, usuario_id=usuario.id, tipo=datos.tipo,
                      formato=formato, incluir_zonas=datos.incluirZonas, archivo="")
    db.add(reporte)
    db.flush()  # para tener el id antes de crear el archivo

    if formato == "PDF":
        reporte.archivo = crear_pdf(reporte, e, usuario)
    else:
        reporte.archivo = crear_csv(reporte, e)
    db.commit()
    db.refresh(reporte)
    return reporte_json(reporte)


@app.get("/reportes")
def listar_reportes(emergenciaId: Optional[int] = None, usuario: Usuario = Depends(usuario_actual),
                    db: Session = Depends(get_db)):
    consulta = db.query(Reporte)
    if emergenciaId:
        consulta = consulta.filter(Reporte.emergencia_id == emergenciaId)
    return [reporte_json(r) for r in consulta.order_by(Reporte.fecha.desc()).all()]


@app.get("/reportes/{reporte_id}/archivo")
def descargar_reporte(reporte_id: int, usuario: Usuario = Depends(usuario_actual),
                      db: Session = Depends(get_db)):
    r = db.query(Reporte).filter(Reporte.id == reporte_id).first()
    if not r:
        raise HTTPException(status_code=404, detail="El reporte no existe")
    tipo = "application/pdf" if r.formato == "PDF" else "text/csv"
    nombre = f"reporte_{r.emergencia.nombre.replace(' ', '_')}_{r.id}.{r.formato.lower()}"
    return FileResponse(r.archivo, media_type=tipo, filename=nombre)
