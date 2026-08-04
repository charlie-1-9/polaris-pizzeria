import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class EstadisticaService {
  constructor(
		private httpClient: HttpClient
	) {}

  public ventasSemana():Observable<any> {
    return this.httpClient.get<any[]>(`${environment.apiUrl}/estadisticas/ventas-semana`);
  }

  public productoEstrella(inicio: string, fin: string) {
    return this.httpClient.get<any[]>(`${environment.apiUrl}/estadisticas/producto-estrella?inicio=${inicio}&fin=${fin}`);
  }

}
