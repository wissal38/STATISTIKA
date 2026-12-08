import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PassagerVehiculeRequest, ApiResponse } from '../models/user.model';

export interface FiltreStatistique {
  portCode?: string;
  annee?: number;
  moisDebut?: number;
  moisFin?: number;
}

@Injectable({ providedIn: 'root' })
export class StatistiqueService {
  private readonly API = environment.apiUrl;

  constructor(private http: HttpClient) {}

  private buildParams(filtres: FiltreStatistique): HttpParams {
    let p = new HttpParams();
    if (filtres.portCode) p = p.set('portCode', filtres.portCode);
    if (filtres.annee)    p = p.set('annee', filtres.annee);
    if (filtres.moisDebut) p = p.set('moisDebut', filtres.moisDebut);
    if (filtres.moisFin)   p = p.set('moisFin', filtres.moisFin);
    return p;
  }

  // Dashboard
  getDashboardKpis(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/dashboard/kpis`, { params: this.buildParams(filtres) });
  }

  // Marchandises
  getTraficGeneral(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/marchandises/trafic-general`, { params: this.buildParams(filtres) });
  }

  getHydrocarbures(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/marchandises/hydrocarbures`, { params: this.buildParams(filtres) });
  }

  getTraficParPays(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/marchandises/par-pays`, { params: this.buildParams(filtres) });
  }

  getTraficParPavillon(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/marchandises/par-pavillon`, { params: this.buildParams(filtres) });
  }

  // Conteneurs
  getConteneursGeneral(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/conteneurs/general`, { params: this.buildParams(filtres) });
  }

  getConteneursParPays(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/conteneurs/par-pays`, { params: this.buildParams(filtres) });
  }

  // Unités roulantes
  getUnitesRoulantesByPort(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/ur/general`, { params: this.buildParams(filtres) });
  }

  getUnitesRoulantesParPays(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/ur/par-pays`, { params: this.buildParams(filtres) });
  }

  // Passagers
  getPassagers(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/passagers/trafic`, { params: this.buildParams(filtres) });
  }

  saisirPassagers(data: PassagerVehiculeRequest): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.API}/passagers/saisie`, data);
  }

  // KPIs
  getAttenteRade(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/kpis/attente-rade`, { params: this.buildParams(filtres) });
  }

  getEscaleMoyenne(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/kpis/escale-moyenne`, { params: this.buildParams(filtres) });
  }

  getTauxOccupationQuais(filtres: FiltreStatistique): Observable<any> {
    return this.http.get(`${this.API}/kpis/taux-occupation`, { params: this.buildParams(filtres) });
  }
}
