import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface ErreurLigne {
  numeroLigne: number;
  message: string;
}

export interface RapportImport {
  totalLignes: number;
  importees: number;
  rejetees: number;
  erreurs: ErreurLigne[];
}

@Injectable({ providedIn: 'root' })
export class ImportService {
  constructor(private http: HttpClient) {}

  importEscales(formData: FormData): Observable<RapportImport> {
    return this.http.post<RapportImport>(`${environment.apiUrl}/import/escales`, formData);
  }
}
