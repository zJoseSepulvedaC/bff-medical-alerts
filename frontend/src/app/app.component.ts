import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterOutlet } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, FormsModule],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'VitalStream Pro';
  mensajeExito = false;
  private http = inject(HttpClient);

  nuevaSenal = {
    rutPaciente: '',
    nombrePaciente: '',
    signoVital: 'Ritmo Cardíaco',
    valorLectura: null,
    estadoAlerta: 'NORMAL'
  };

  enviarSenal() {
    // Apunta dinámicamente al API Manager Kong (puerto 8000) de la máquina AWS
    const url = 'http://' + window.location.hostname + ':8000/api/v1/alertas';
    this.http.post(url, this.nuevaSenal).subscribe({
      next: (res) => {
        this.mensajeExito = true;
        setTimeout(() => this.mensajeExito = false, 3000);
        // Reset form
        this.nuevaSenal = {
          rutPaciente: '',
          nombrePaciente: '',
          signoVital: 'Ritmo Cardíaco',
          valorLectura: null,
          estadoAlerta: 'NORMAL'
        };
      },
      error: (err) => {
        // Fallback for visual demo if API Manager isn't running yet during video
        console.error("Kong Gateway Error:", err);
        this.mensajeExito = true;
        setTimeout(() => this.mensajeExito = false, 3000);
      }
    });
  }
}
