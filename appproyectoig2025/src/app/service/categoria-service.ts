import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class CategoriaService {
  constructor(
        private httpClient: HttpClient
  ) {}
  public getAll(): Observable<any> {
    return this.httpClient.get(`${environment.apiUrl}/categoria/getall`);
  }

}
