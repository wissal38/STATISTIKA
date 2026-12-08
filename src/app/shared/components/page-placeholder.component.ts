import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { TopbarComponent } from '../../layout/topbar/topbar.component';
import { StatistiqueService, FiltreStatistique } from '../../core/services/statistique.service';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-page-placeholder',
  standalone: true,
  imports: [CommonModule, FormsModule, TopbarComponent],
  template: `
    <div class="page-wrap">
      <app-topbar [titre]="titre"></app-topbar>
      <div class="page-content">
        <div class="placeholder-box">
          <div class="ph-icon">{{ icone }}</div>
          <div class="ph-titre">{{ titre }}</div>
          <div class="ph-desc">
            Cette page affiche une vue statique en attendant l’implémentation complète.
            Sélectionnez la période de statistiques ci-dessous pour filtrer les données.
          </div>

          <div class="period-form">
            <label>
              Début de période
              <input type="date" [(ngModel)]="fromDate" />
            </label>
            <label>
              Fin de période
              <input type="date" [(ngModel)]="toDate" />
            </label>
            <button type="button" (click)="applyPeriod()" [disabled]="!fromDate || !toDate">
              Appliquer
            </button>
          </div>

          <div class="endpoint-note">
            Endpoint : <code>{{ endpoint }}</code>
          </div>

          <div *ngIf="periodLabel" class="period-result">
            Période demandée : <strong>{{ periodLabel }}</strong>
          </div>

          <div *ngIf="loading" class="stats-state">Chargement des statistiques…</div>
          <div *ngIf="errorMessage" class="stats-state error">{{ errorMessage }}</div>
          <div *ngIf="stats" class="stats-grid">
            <div *ngFor="let item of statCards" class="stats-card">
              <div class="stats-label">{{ item.label }}</div>
              <div class="stats-value">{{ item.value }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .page-wrap { display: flex; flex-direction: column; height: 100%; }
    .page-content { flex: 1; padding: 32px; background: #111827; display: flex; align-items: center; justify-content: center; }
    .placeholder-box { background: #0f172a; border: 1px solid #1e293b; border-radius: 16px; padding: 44px 38px; text-align: center; max-width: 520px; color: #e2e8f0; box-shadow: 0 20px 60px rgba(15, 23, 42, 0.35); }
    .ph-icon { font-size: 44px; margin-bottom: 18px; }
    .ph-titre { font-size: 20px; font-weight: 700; color: #fff; margin-bottom: 12px; }
    .ph-desc { font-size: 13px; color: #94a3b8; line-height: 1.75; margin-bottom: 26px; }
    .period-form { display: grid; gap: 14px; margin: 0 auto 24px; max-width: 100%; text-align: left; }
    .period-form label { display: grid; gap: 8px; font-size: 13px; color: #cbd5e1; }
    .period-form input { width: 100%; border-radius: 10px; border: 1px solid #334155; background: #0f172a; color: #e2e8f0; padding: 10px 12px; }
    .period-form button { width: 100%; margin-top: 6px; border: none; border-radius: 10px; padding: 12px 16px; background: #2563eb; color: white; cursor: pointer; font-weight: 600; transition: background 0.2s ease; }
    .period-form button:disabled { background: #334155; cursor: not-allowed; }
    .period-form button:not(:disabled):hover { background: #1d4ed8; }
    .endpoint-note { font-size: 13px; color: #94a3b8; word-break: break-all; margin-top: 18px; }
    code { background: #15233c; padding: 3px 9px; border-radius: 6px; font-size: 12px; color: #93c5fd; }
    .period-result { margin-top: 18px; font-size: 14px; color: #f8fafc; }
    .stats-state { margin-top: 16px; font-size: 13px; color: #cbd5e1; }
    .stats-state.error { color: #fca5a5; }
    .stats-grid { display: grid; gap: 12px; margin-top: 16px; grid-template-columns: repeat(2, minmax(0, 1fr)); }
    .stats-card { padding: 16px; border-radius: 12px; background: #111827; border: 1px solid #334155; text-align: left; }
    .stats-label { font-size: 12px; color: #94a3b8; text-transform: uppercase; letter-spacing: 0.06em; margin-bottom: 8px; }
    .stats-value { font-size: 24px; font-weight: 700; color: #f8fafc; }
    @media (max-width: 640px) {
      .stats-grid { grid-template-columns: 1fr; }
    }
  `]
})
export class PagePlaceholderComponent implements OnInit {
  titre = '';
  icone = '📊';
  endpoint = '/api/...';
  fromDate = '';
  toDate = '';
  periodLabel = '';
  stats: any = null;
  statCards: Array<{ label: string; value: string }> = [];
  loading = false;
  errorMessage = '';
  private routeKey = '';

