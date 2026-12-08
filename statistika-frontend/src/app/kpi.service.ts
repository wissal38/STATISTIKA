import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { KpiReport } from './kpi-report.model';

@Injectable({ providedIn: 'root' })
export class KpiService {
  constructor(private http: HttpClient) {}

  analyzeFile(file: File): Observable<KpiReport> {
    const formData = new FormData();
    formData.append('file', file, file.name);
    return this.http.post<KpiReport>('/api/kpi/analyze', formData);
  }
}
