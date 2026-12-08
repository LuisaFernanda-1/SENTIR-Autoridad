# Tablas de la base de datos

from datetime import datetime
from sqlalchemy import Column, Integer, String, Float, DateTime, Boolean, ForeignKey
from sqlalchemy.orm import relationship
from database import Base


class Usuario(Base):
    __tablename__ = "usuarios"

    id = Column(Integer, primary_key=True)
    nombre = Column(String(100))
    entidad = Column(String(100))
    correo = Column(String(100), unique=True)
    clave = Column(String(64))          # se guarda el hash, nunca la clave
    token = Column(String(64), nullable=True)


class Emergencia(Base):
    __tablename__ = "emergencias"

    id = Column(Integer, primary_key=True)
    nombre = Column(String(100))
    tipo = Column(String(30))            # huracan, inundacion, deslizamiento, incendio, sismo
    descripcion = Column(String(300), default="")
    municipio = Column(String(60))
    direccion = Column(String(150), default="")   # barrio, vereda o punto de referencia
    latitud = Column(Float)                         # punto donde se reportó la emergencia
    longitud = Column(Float)
    fecha_inicio = Column(DateTime)
    activa = Column(Boolean, default=True)
    zonas_monitoreadas = Column(Integer)  # todas las zonas que se están vigilando
    personas_registradas = Column(Integer)

    zonas = relationship("Zona", back_populates="emergencia")


class Zona(Base):
    __tablename__ = "zonas"

    id = Column(Integer, primary_key=True)
    emergencia_id = Column(Integer, ForeignKey("emergencias.id"))
    nombre = Column(String(100))
    latitud = Column(Float)
    longitud = Column(Float)
    personas_afectadas = Column(Integer, default=0)
    heridos = Column(Integer, default=0)
    desaparecidos = Column(Integer, default=0)
    fallecidos = Column(Integer, default=0)
    viviendas_afectadas = Column(Integer, default=0)
    recursos_disponibles = Column(Integer, default=0)
    recursos_requeridos = Column(Integer, default=0)
    necesidades = Column(String(200), default="")   # separadas por coma: "Agua,Alimentos"
    actualizado = Column(DateTime, default=datetime.now)

    emergencia = relationship("Emergencia", back_populates="zonas")


class Reporte(Base):
    __tablename__ = "reportes"

    id = Column(Integer, primary_key=True)
    emergencia_id = Column(Integer, ForeignKey("emergencias.id"))
    usuario_id = Column(Integer, ForeignKey("usuarios.id"))
    tipo = Column(String(60))
    formato = Column(String(10))
    incluir_zonas = Column(Boolean, default=True)
    fecha = Column(DateTime, default=datetime.now)
    archivo = Column(String(200))

    emergencia = relationship("Emergencia")
