import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../environments/environment';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <main class="dashboard-page">
      <aside class="dashboard-sidebar">
        <div class="sidebar-brand">
          <div class="brand-mark">S</div>
          <div>
            <div class="brand-title">Statistika</div>
            <div class="brand-subtitle">Tableau de bord</div>
          </div>
        </div>

        <div class="sidebar-copy">
          Accédez rapidement à tous les tableaux ou rapports du trafic portuaire.
        </div>

        <nav class="sidebar-nav">
          <div class="nav-section">
            <div class="nav-section-title">Trafic marchandises</div>
            <a routerLink="/marchandises/trafic-general" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">inventory_2</span>
              Trafic général
            </a>
            <div class="nav-subtitle">Trafic par produit</div>
            <a routerLink="/marchandises/hydrocarbures" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">local_gas_station</span>
              Hydrocarbures
            </a>
            <a routerLink="/marchandises/autres-liquides" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">water_drop</span>
              Autres liquides en vrac
            </a>
            <a routerLink="/marchandises/vrac-alimentaire" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">agriculture</span>
              Vrac solides alimentaires
            </a>
            <a routerLink="/marchandises/vrac-industriel" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">factory</span>
              Vrac solides industriels
            </a>
            <a routerLink="/marchandises/generales-1" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">inventory</span>
              Marchandises générales I
            </a>
            <a routerLink="/marchandises/generales-2" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">inventory_2</span>
              Marchandises générales II
            </a>
            <a routerLink="/marchandises/generales-3" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">inventory_2</span>
              Marchandises générales III
            </a>
            <a routerLink="/marchandises/unitisees" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">view_in_ar</span>
              Marchandises unitisées
            </a>
            <a routerLink="/marchandises/par-escale" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">anchor</span>
              Trafic par escale
            </a>
            <div class="nav-subtitle">Trafic par pays</div>
            <a routerLink="/marchandises/par-pays/import" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">arrow_upward</span>
              Importations
            </a>
            <a routerLink="/marchandises/par-pays/export" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">arrow_downward</span>
              Exportations
            </a>
            <a routerLink="/marchandises/par-pavillon" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">flag</span>
              Trafic par pavillon
            </a>
            <a routerLink="/marchandises/par-concessionnaire" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">business</span>
              Concessionnaire / entrepreneur
            </a>
          </div>

          <div class="nav-section">
            <div class="nav-section-title">Trafic conteneurs</div>
            <a routerLink="/conteneurs/general" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">inventory_2</span>
              Trafic général
            </a>
            <a routerLink="/conteneurs/par-navire" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">directions_boat</span>
              Par type de navire
            </a>
            <a routerLink="/conteneurs/par-escale" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">schedule</span>
              Par escale
            </a>
            <a routerLink="/conteneurs/par-pays" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">public</span>
              Par pays
            </a>
            <a routerLink="/conteneurs/par-armateur" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">support_agent</span>
              Par armateur / consignataire
            </a>
            <a routerLink="/conteneurs/par-concessionnaire" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">apartment</span>
              Par concessionnaire
            </a>
          </div>

          <div class="nav-section">
            <div class="nav-section-title">Trafic UR</div>
            <a routerLink="/ur/general" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">local_shipping</span>
              Trafic général
            </a>
            <a routerLink="/ur/par-navire" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">directions_boat</span>
              UR par navire
            </a>
            <a routerLink="/ur/par-escale" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">schedule</span>
              UR par escale
            </a>
            <a routerLink="/ur/par-pays" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">public</span>
              UR par pays
            </a>
            <a routerLink="/ur/par-armateur" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">support_agent</span>
              UR par armateur / consignataire
            </a>
            <a routerLink="/ur/voitures-concess" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">directions_car</span>
              Voitures par concessionnaire
            </a>
            <a routerLink="/ur/voitures-armateur" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">directions_car</span>
              Voitures par armateur
            </a>
          </div>

          <div class="nav-section">
            <div class="nav-section-title">Trafic navires</div>
            <a routerLink="/navires/par-type" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">directions_boat</span>
              Par type de navire
            </a>
            <a routerLink="/navires/par-tjb" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">schedule</span>
              Par tranche TJB
            </a>
            <a routerLink="/navires/par-volume" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">bar_chart</span>
              Par tranche de volume
            </a>
            <a routerLink="/navires/par-armateur" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">support_agent</span>
              Par armateur / consignataire
            </a>
          </div>

          <div class="nav-section">
            <div class="nav-section-title">Indicateurs de rendement</div>
            <a routerLink="/kpis/attente-rade" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">schedule</span>
              Attente en rade (h)
            </a>
            <a routerLink="/kpis/escale-moyenne" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">timelapse</span>
              Escale moyenne (h)
            </a>
            <a routerLink="/kpis/taux-occupation" routerLinkActive="active" class="nav-link">
              <span class="material-symbols-outlined">stacked_line_chart</span>
              Taux d’occupation quai
            </a>
          </div>
        </nav>
      </aside>

      <section class="dashboard-main">
        <div class="page-top">
          <div>
            <span class="page-eyebrow">Tableau de bord</span>
            <h1>Bienvenue dans Statistika</h1>
            <p>Navigation premium avec accès rapide à toutes les rubriques trafic, conteneurs, UR, navires et KPIs.</p>
          </div>
          <div class="page-top-actions">
            <div class="filter-panel">
              <label>
                Année
                <select #yearSelect (change)="setYear(yearSelect.value)">
                  @for (year of yearOptions; track year) {
                    <option [value]="year" [selected]="year === selectedYear">{{ year }}</option>
                  }
                </select>
              </label>
              <label>
                Période
                <select #periodSelect (change)="setPeriod(periodSelect.value)">
                  <option value="year" [selected]="selectedPeriod === 'year'">Année entière</option>
                  <option value="semester1" [selected]="selectedPeriod === 'semester1'">1er semestre</option>
                  <option value="semester2" [selected]="selectedPeriod === 'semester2'">2e semestre</option>
                  <option value="quarter1" [selected]="selectedPeriod === 'quarter1'">1er trimestre</option>
                  <option value="quarter2" [selected]="selectedPeriod === 'quarter2'">2e trimestre</option>
                </select>
              </label>
            </div>
            <button class="btn-logout" type="button" (click)="logout()">🚪 Déconnexion</button>
            <div class="status-pill">Connecté</div>
          </div>
        </div>

        <div class="summary-grid">
          <article class="summary-card">
            <div class="summary-title">Escales totales</div>
            <div class="summary-value">{{ getKpiValue('Escales') }}</div>
            <div class="summary-meta">Période: {{ selectedPeriodLabel }}</div>
          </article>
          <article class="summary-card">
            <div class="summary-title">Import</div>
            <div class="summary-value">{{ getKpiValue('Import') }}</div>
            <div class="summary-meta">Volume estimé</div>
          </article>
          <article class="summary-card">
            <div class="summary-title">Export</div>
            <div class="summary-value">{{ getKpiValue('Export') }}</div>
            <div class="summary-meta">Volume estimé</div>
          </article>
          <article class="summary-card">
            <div class="summary-title">Ratio import/export</div>
            <div class="summary-value">{{ importExportRatio }}</div>
            <div class="summary-meta">Valeur analytique</div>
          </article>
        </div>

        <div class="hero-cards">
          @if (loading) {
            <div class="loading-state">Chargement des données...</div>
          } @else if (error) {
            <div class="error-state">{{ error }}</div>
          } @else {
            @for (kpi of kpiData; track kpi.label) {
              <article class="hero-card">
                <div>
                  <p class="hero-label">{{ kpi.periode || 'Données réelles' }}</p>
                  <h2>{{ kpi.label }}</h2>
                  <p class="hero-value">{{ kpi.valeur }}</p>
                </div>
                <span class="material-symbols-outlined hero-icon">{{ getIconForKpi(kpi.label) }}</span>
              </article>
            }
          }
        </div>
      </section>
    </main>
  `,
  styles: [
    `
    :host { display: block; min-height: 100vh; color: #1e293b; background: #f7f8fb; font-family: Inter, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; }
    .dashboard-page {
      display: grid;
      grid-template-columns: minmax(280px, 320px) 1fr;
      gap: 28px;
      max-width: 1480px;
      margin: 0 auto;
      padding: 28px;
    }
    .dashboard-sidebar {
      position: sticky;
      top: 28px;
      align-self: start;
      background: #ffffff;
      border-radius: 28px;
      box-shadow: 0 28px 80px rgba(43, 58, 97, 0.08);
      border: 1px solid rgba(15, 23, 42, 0.05);
      padding: 28px;
      display: flex;
      flex-direction: column;
      gap: 22px;
      min-height: calc(100vh - 56px);
    }
    .sidebar-brand {
      display: flex;
      align-items: center;
      gap: 14px;
    }
    .brand-mark {
      width: 48px;
      height: 48px;
      border-radius: 16px;
      display: grid;
      place-items: center;
      background: linear-gradient(135deg, #2f8cff 0%, #4b7dff 100%);
      color: #ffffff;
      font-weight: 700;
      font-size: 1.25rem;
      letter-spacing: -0.04em;
    }
    .brand-title { font-size: 1rem; font-weight: 700; color: #0f172a; }
    .brand-subtitle { font-size: 0.9rem; color: #64748b; }
    .sidebar-copy { color: #475569; font-size: 0.95rem; line-height: 1.7; }
    .sidebar-nav { display: grid; gap: 20px; }
    .nav-section { display: grid; gap: 10px; }
    .nav-section-title { font-size: 0.78rem; font-weight: 700; letter-spacing: 0.2em; text-transform: uppercase; color: #64748b; }
    .nav-subtitle { font-size: 0.82rem; font-weight: 600; color: #475569; margin-top: 12px; }
    .nav-link {
      display: grid;
      grid-template-columns: auto 1fr;
      gap: 14px;
      align-items: center;
      padding: 12px 16px;
      border-radius: 16px;
      color: #1e293b;
      text-decoration: none;
      font-weight: 500;
      background: #f8fafc;
      transition: transform 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
      border: 1px solid transparent;
    }
    .nav-link:hover {
      background: #eef2ff;
      transform: translateY(-1px);
      box-shadow: 0 10px 30px rgba(15, 23, 42, 0.06);
    }
    .nav-link.active {
      background: #eef4ff;
      border-color: #c7d2fe;
      color: #0f172a;
      box-shadow: inset 0 0 0 1px rgba(59, 130, 246, 0.15);
    }
    .material-symbols-outlined {
      font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
      font-size: 1.15rem;
      color: #2563eb;
      display: grid;
      place-items: center;
      width: 34px;
      height: 34px;
      border-radius: 12px;
      background: rgba(96, 165, 250, 0.12);
    }
    .dashboard-main {
      display: grid;
      gap: 24px;
    }
    .page-top {
      display: flex;
      justify-content: space-between;
      gap: 24px;
      align-items: flex-start;
      background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);
      border: 1px solid rgba(15, 23, 42, 0.08);
      border-radius: 28px;
      padding: 32px;
      box-shadow: 0 24px 80px rgba(15, 23, 42, 0.05);
    }
    .page-eyebrow {
      display: inline-flex;
      align-items: center;
      gap: 8px;
      padding: 8px 14px;
      border-radius: 999px;
      background: rgba(59, 130, 246, 0.1);
      color: #1d4ed8;
      font-size: 0.82rem;
      font-weight: 700;
      letter-spacing: 0.05em;
      text-transform: uppercase;
    }
    h1 { margin: 14px 0 10px; font-size: clamp(2.4rem, 2.2vw, 3.2rem); line-height: 1.05; }
    .page-top { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px; margin-bottom: 28px; }
    .page-top p { margin: 0; color: #475569; max-width: 44rem; }
    .page-top-actions { display: flex; align-items: center; gap: 16px; flex-wrap: wrap; }
    .filter-panel { display: flex; gap: 12px; flex-wrap: wrap; align-items: center; }
    .filter-panel label {
      display: flex;
      flex-direction: column;
      gap: 8px;
      font-size: 0.82rem;
      color: #475569;
    }
    .filter-panel select {
      min-width: 136px;
      padding: 10px 12px;
      border-radius: 12px;
      border: 1px solid #d1d5db;
      background: #ffffff;
      color: #0f172a;
    }
    .btn-logout {
      border: none;
      background: #f8fafc;
      color: #1f2937;
      font-weight: 700;
      border-radius: 12px;
      padding: 10px 16px;
      cursor: pointer;
      transition: background 0.2s, transform 0.2s;
    }
    .btn-logout:hover { background: #eff6ff; transform: translateY(-1px); }
    .status-pill {
      align-self: start;
      padding: 10px 16px;
      border-radius: 999px;
      background: #ecfdf5;
      color: #166534;
      font-weight: 700;
      font-size: 0.92rem;
    }
    .summary-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 16px;
      margin-bottom: 24px;
    }
    .summary-card {
      background: #ffffff;
      border-radius: 20px;
      padding: 22px;
      border: 1px solid rgba(15, 23, 42, 0.08);
      box-shadow: 0 18px 40px rgba(15, 23, 42, 0.04);
    }
    .summary-title {
      font-size: 0.8rem;
      text-transform: uppercase;
      color: #64748b;
      letter-spacing: 0.12em;
      margin-bottom: 10px;
    }
    .summary-value {
      font-size: 1.9rem;
      font-weight: 700;
      color: #0f172a;
      margin-bottom: 8px;
    }
    .summary-meta {
      font-size: 0.95rem;
      color: #475569;
    }
    .hero-cards {
      display: grid;
      grid-template-columns: repeat(3, minmax(0, 1fr));
      gap: 24px;
    }
    .hero-card {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 20px;
      background: #ffffff;
      border-radius: 24px;
      padding: 28px;
      border: 1px solid rgba(15, 23, 42, 0.08);
      box-shadow: 0 18px 45px rgba(15, 23, 42, 0.06);
    }
    .hero-label { margin: 0 0 8px; color: #64748b; font-size: 0.9rem; text-transform: uppercase; letter-spacing: 0.08em; }
    .hero-card h2 { margin: 0; font-size: 1.25rem; line-height: 1.3; color: #0f172a; }
    .hero-value { margin: 8px 0 0; font-size: 2rem; font-weight: 700; color: #2563eb; }
    .hero-icon {
      font-size: 2.15rem;
      color: #2563eb;
    }
    .loading-state, .error-state {
      grid-column: 1 / -1;
      padding: 40px;
      text-align: center;
      color: #64748b;
      font-size: 1.1rem;
    }
    .error-state { color: #dc2626; }
    @media (max-width: 1120px) {
      .dashboard-page { grid-template-columns: 1fr; padding: 20px; }
      .dashboard-sidebar { position: relative; top: 0; min-height: auto; }
      .hero-cards { grid-template-columns: 1fr; }
    }
    @media (max-width: 720px) {
      .dashboard-page { padding: 16px; }
      .dashboard-sidebar { padding: 22px; border-radius: 22px; }
      .page-top { padding: 24px; }
      .hero-card { padding: 22px; }
      .nav-link { padding: 12px 14px; }
      .material-symbols-outlined { width: 32px; height: 32px; }
    }
    `
  ]
})
export class DashboardComponent implements OnInit {
  kpiData: any[] = [];
  loading = true;
  error: string | null = null;
  selectedYear = new Date().getFullYear();
  yearOptions = [this.selectedYear, this.selectedYear - 1, this.selectedYear - 2];
  selectedPeriod: 'year' | 'semester1' | 'semester2' | 'quarter1' | 'quarter2' = 'year';

  constructor(private http: HttpClient, private router: Router) {}

  logout(): void {
    localStorage.removeItem('stat_access_token');
    localStorage.removeItem('stat_refresh_token');
    localStorage.removeItem('stat_user');
    this.router.navigate(['/login']);
  }

  ngOnInit() {
    this.loadDashboardData();
  }

  setYear(year: string): void {
    this.selectedYear = Number(year);
    this.loadDashboardData();
  }

  setPeriod(period: string): void {
    this.selectedPeriod = period as 'year' | 'semester1' | 'semester2' | 'quarter1' | 'quarter2';
    this.loadDashboardData();
  }

  get selectedPeriodLabel(): string {
    return this.selectedPeriod === 'year' ? 'Année entière'
      : this.selectedPeriod === 'semester1' ? '1er semestre'
      : this.selectedPeriod === 'semester2' ? '2e semestre'
      : this.selectedPeriod === 'quarter1' ? '1er trimestre'
      : '2e trimestre';
  }

  loadDashboardData() {
    const year = this.selectedYear;
    const body = {
      dateDebut: this.selectedPeriod === 'semester2' ? `${year}-07-01`
        : this.selectedPeriod === 'quarter2' ? `${year}-04-01`
        : `${year}-01-01`,
      dateFin: this.selectedPeriod === 'year' ? `${year}-12-31`
        : this.selectedPeriod === 'semester1' ? `${year}-06-30`
        : this.selectedPeriod === 'semester2' ? `${year}-12-31`
        : this.selectedPeriod === 'quarter1' ? `${year}-03-31`
        : `${year}-06-30`
    };

    this.loading = true;
    this.error = null;
    this.kpiData = [];

    this.http.post(`${environment.apiUrl}/statistiques/generer`, body)
      .subscribe({
        next: (response: any) => {
          if (response.success && response.data) {
            this.kpiData = this.formatKpiData(response.data);
          } else {
            this.kpiData = [];
            this.error = 'Aucune donnée disponible pour cette période.';
          }
          this.loading = false;
        },
        error: (err) => {
          console.error('❌ Dashboard: Error loading data', err);
          this.error = 'Impossible de charger les données : ' + (err.message || err.status);
          this.loading = false;
        }
      });
  }

  formatKpiData(data: any): any[] {
    const kpis = [];

    if (Array.isArray(data.dashboardKpis)) {
      kpis.push(...data.dashboardKpis);
    }

    if (data.dashboardKpis?.kpis) {
      kpis.push(...data.dashboardKpis.kpis);
    }

    if (data.traficGeneral) {
      kpis.push({
        label: 'Escales',
        valeur: data.traficGeneral.escales || 0,
        periode: 'Trafic général'
      });
    }

    if (data.hydrocarbures) {
      kpis.push({
        label: 'Hydrocarbures',
        valeur: data.hydrocarbures.volumeTotal || 0,
        periode: 'Marchandises'
      });
    }

    if (data.conteneursGeneral) {
      kpis.push({
        label: 'Conteneurs EVP',
        valeur: data.conteneursGeneral.conteneursPlein || 0,
        periode: 'Conteneurs'
      });
    }

    if (data.unitesRoulantes) {
      kpis.push({
        label: 'Unités roulantes',
        valeur: data.unitesRoulantes.totalUnitesRoulantes || 0,
        periode: 'UR'
      });
    }

    if (data.passagers) {
      kpis.push({
        label: 'Passagers',
        valeur: data.passagers.totalPassagers || 0,
        periode: 'Passagers'
      });
    }

    return kpis;
  }

  getKpiValue(query: string): string {
    const found = this.kpiData.find((item) => item.label?.toLowerCase().includes(query.toLowerCase()));
    if (!found || found.valeur == null) {
      return '—';
    }
    return this.formatValue(found.valeur);
  }

  getKpiNumber(query: string): number {
    const found = this.kpiData.find((item) => item.label?.toLowerCase().includes(query.toLowerCase()));
    const value = found?.valeur;
    return typeof value === 'number' ? value : Number(value ?? 0);
  }

  get importExportRatio(): string {
    const importValue = this.getKpiNumber('import');
    const exportValue = this.getKpiNumber('export');
    if (!importValue || !exportValue) {
      return '—';
    }
    return (importValue / exportValue).toFixed(2);
  }

  formatValue(value: any): string {
    if (value == null) return '—';
    if (typeof value === 'number') {
      return new Intl.NumberFormat('fr-FR').format(value);
    }
    return String(value);
  }

  getIconForKpi(label: string): string {
    const iconMap: Record<string, string> = {
      'Escales': 'anchor',
      'Période': 'calendar_month',
      'Tonnage import': 'upload',
      'Tonnage export': 'download',
      'Conteneurs EVP': 'inventory_2',
      'Passagers': 'groups'
    };
    return iconMap[label] || 'insights';
  }
}
