# Spec 004: Interfaz Web MediAlerta

- **Estado:** Aprobado
- **Depende de:** Specs 001 y 003
- **Alcance:** Solo `frontend/`

## Propósito

La interfaz debe reflejar la identidad de MediAlerta, cumplir el comportamiento definido en la Spec 001 y funcionar tanto en local como en producción sin editar código a mano.

## Historias de Usuario

Implementa HU-01, HU-02 y HU-03 de la Spec 001.

## Requisitos Funcionales

- **RF-04.1** Textos de la interfaz:

| Elemento | Texto |
| :--- | :--- |
| Título de la pestaña | `MediAlerta — Notificaciones Médicas` |
| Título | `MediAlerta` |
| Subtítulo | `Notificaciones a pacientes · Consultorio médico` |
| Etiqueta del selector | `Plantilla` |
| Opción vacía | `-- Redacción libre --` |
| Etiqueta destinatario | `Correo del paciente` |
| Etiquetas | `Asunto`, `Mensaje` |
| Botón | `Enviar correo` / `Enviando...` |

- **RF-04.2** Con *-- Redacción libre --* se vacían asunto y mensaje.
- **RF-04.3** Tras un envío exitoso se borra solo el destinatario; asunto, mensaje y selector se conservan.
- **RF-04.4** Mensajes de error:

| Caso | Mensaje |
| :--- | :--- |
| `400` con errores por campo | `Revisa los datos del formulario:` + lista de errores |
| `502` / `500` | El texto `error` que devuelve el backend |
| Sin conexión | `No se pudo conectar con el servidor.` |
| Otro | `Ocurrió un error inesperado.` |
| Fallo al cargar plantillas | `No se pudieron cargar las plantillas. Verifica que el servidor esté activo.` |

- **RF-04.5** La URL del backend depende del entorno: local en desarrollo, Railway en producción.
- **RF-04.6** Estilo sencillo en tonos azules (ver plan).

## Criterios de Aceptación (con backend local corriendo)

1. `npm start` muestra la interfaz de MediAlerta con las 3 plantillas en el selector.
2. *Recordatorio de Cita Médica* rellena asunto y mensaje; *-- Redacción libre --* los vacía.
3. Envío válido: botón en *Enviando...*, alerta verde, solo se borra el destinatario.
4. Con el backend apagado: alerta roja *No se pudo conectar con el servidor.* sin borrar datos.
5. `npm run build` compila sin errores.