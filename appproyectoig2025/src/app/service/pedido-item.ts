import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class PedidoItem {
  constructor(
        private httpClient: HttpClient
  ) {}
  public insert(idPedido: string, formData: any): Observable<any> {
    return this.httpClient.post(`${environment.apiUrl}/pedidoItem/insert/${idPedido}`, formData);
  }
  
}
