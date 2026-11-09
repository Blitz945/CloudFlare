/**
 * CLOUDFLARE WORKER - Intermediario seguro hacia SendGrid
 * -------------------------------------------------------
 * Flujo: Spring Boot  --->  este Worker  --->  SendGrid  --->  destinatario
 *
 * ¿Por qué existe este Worker?
 * La API key de SendGrid es una credencial secreta. Si estuviera en Angular
 * (navegador) o en un repositorio, cualquiera podría robarla. Aquí vive como
 * "secret" cifrado de Cloudflare y nadie puede leerla desde fuera.
 *
 * ┌──────────────────────────────────────────────────────────────┐
 * │ DÓNDE VA LA KEY DE SENDGRID                                  │
 * │  - NUNCA en este archivo.                                    │
 * │  - Producción:  npx wrangler secret put SENDGRID_API_KEY     │
 * │  - Local:       worker/.dev.vars  (SENDGRID_API_KEY=SG.xxx)  │
 * │  En el código se lee como:  env.SENDGRID_API_KEY             │
 * └──────────────────────────────────────────────────────────────┘
 *
 * "env" es el objeto donde Cloudflare entrega los secretos al Worker:
 *   env.SENDGRID_API_KEY -> clave de SendGrid
 *   env.WORKER_SECRET    -> contraseña compartida con Spring Boot
 *   env.FROM_EMAIL       -> remitente verificado en SendGrid
 */
export default {
  async fetch(request, env) {
    // 1) Solo aceptamos POST (enviar un correo es una acción que crea algo).
    if (request.method !== "POST") {
      return new Response("Método no permitido", { status: 405 });
    }

    // 2) Autenticación: solo Spring Boot conoce WORKER_SECRET.
    //    Sin esto, cualquiera que descubra la URL del Worker podría enviar
    //    correos usando tu cuenta de SendGrid.
    if (request.headers.get("X-Api-Secret") !== env.WORKER_SECRET) {
      return new Response("No autorizado", { status: 401 });
    }

    // 3) Leemos el JSON que manda Spring Boot: { to, subject, message }
    let datos;
    try {
      datos = await request.json();
    } catch {
      return Response.json({ ok: false, error: "JSON inválido" }, { status: 400 });
    }
    const { to, subject, message } = datos;
    if (!to || !subject || !message) {
      return Response.json({ ok: false, error: "Faltan campos" }, { status: 400 });
    }

    // 4) Llamamos a la API de SendGrid con la key guardada como secret.
    const respuesta = await fetch("https://api.sendgrid.com/v3/mail/send", {
      method: "POST",
      headers: {
        // >>> AQUÍ SE USA LA KEY DE SENDGRID (viene de env, no está escrita) <<<
        Authorization: `Bearer ${env.SENDGRID_API_KEY}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        personalizations: [{ to: [{ email: to }] }], // destinatario
        from: { email: env.FROM_EMAIL },             // remitente verificado
        subject: subject,                            // asunto
        content: [{ type: "text/plain", value: message }], // cuerpo
      }),
    });

    // 5) SendGrid responde 202 (Accepted) cuando acepta el correo.
    if (respuesta.status === 202) {
      return Response.json({ ok: true, mensaje: "Correo enviado" });
    }

    // Si falló, devolvemos 502 (Bad Gateway) con el detalle para depurar.
    const detalle = await respuesta.text();
    return Response.json({ ok: false, error: detalle }, { status: 502 });
  },
};
