import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { EmailService, Plantilla } from './services/email.service';

/**
 * Componente único: formulario de envío + selector de plantillas.
 * Usa formularios reactivos: las reglas de validación se definen en TypeScript
 * y el botón se desactiva mientras el formulario sea inválido.
 */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <main style="max-width:520px;margin:40px auto;background:#fff;padding:24px;border-radius:12px;">
      <h1>Enviar correo</h1>

      <label>Plantilla (opcional)</label>
      <select #sel (change)="aplicarPlantilla(sel.value)" style="width:100%;margin-bottom:12px;">
        <option value="">-- Ninguna --</option>
        @for (p of plantillas; track p.id) {
          <option [value]="p.id">{{ p.nombre }}</option>
        }
      </select>

      <form [formGroup]="form" (ngSubmit)="enviar()">
        <label>Destinatario</label>
        <input formControlName="to" type="email" style="width:100%;margin-bottom:12px;">

        <label>Asunto</label>
        <input formControlName="subject" style="width:100%;margin-bottom:12px;">

        <label>Mensaje</label>
        <textarea formControlName="message" rows="5" style="width:100%;margin-bottom:12px;"></textarea>

        <button type="submit" [disabled]="form.invalid || cargando">
          {{ cargando ? 'Enviando...' : 'Enviar' }}
        </button>
      </form>

      @if (estado) {
        <p [style.color]="exito ? 'green' : 'crimson'">{{ estado }}</p>
      }
    </main>
  `,
})
export class AppComponent implements OnInit {
  private fb = inject(FormBuilder);
  private emailService = inject(EmailService);

  plantillas: Plantilla[] = [];
  cargando = false;
  exito = false;
  estado = '';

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
      error: () => (this.estado = 'No se pudo conectar con el servidor.'),
    });
  }

  /** Copia asunto y mensaje de la plantilla elegida al formulario. */
  aplicarPlantilla(id: string): void {
    const p = this.plantillas.find((x) => x.id === id);
    if (p) this.form.patchValue({ subject: p.subject, message: p.message });
  }

  /** Envía el formulario a Spring Boot y muestra el resultado. */
  enviar(): void {
    this.cargando = true;
    this.estado = '';
    this.emailService.enviar(this.form.getRawValue()).subscribe({
      next: (r) => {
        this.exito = true;
        this.estado = r.mensaje;
        this.cargando = false;
        this.form.reset();
      },
      error: (e) => {
        this.exito = false;
        this.estado = e.error?.error ?? 'Datos inválidos o error de servidor.';
        this.cargando = false;
      },
    });
  }
}
