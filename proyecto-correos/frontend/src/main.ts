import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { AppComponent } from './app/app.component';

/**
 * Punto de entrada de Angular.
 * provideHttpClient() habilita HttpClient, necesario para llamar a Spring Boot.
 */
bootstrapApplication(AppComponent, {
  providers: [provideHttpClient()],
}).catch((err) => console.error(err));
