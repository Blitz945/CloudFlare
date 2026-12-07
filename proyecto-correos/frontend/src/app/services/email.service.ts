import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

/** Forma de los datos que viajan entre Angular y Spring Boot. */
export interface EmailRequest { to: string; subject: string; message: string; }
export interface Plantilla { id: string; nombre: string; subject: string; message: string; }

/**
 * Servicio: aísla la comunicación HTTP. Los componentes no saben de URLs.
 * Angular NUNCA llama al Worker ni a SendGrid: solo a Spring Boot.
 * (Aquí no hay ninguna clave: el frontend es público y no debe tener secretos.)
 */
@Injectable({ providedIn: 'root' })
export class EmailService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;

  /** POST /api/emails/send */
  enviar(correo: EmailRequest): Observable<{ ok: boolean; mensaje: string }> {
    return this.http.post<{ ok: boolean; mensaje: string }>(`${this.api}/emails/send`, correo);
  }

  /** GET /api/plantillas */
  plantillas(): Observable<Plantilla[]> {
    return this.http.get<Plantilla[]>(`${this.api}/plantillas`);
  }
}
