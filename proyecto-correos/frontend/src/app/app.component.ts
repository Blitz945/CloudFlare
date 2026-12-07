import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { EmailService, Plantilla } from './services/email.service';

/**
 * Componente único: formulario de envío + selector de plantillas de MediAlerta.
 * Usa formularios reactivos: las reglas de validación se definen en TypeScript
 * y el botón se desactiva mientras el formulario sea inválido.
 */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <main class="tarjeta">
      <h1>MediAlerta</h1>
      <p class="subtitulo">Notificaciones a pacientes · Consultorio médico</p>

      <label for="plantilla">Plantilla</label>
      <select id="plantilla" #sel (change)="aplicarPlantilla(sel.value)">
        <option value="">-- Redacción libre --</option>
        @for (p of plantillas; track p.id) {
          <option [value]="p.id">{{ p.nombre }}</option>
        }
      </select>

      <form [formGroup]="form" (ngSubmit)="enviar()">
        <label for="to">Correo del paciente</label>
        <input id="to" formControlName="to" type="email">

        <label for="subject">Asunto</label>
        <input id="subject" formControlName="subject">

        <label for="message">Mensaje</label>
        <textarea id="message" formControlName="message" rows="5"></textarea>

        <button type="submit" [disabled]="form.invalid || cargando">
          {{ cargando ? 'Enviando...' : 'Enviar correo' }}
        </button>
      </form>

      @if (estado) {
        <div class="alerta" [class.exito]="exito" [class.error]="!exito">
          <p>{{ estado }}</p>
          @if (detalles.length > 0) {
            <ul>
              @for (d of detalles; track d) {
                <li>{{ d }}</li>
              }
            </ul>
          }
        </div>
      }
    </main>
  `,
  styles: [`
    .tarjeta {
      max-width: 520px;
      margin: 40px auto;
      background: #ffffff;
      padding: 24px;
      border-radius: 12px;
      box-shadow: 0 4px 16px rgba(15, 23, 42, 0.08);
    }

    h1 {
      margin: 0 0 4px;
      color: #1d4ed8;
    }

    .subtitulo {
      margin: 0 0 20px;
      color: #64748b;
      font-size: 0.9rem;
    }

    label {
      display: block;
      margin-bottom: 4px;
      font-weight: 500;
      color: #1e293b;
    }

    select,
    input,
    textarea {
      width: 100%;
      box-sizing: border-box;
      padding: 8px 10px;
      margin-bottom: 12px;
      border: 1px solid #cbd5e1;
      border-radius: 6px;
      font: inherit;
    }

    select:focus,
    input:focus,
    textarea:focus {
      outline: none;
      border-color: #2563eb;
    }

    button {
      background: #2563eb;
      color: #ffffff;
      border: none;
      border-radius: 6px;
      padding: 10px 18px;
      font: inherit;
      font-weight: 600;
      cursor: pointer;
    }

    button:hover:not(:disabled) {
      background: #1d4ed8;
    }

    button:disabled {
      background: #94a3b8;
      cursor: not-allowed;
    }

    .alerta {
      margin-top: 16px;
      padding: 12px;
      border-radius: 6px;
    }

    .alerta p {
      margin: 0;
    }

    .alerta ul {
      margin: 8px 0 0;
      padding-left: 20px;
    }

    .alerta.exito {
      background: #dcfce7;
      color: #166534;
    }

    .alerta.error {
      background: #fee2e2;
      color: #991b1b;
    }
  `],
})
export class AppComponent implements OnInit {
  private fb = inject(FormBuilder);
  private emailService = inject(EmailService);

  plantillas: Plantilla[] = [];
  cargando = false;
  exito = false;
  estado = '';
  detalles: string[] = [];

  // Reglas de validación del lado del cliente (Spring valida de nuevo: nunca se confía solo en el front).
  form = this.fb.nonNullable.group({
    to: ['', [Validators.required, Validators.email]],
    subject: ['', [Validators.required, Validators.maxLength(200)]],
    message: ['', [Validators.required, Validators.maxLength(5000)]],
  });

  /** Al iniciar, pide las plantillas al segundo controlador de Spring. */
  ngOnInit(): void {
    this.emailService.plantillas().subscribe({
      next: (p) => (this.plantillas = p),
      error: () => {
        this.exito = false;
        this.estado = 'No se pudieron cargar las plantillas. Verifica que el servidor esté activo.';
        this.detalles = [];
      },
    });
  }

  /** Copia asunto y mensaje de la plantilla elegida al formulario, o los vacía en redacción libre. */
  aplicarPlantilla(id: string): void {
    if (!id) {
      this.form.patchValue({ subject: '', message: '' });
      return;
    }
    const p = this.plantillas.find((x) => x.id === id);
    if (p) this.form.patchValue({ subject: p.subject, message: p.message });
  }

  /** Envía el formulario a Spring Boot y muestra el resultado. */
  enviar(): void {
    this.cargando = true;
    this.estado = '';
    this.detalles = [];
    this.emailService.enviar(this.form.getRawValue()).subscribe({
      next: (r) => {
        this.exito = true;
        this.estado = r.mensaje;
        this.cargando = false;
        this.form.controls.to.reset();
      },
      error: (e) => {
        this.exito = false;
        if (e.status === 400 && e.error?.errores) {
          this.estado = 'Revisa los datos del formulario:';
          this.detalles = Object.values(e.error.errores);
        } else if (e.error?.error) {
          this.estado = e.error.error;
        } else if (e.status === 0) {
          this.estado = 'No se pudo conectar con el servidor.';
        } else {
          this.estado = 'Ocurrió un error inesperado.';
        }
        this.cargando = false;
      },
    });
  }
}
