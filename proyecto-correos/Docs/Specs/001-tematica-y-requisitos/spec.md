# Spec 001: Temática y Requisitos Funcionales — MediAlerta

- **Estado:** Aprobado
- **Depende de:** Ninguna
- **Tipo:** Spec de referencia (define el producto; no genera código)

## Contexto

**MediAlerta** es una aplicación web interna para el personal administrativo de un consultorio médico. Permite enviar notificaciones por correo a los pacientes usando plantillas médicas predefinidas.

- **Actor:** Asistente de recepción del consultorio.
- **Problema:** Redactar a mano correos repetitivos (bienvenida, recordatorio de cita, agradecimiento post-consulta) toma tiempo y genera mensajes inconsistentes.

## Historias de Usuario

### HU-01 — Enviar notificación con plantilla (Prioridad P1)
Como asistente, quiero elegir una plantilla y escribir el correo del paciente para enviarle una notificación sin redactarla desde cero.

- **Dado** que abro la aplicación, **cuando** elijo *Recordatorio de Cita Médica*, **entonces** el asunto y el mensaje se rellenan automáticamente.
- **Dado** un correo válido, **cuando** pulso **Enviar correo**, **entonces** veo una confirmación verde y solo se borra el destinatario.

### HU-02 — Redactar un mensaje libre (Prioridad P2)
Como asistente, quiero escribir un mensaje sin plantilla para casos especiales.

- **Dado** una plantilla seleccionada, **cuando** elijo *-- Redacción libre --*, **entonces** el asunto y el mensaje quedan vacíos.

### HU-03 — Saber por qué falló un envío (Prioridad P2)
Como asistente, quiero ver un mensaje claro cuando algo falla para corregirlo sin perder lo escrito.

- **Dado** un correo mal escrito, **cuando** intento enviar, **entonces** veo el error de cada campo y no se borra nada.
- **Dado** que el servicio de envío falla, **cuando** intento enviar, **entonces** veo un mensaje de error general y no se borra nada.

## Requisitos Funcionales

| Código | Requisito |
| :--- | :--- |
| **RF-01** | Al abrir la aplicación se muestra directamente el formulario y se cargan las plantillas. |
| **RF-02** | Las 3 plantillas (*Bienvenida de Paciente*, *Recordatorio de Cita Médica*, *Agradecimiento Post-Consulta*) se leen desde MySQL y se muestran en un selector. |
| **RF-03** | Al elegir una plantilla se rellenan Asunto y Mensaje (editables). Con *-- Redacción libre --* se vacían. |
| **RF-04** | Frontend y backend validan: correo con formato válido; destinatario, asunto (máx. 200) y mensaje (máx. 5000) obligatorios. |
| **RF-05** | El backend envía la solicitud al Worker con `X-Api-Secret`; el Worker la despacha por SendGrid. |

## Comportamiento de la Interfaz

1. Una sola pantalla; no se usa Angular Router.
2. Durante el envío el botón se deshabilita y muestra *Enviando...*.
3. Éxito (`200`): alerta verde; se borra solo el destinatario.
4. Validación (`400`): alerta roja con el error de cada campo.
5. Fallo de envío (`502`/`500`): alerta roja con mensaje genérico.
6. Backend inaccesible: alerta roja *No se pudo conectar con el servidor.*
7. En ningún error se borra lo escrito.

## Fuera de Alcance

- Login o autenticación de usuarios.
- Crear, editar o eliminar plantillas desde la interfaz.
- Historial de correos enviados.
- Envío a varios destinatarios a la vez.
- Correos en HTML (solo texto plano).

## Criterios de Éxito

- El asistente envía una notificación con plantilla en menos de 30 segundos.
- El sistema funciona igual en local y en producción (Railway + Cloudflare).