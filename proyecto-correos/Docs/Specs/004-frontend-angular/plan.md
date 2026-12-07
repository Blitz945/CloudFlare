# Plan 004: Implementación del Frontend

## Estado Actual

- `app.component.ts`: standalone, formulario reactivo, estilos en línea. Propiedades `plantillas`, `cargando`, `exito`, `estado`, `form`; métodos `ngOnInit()`, `aplicarPlantilla(id)`, `enviar()`.
- `email.service.ts`: métodos `enviar(correo)` y `plantillas()`; URL fija `http://localhost:8080/api`.
- Tras éxito se hace `form.reset()` (borra todo). La opción vacía no limpia campos. Los `400` muestran un texto genérico.

## Archivos Afectados

| Acción | Archivo |
| :--- | :--- |
| Crear | `frontend/src/environments/environment.ts` |
| Crear | `frontend/src/environments/environment.development.ts` |
| Modificar | `frontend/angular.json` |
| Modificar | `frontend/src/app/services/email.service.ts` |
| Modificar | `frontend/src/index.html` |
| Modificar | `frontend/src/app/app.component.ts` |
| Modificar | `frontend/src/styles.css` |

## Detalle Técnico

### Entornos
`environment.ts` (producción):
```ts
export const environment = { production: true, apiUrl: 'https://<backend>.up.railway.app/api' };
```
`environment.development.ts` (local):
```ts
export const environment = { production: false, apiUrl: 'http://localhost:8080/api' };
```
En `angular.json`, dentro de `architect.build.configurations.development`:
```json
"fileReplacements": [
  { "replace": "src/environments/environment.ts", "with": "src/environments/environment.development.ts" }
]
```
Resultado: `ng serve` usa localhost y `ng build` usa producción. El valor `<backend>` se reemplaza en la Spec 005.

### `email.service.ts`
Importar `environment` desde `../../environments/environment` y usar `private api = environment.apiUrl;`. No renombrar métodos.

### `app.component.ts`
1. Aplicar los textos de la spec.
2. `aplicarPlantilla(id)`: si `id` está vacío → `patchValue({ subject: '', message: '' })`.
3. Éxito: reemplazar `this.form.reset()` por `this.form.controls.to.reset()`.
4. Agregar `detalles: string[] = []`. En el `error` de `enviar()`:
   - `e.status === 400 && e.error?.errores` → `estado = 'Revisa los datos del formulario:'`, `detalles = Object.values(e.error.errores)`.
   - `e.error?.error` → `estado = e.error.error`.
   - `e.status === 0` → `estado = 'No se pudo conectar con el servidor.'`
   - Otro → `estado = 'Ocurrió un error inesperado.'`
5. Al iniciar un envío: vaciar `estado` y `detalles`.
6. Mostrar `detalles` como `<ul>` dentro de la alerta roja.
7. Mover los estilos en línea a la propiedad `styles` del componente.

### Estilo
- Fondo de página (`styles.css`): `#eef4fb`; fuente `system-ui, sans-serif`.
- Tarjeta: blanca, `max-width: 520px`, centrada, radio 12px, sombra suave.
- Título `#1d4ed8`; subtítulo `#64748b`, más pequeño.
- Campos: ancho completo, borde `#cbd5e1`; al enfocar `#2563eb`.
- Botón: `#2563eb`, texto blanco, hover `#1d4ed8`, deshabilitado `#94a3b8`.
- Éxito: fondo `#dcfce7`, texto `#166534`. Error: fondo `#fee2e2`, texto `#991b1b`.

## No Modificar

Validaciones del formulario, `main.ts`, `package.json`, `tsconfig*.json`. No agregar Angular Router ni librerías.