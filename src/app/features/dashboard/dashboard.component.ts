import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TopbarComponent } from '../../layout/topbar/topbar.component';
import { AuthService } from '../../core/services/auth.service';
import { StatistiqueService, FiltreStatistique } from '../../core/services/statistique.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, TopbarComponent],
  template: `
    <div class="page-wrap">
      <app-topbar titre="Tableau de bord"></app-topbar>

      <div class="page-content">
        <div class="dashboard-header">
          <div>
            <div class="page-eyebrow">Tableau de bord analytique</div>
            <h1>Vue globale des KPI portuaires</h1>
            <p>Suivez les tendances, comparez les ports et accédez rapidement aux rapports clés.</p>
          </div>

          <div class="dashboard-meta">
            <div class="dashboard-user">
              <span>Bienvenue,</span>
              <strong>{{ authService.currentUser()?.prenom }} {{ authService.currentUser()?.nom }}</strong>
              <span>— {{ authService.currentUser()?.portNom }}</span>
            </div>
            <div class="filter-group">
              <label>
                Année
                <select (change)="setYear($event.target.value)">
                  @for (year of yearOptions; track year) {
                    <option [selected]="year === selectedYear">{{ year }}</option>
                  }
                </select>
              </label>
              <label>
                Période
                <select (change)="setPeriod($event.target.value)">
                  <option [selected]="selectedPeriod === 'year'">Année entière</option>
                  <option [selected]="selectedPeriod === 'semester'">1er semestre</option>
                  <option [selected]="selectedPeriod === 'quarter'">1er trimestre</option>
                </select>
              </label>
            </div>
            <button class="btn-logout" (click)="logout()">🚪 Déconnexion</button>
          </div>
        </div>

        <div class="dashboard-menu">
          <div class="section-title">Accès rapide</div>
          <div class="menu-grid">
            @for (item of menuItems; track item.label) {
              <a class="menu-card" [routerLink]="item.route">
                <div class="menu-icon">{{ item.icon }}</div>
                <div class="menu-label">{{ item.label }}</div>
              </a>
            }
          </div>
        </div>

        <div class="kpi-grid">
          @for (kpi of kpis; track kpi.label) {
            <div class="kpi-card">
              <div class="kpi-icon">{{ kpi.icon }}</div>
              <div class="kpi-body">
                <div class="kpi-label">{{ kpi.label }}</div>
                <div class="kpi-value">{{ kpi.value }}</div>
                <div class="kpi-unit">{{ kpi.unit }}</div>
              </div>
            </div>
          }
        </div>

        <div class="insights-grid">
          <div class="insight-card">
            <div class="insight-label">Top port par escales</div>
            <div class="insight-value">{{ topPortByEscales.port }}</div>
            <div class="insight-meta">{{ topPortByEscales.escales | number }} escales</div>
          </div>
          <div class="insight-card">
            <div class="insight-label">Meilleur port import</div>
            <div class="insight-value">{{ topImportPort.port }}</div>
            <div class="insight-meta">{{ topImportPort.import | number }} T</div>
          </div>
          <div class="insight-card">
            <div class="insight-label">Meilleur port export</div>
            <div class="insight-value">{{ topExportPort.port }}</div>
            <div class="insight-meta">{{ topExportPort.export | number }} T</div>
          </div>
        </div>

        <div class="section-title">Résumé par port — {{ selectedYear }}</div>
        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th>Port</th>
                <th class="num">Escales</th>
                <th class="num">Import (T)</th>
                <th class="num">Export (T)</th>
                <th class="num">Conteneurs (EVP)</th>
                <th class="num">Passagers</th>
              </tr>
            </thead>
            <tbody>
              @for (row of tableauPorts; track row.port) {
                <tr>
                  <td class="port-cell">{{ row.port }}</td>
                  <td class="num">{{ row.escales | number }}</td>
                  <td class="num">{{ row.import | number }}</td>
                  <td class="num">{{ row.export | number }}</td>
                  <td class="num">{{ row.conteneurs | number }}</td>
                  <td class="num">{{ row.passagers | number }}</td>
                </tr>
              }
            </tbody>
            <tfoot>
              <tr class="total-row">
                <td>TOTAL</td>
                <td class="num">{{ getTotalEscales() | number }}</td>
                <td class="num">{{ getTotalImport() | number }}</td>
                <td class="num">{{ getTotalExport() | number }}</td>
                <td class="num">—</td>
                <td class="num">—</td>
              </tr>
            </tfoot>
          </table>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .page-wrap { display: flex; flex-direction: column; height: 100%; }
    .page-content { flex: 1; padding: 24px; overflow-y: auto; background: #f5f7fa; }
    .welcome { 
      font-size: 14px; color: #555; margin-bottom: 20px; 
      display: flex; align-items: center; justify-content: space-between;
    }
    .btn-logout {
      background: #dc3545; color: white; border: none; padding: 8px 16px;
      border-radius: 6px; font-size: 13px; font-weight: 500; cursor: pointer;
      transition: background 0.15s; display: flex; align-items: center; gap: 6px;
    }
    .btn-logout:hover { background: #c82333; }
    .kpi-grid {
      display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 14px; margin-bottom: 28px;
    }
    .kpi-card {
      background: white; border-radius: 10px; padding: 16px 18px;
      border: 1px solid #e8ecf0; display: flex; align-items: center; gap: 14px;
    }
    .menu-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 14px;
      margin-bottom: 28px;
    }
    .menu-card {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 16px 18px;
      border-radius: 12px;
      background: white;
      border: 1px solid #e8ecf0;
      text-decoration: none;
      color: inherit;
      transition: transform .18s ease, box-shadow .18s ease, border-color .18s ease;
    }
    .menu-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 10px 24px rgba(45, 65, 89, .08);
      border-color: #d1d9e6;
    }
    .menu-icon {
      font-size: 26px;
      width: 42px;
      height: 42px;
      display: grid;
      place-items: center;
      background: #f4f7fb;
      border-radius: 50%;
    }
    .menu-label {
      font-size: 14px;
      font-weight: 600;
      color: #1a1a2e;
    }
    .kpi-icon { font-size: 28px; }
    .kpi-label { font-size: 12px; color: #888; margin-bottom: 4px; }
    .kpi-value { font-size: 22px; font-weight: 600; color: #1a1a2e; line-height: 1; }
    .kpi-unit { font-size: 11px; color: #aaa; margin-top: 2px; }
    .section-title { font-size: 14px; font-weight: 600; color: #1a1a2e; margin-bottom: 12px; }
    .table-wrap { background: white; border-radius: 10px; border: 1px solid #e8ecf0; overflow: auto; }
    .data-table { width: 100%; border-collapse: collapse; font-size: 13px; }
    .data-table th {
      background: #f8f9fa; padding: 10px 14px; text-align: left;
      font-weight: 600; color: #444; border-bottom: 1px solid #e8ecf0;
      font-size: 12px; text-transform: uppercase; letter-spacing: 0.4px;
    }
    .data-table td { padding: 10px 14px; border-bottom: 1px solid #f0f0f0; color: #333; }
    .data-table tr:last-child td { border-bottom: none; }
    .data-table tr:hover td { background: #fafbfc; }
    .num { text-align: right; font-variant-numeric: tabular-nums; }
    .port-cell { font-weight: 500; }
    .total-row td { font-weight: 600; background: #f0f4f8 !important; color: #1a1a2e; }
  `]
})
export class DashboardComponent implements OnInit {  menuItems = [
    { icon: '📦', label: 'Trafic Marchandises', route: '/marchandises/trafic-general' },
    { icon: '🔲', label: 'Trafic des conteneurs', route: '/conteneurs/general' },
    { icon: '🚛', label: 'Trafic des UR', route: '/ur/general' },
    { icon: '', label: 'Trafic Passagers', route: '/passagers/trafic' },
    { icon: '🛳️', label: 'Trafic Croisiéristes', route: '/passagers/croisiere' },
    { icon: '📊', label: 'Indicateurs de rendement', route: '/kpis/attente-rade' },
    { icon: '📁', label: 'Import fichier avec période', route: '/import-file' },
  ];
  kpis = [
    { icon: '⚓', label: 'Escales totales', value: '4 832', unit: 'escales — 2025' },
    { icon: '📦', label: 'Tonnage import', value: '12.4', unit: 'millions de tonnes' },
    { icon: '🚢', label: 'Tonnage export', value: '7.8', unit: 'millions de tonnes' },
    { icon: '🔲', label: 'Conteneurs EVP', value: '218 500', unit: 'EVP traités' },
    { icon: '👥', label: 'Passagers', value: '1.2', unit: 'millions' },
  ];