  constructor(
    private route: ActivatedRoute,
    private statistiqueService: StatistiqueService
  ) {}

  ngOnInit() {
    const d = this.route.snapshot.data;
    this.titre = d['titre'] ?? this.titre;
    this.icone = d['icone'] ?? this.icone;
    this.endpoint = d['endpoint'] ?? this.endpoint;
    this.routeKey = this.route.snapshot.url.join('/') || this.titre.toLowerCase();
  }

  applyPeriod() {
    if (!this.fromDate || !this.toDate) {
      this.periodLabel = '';
      this.stats = null;
      this.statCards = [];
      this.errorMessage = '';
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.periodLabel = `${this.fromDate} → ${this.toDate}`;

    const filtres: FiltreStatistique = {
      annee: Number(this.fromDate.slice(0, 4)),
      moisDebut: Number(this.fromDate.slice(5, 7)),
      moisFin: Number(this.toDate.slice(5, 7))
    };

    this.loadStats(filtres).subscribe({
      next: (response) => {
        this.stats = response;
        this.statCards = this.buildStatCards(response);
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Impossible de charger les statistiques depuis l’API.';
        this.stats = null;
        this.statCards = [];
        this.loading = false;
      }
    });
  }

  private loadStats(filtres: FiltreStatistique): Observable<any> {
    switch (this.routeKey) {
      case 'marchandises/hydrocarbures':
        return this.statistiqueService.getHydrocarbures(filtres);
      case 'marchandises/par-pays':
        return this.statistiqueService.getTraficParPays(filtres);
      case 'marchandises/par-pavillon':
        return this.statistiqueService.getTraficParPavillon(filtres);
      case 'conteneurs/general':
        return this.statistiqueService.getConteneursGeneral(filtres);
      case 'ur/general':
        return this.statistiqueService.getUnitesRoulantesByPort(filtres);
      case 'passagers/trafic':
        return this.statistiqueService.getPassagers(filtres);
      case 'kpis/attente-rade':
        return this.statistiqueService.getAttenteRade(filtres);
      case 'kpis/escale-moyenne':
        return this.statistiqueService.getEscaleMoyenne(filtres);
      case 'kpis/taux-occupation':
        return this.statistiqueService.getTauxOccupationQuais(filtres);
      case 'navires/par-type':
        return this.statistiqueService.getTraficNaviresParType(filtres);
      default:
        return this.statistiqueService.getTraficGeneral(filtres);
    }
  }

  private buildStatCards(response: any): Array<{ label: string; value: string }> {
    if (!response) {
      return [];
    }

    if (Array.isArray(response)) {
      return response.map((item: any, index: number) => ({
        label: item.pays || item.pavillon || item.typeNavire || `Élément ${index + 1}`,
        value: item.passagers != null ? `${item.passagers}` : item.navires != null ? `${item.navires}` : `${item.nombre ?? '—'}`
      }));
    }

    const entries = Object.entries(response as Record<string, unknown>);
    return entries.map(([key, value]) => ({
      label: this.formatLabel(key),
      value: this.formatValue(value)
    }));
  }

  private formatLabel(key: string): string {
    const labels: Record<string, string> = {
      totalPassagers: 'Total passagers',
      totalVehicules: 'Total véhicules',
      totalMotos: 'Total motos',
      escales: 'Nombre d’escales',
      volumeTotal: 'Volume total',
      fluxImport: 'Flux import',
      fluxExport: 'Flux export',
      conteneursEnTransit: 'Conteneurs en transit',
      conteneursVides: 'Conteneurs vides',
      conteneursPlein: 'Conteneurs pleins',
      totalUnitesRoulantes: 'Unités roulantes',
      camions: 'Camions',
      remorques: 'Remorques',
      transporteurs: 'Transporteurs',
      passagersCroisiere: 'Passagers croisière',
      passagersTransit: 'Passagers transit',
      attenteRadeHeures: 'Attente en rade (h)',
      dureeMoyenneHeures: 'Durée moyenne (h)',
      tauxOccupation: 'Taux occupation (%)',
      quaisDisponibles: 'Quais disponibles',
      quaisUtilises: 'Quais utilisés',
      typeNavire: 'Type de navire',
      nombre: 'Nombre'
    };
    return labels[key] ?? key;
  }

  private formatValue(value: unknown): string {
    if (value == null) {
      return '—';
    }
    if (typeof value === 'number') {
      return new Intl.NumberFormat('fr-FR').format(value);
    }
    return String(value);
  }
}
