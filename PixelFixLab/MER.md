# Modelo entidad-relación (3FN)

```mermaid
erDiagram
    CLIENTE ||--o{ ORDEN_SERVICIO : registra
    CLIENTE {
        varchar rut PK
        varchar nombre
        char telefono
    }
    ORDEN_SERVICIO {
        char codigo PK
        varchar tipo
        varchar rut_cliente FK
        varchar marca
        varchar modelo
        int anio_lanzamiento
        varchar descripcion_falla
        varchar estado
        int almacenamiento
        varchar fuente_poder
        varchar tipo_pantalla
        boolean incluye_cargador
    }
```