  tableauPorts = [
    { port: 'La Goulette', escales: 1240, import: 1850000, export: 920000, conteneurs: 42000, passagers: 680000 },
    { port: 'Rades',       escales: 1480, import: 3200000, export: 1100000, conteneurs: 98000, passagers: 0 },
    { port: 'Bizerte',     escales: 380,  import: 720000,  export: 540000,  conteneurs: 12000, passagers: 0 },
    { port: 'Sousse',      escales: 620,  import: 1400000, export: 680000,  conteneurs: 28000, passagers: 42000 },
    { port: 'Sfax',        escales: 710,  import: 1900000, export: 2200000, conteneurs: 22000, passagers: 0 },
    { port: 'Gabès',       escales: 290,  import: 980000,  export: 1400000, conteneurs: 8000,  passagers: 0 },
    { port: 'Zarzis',      escales: 112,  import: 210000,  export: 380000,  conteneurs: 3500,  passagers: 0 },
  ];

  selectedYear = new Date().getFullYear();
  yearOptions = [this.selectedYear, this.selectedYear - 1, this.selectedYear - 2];
  selectedPeriod: 'year' | 'semester' | 'quarter' = 'year';

  constructor(
    public authService: AuthService,
    private statistiqueService: StatistiqueService
  ) {}

  ngOnInit() {
    this.loadDashboardData();
  }

