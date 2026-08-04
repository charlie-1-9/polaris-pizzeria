import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class ProductoAcompañamientoService {
   private baseUrl = environment.apiUrl + "/producto-acompanamiento";

  constructor(private http: HttpClient) {}

  getByProducto(idProducto: string): Observable<any[]> {
    return this.http.get<any[]>(this.baseUrl + "/getbyproducto/" + idProducto);
  }
}
