import { inject, Injectable, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { CasaEditrice } from './casa-editrice';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class CaseEditriciService {
  http = inject(HttpClient);
  listaCase = signal<CasaEditrice[]>([]);

  getAll(): Observable<CasaEditrice[]>{
    return this.http.get<CasaEditrice[]>("http://localhost:8080/case")
  }
}
