import { inject, Injectable, signal } from '@angular/core';
import { Copia } from './copia';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { StringResponse } from './string-response';
import { CopiaRequest } from './copia-request';

@Injectable({
  providedIn: 'root',
})
export class CopieService {
  modificaCopia(copia: CopiaRequest,idCopia:number) {
    return this.http.put<Copia>("http://localhost:8080/copie/"+idCopia,copia)
  }
  getById(idCopia: number): Observable<Copia> {
   return this.http.get<Copia>("http://localhost:8080/copie/"+idCopia);
  }
  addCopia(copia: CopiaRequest): Observable<Copia> {
    return this.http.post<Copia>("http://localhost:8080/copie",copia);
  }

  http = inject(HttpClient);
  listaCopie = signal<Copia[] | null>([]);

  getAll(): Observable<Copia[]> {
    return this.http.get<Copia[]>("http://localhost:8080/copie");
  }
  getCopiaByLibro(titolo:string):Observable<Copia[]>{
    return this.http.get<Copia[]>("http://localhost:8080/copie/getbytitololibro/"+titolo)
  }
  eliminaCopia(id: number): Observable<StringResponse> {
    return this.http.delete<StringResponse>("http://localhost:8080/copie/"+id);
  }
}