  setYear(year: string): void {
    this.selectedYear = Number(year);
    this.loadDashboardData();
  }

  setPeriod(period: string): void {
    this.selectedPeriod = period as 'year' | 'semester' | 'quarter';
    this.loadDashboardData();
  }

  get periodLabel(): string {
    switch (this.selectedPeriod) {
      case 'semester': return '1er semestre';
      case 'quarter': return '1er trimestre';
      default: return 'Année entière';
    }
  }

  loadDashboardData() {
    const filtres: FiltreStatistique = {
      annee: this.selectedYear,
      moisDebut: 1,
      moisFin: 12
    };

    if (this.selectedPeriod === 'semester') {
      filtres.moisDebut = 1;
      filtres.moisFin = 6;
    } else if (this.selectedPeriod === 'quarter') {
      filtres.moisDebut = 1;
      filtres.moisFin = 3;
    }

    // Load KPIs
    this.statistiqueService.getDashboardKpis(filtres).subscribe({
      next: (data: any) => {
        const kpiRows = this.extractKpis(data);
        if (kpiRows.length > 0) {
          this.kpis = this.formatKpis(kpiRows);
        }
      },
      error: (err: any) => {
        console.error('Error loading dashboard KPIs:', err);
      }
    });

    // Load port table data
    this.statistiqueService.getTraficGeneral({ ...filtres, portCode: undefined }).subscribe({
      next: (data: any) => {
        const rows = this.extractPortRows(data);
        if (rows.length > 0) {
          this.tableauPorts = rows.map((row: any) => ({
            port: row.port || row.nomPort || row.portNom || row.libelle || '—',
            escales: Number(row.escales ?? row.nbEscales ?? row.count ?? 0),
            import: Number(row.import ?? row.tonnageImport ?? row.importTonnage ?? 0),
            export: Number(row.export ?? row.tonnageExport ?? row.exportTonnage ?? 0),
            conteneurs: Number(row.conteneurs ?? row.evp ?? row.containers ?? 0),
            passagers: Number(row.passagers ?? row.passager ?? row.passenger ?? 0)
          }));
        }
      },
      error: (err: any) => {
        console.error('Error loading port data:', err);
      }
    });
  }

  private extractKpis(data: any): any[] {
    if (!data) return [];
    if (Array.isArray(data)) return data;
    if (Array.isArray(data.dashboardKpis)) return data.dashboardKpis;
    if (data.dashboardKpis && Array.isArray(data.dashboardKpis.kpis)) return data.dashboardKpis.kpis;
    if (Array.isArray(data.kpis)) return data.kpis;
    return [];
  }

  private extractPortRows(data: any): any[] {
    if (!data) return [];
    if (Array.isArray(data)) return data;
    const keys = ['rows', 'portRows', 'ports', 'tableauPorts', 'data'];
    for (const key of keys) {
      if (Array.isArray(data[key])) return data[key];
    }
    return [];
  }

  get topPortByEscales() {
    if (this.tableauPorts.length === 0) {
      return { port: '—', escales: 0, import: 0, export: 0 };
    }
    return this.tableauPorts.reduce((best, row) => row.escales > best.escales ? row : best, this.tableauPorts[0]);
  }

  get topImportPort() {
    if (this.tableauPorts.length === 0) {
      return { port: '—', import: 0 };
    }
    return this.tableauPorts.reduce((best, row) => row.import > best.import ? row : best, this.tableauPorts[0]);
  }

  get topExportPort() {
    if (this.tableauPorts.length === 0) {
      return { port: '—', export: 0 };
    }
    return this.tableauPorts.reduce((best, row) => row.export > best.export ? row : best, this.tableauPorts[0]);
  }

  formatKpis(data: any[]): Array<{ icon: string; label: string; value: string; unit: string }> {
    if (!data || data.length === 0) {
      return this.kpis; // Return defaults if no data
    }

    return data.map((item: any) => ({
      icon: this.getIconForLabel(item.label),
      label: item.label,
      value: this.formatValue(item.valeur),
      unit: item.periode || 'Données réelles'
    }));
  }

  getIconForLabel(label: string): string {
    const iconMap: Record<string, string> = {
      'Escales': '⚓',
      'Période': '📅',
      'Tonnage import': '📦',
      'Tonnage export': '🚢',
      'Conteneurs EVP': '🔲',
      'Passagers': '👥'
    };
    return iconMap[label] || '📊';
  }

  formatValue(value: any): string {
    if (value == null) return '—';
    if (typeof value === 'number') {
      return new Intl.NumberFormat('fr-FR').format(value);
    }
    return String(value);
  }

  logout(): void {
    this.authService.logout();
  }

  getTotalEscales() { return this.tableauPorts.reduce((s, r) => s + r.escales, 0); }
  getTotalImport()  { return this.tableauPorts.reduce((s, r) => s + r.import,  0); }
  getTotalExport()  { return this.tableauPorts.reduce((s, r) => s + r.export,  0); }
}
