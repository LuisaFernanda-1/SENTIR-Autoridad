# Conexión a la base de datos.
# Por defecto usa SQLite (un archivo sentir.db) para poder probar rápido.
# Para usar PostgreSQL basta con definir la variable DATABASE_URL, por ejemplo:
#   postgresql://postgres:1234@localhost:5432/sentir

import os
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base

DATABASE_URL = os.getenv("DATABASE_URL", "sqlite:///./sentir.db")

if DATABASE_URL.startswith("sqlite"):
    engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False})
else:
    engine = create_engine(DATABASE_URL)

SessionLocal = sessionmaker(bind=engine, autoflush=False)
Base = declarative_base()


def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
