import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class AcompanamientoService {
  constructor(private httpClient: HttpClient) {}

 
  public getAllTopping(): Observable<any> {
    return this.httpClient.get(`${environment.apiUrl}/acompanamiento/topping`);
  }

  public getAllSalsas(): Observable<any> {
    return this.httpClient.get(`${environment.apiUrl}/acompanamiento/salsas`);
  }

  public getByProducto(idProducto: string): Observable<any[]> {
    return this.httpClient.get<any[]>(
      `${environment.apiUrl}/producto-acompanamiento/getbyproducto/${idProducto}`
    );
  }
}