import { Component, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { KpiService } from './kpi.service';
import { KpiReport } from './kpi-report.model';

import { KpiHeaderComponent } from './kpi-header.component';
import { KpiGaugeComponent } from './kpi-gauge.component';
import { KpiDonutComponent } from './kpi-donut.component';

@Component({
  selector: 'app-kpi-dashboard',
  standalone: true,
  imports: [CommonModule, KpiHeaderComponent, KpiGaugeComponent, KpiDonutComponent],
  template: `
    <section class="kpi-dashboard">
      <div class="dashboard-toolbar">
        <div>
          <h2>Tableau de bord KPI</h2>
          <p>Analyse complète du fichier importé avec résumé global et détails par colonne.</p>
        </div>
        <label class="file-input-wrapper">
          <input type="file" accept=".csv,.xlsx,.txt" (change)="onFileSelected($event)" />
          <span>Choisir un fichier</span>
        </label>
      </div>

      <ng-container *ngIf="loading()">
        <div class="loader">Analyse en cours...</div>
      </ng-container>

      <ng-container *ngIf="errorMessage()">
        <div class="alert error">{{ errorMessage() }}</div>
      </ng-container>

      <ng-container *ngIf="report()">
        <app-kpi-header></app-kpi-header>

        <div class="dashboard-panels">
          <app-kpi-gauge label="Complétude" [value]="report()!.global.completenessRate" [max]="100" [min]="0"></app-kpi-gauge>
          <app-kpi-gauge label="Qualité" [value]="report()!.global.qualityScore" [max]="100" [min]="0"></app-kpi-gauge>
          <app-kpi-gauge label="Doublons" [value]="report()!.global.duplicatesRemoved" [max]="report()!.global.totalRows || 1" [min]="0"></app-kpi-gauge>
        </div>

        <div class="charts-grid">
          <div class="donuts-row">
            <app-kpi-donut
              *ngFor="let slice of columnTypeSlices()"
              [label]="slice.name"
              [percent]="slice.value"
              [color]="slice.color"
            ></app-kpi-donut>
          </div>

          <div class="summary-table-section">
            <h4>Détails par colonne</h4>
            <div class="table-container">
              <table class="stats-table">
                <thead>
                  <tr>
                    <th>Colonne</th>
                    <th>Min</th>
                    <th>Max</th>
                    <th>Moyenne</th>
                    <th>Médiane</th>
                    <th>Écart-type</th>
                    <th>% Manquantes</th>
                    <th>% Outliers</th>
                  </tr>
                </thead>
                <tbody>
                  <tr *ngFor="let column of columnEntries()">
                    <td>{{ column[0] }}</td>
                    <td>{{ column[1].min }}</td>
                    <td>{{ column[1].max }}</td>
                    <td>{{ column[1].mean | number:'1.2-2' }}</td>
                    <td>{{ column[1].median | number:'1.2-2' }}</td>
                    <td>{{ column[1].ecartType | number:'1.2-2' }}</td>
                    <td>{{ column[1].missingPercent }}%</td>
                    <td>{{ column[1].outliersPercent }}%</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </ng-container>

    </section>
  `,
  styles: [
    `
      .kpi-dashboard { padding: 28px; max-width: 1160px; margin: 0 auto; }
      .dashboard-toolbar { display: flex; justify-content: space-between; align-items: center; gap: 16px; margin-bottom: 22px; }
      .dashboard-toolbar h2 { margin: 0; font-size: 24px; color: #0f172a; }
      .dashboard-toolbar p { margin: 4px 0 0; color: #475569; font-size: 14px; }
      .file-input-wrapper { display: inline-flex; cursor: pointer; align-items: center; gap: 10px; padding: 12px 18px; border-radius: 999px; background: #0d6efd; color: #fff; font-weight: 700; }
      .file-input-wrapper input { position: absolute; opacity: 0; pointer-events: none; width: 1px; height: 1px; }
      .loader { padding: 24px; border-radius: 18px; background: #eff6ff; border: 1px solid #dbeafe; text-align: center; color: #0f172a; }
      .alert.error { margin-bottom: 18px; padding: 16px; border-radius: 16px; background: #f8d7da; color: #842029; border: 1px solid #f5c2c7; }
      .dashboard-panels { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; margin-bottom: 24px; }
      .charts-grid { display: grid; grid-template-columns: 1.4fr 1fr; gap: 20px; }
      .donuts-row { display: flex; flex-wrap: wrap; gap: 16px; }

      .summary-table-section { padding: 18px; border-radius: 20px; background: #fff; border: 1px solid #e9ecef; }
      .summary-table-section h4 { margin-bottom: 16px; font-size: 16px; color: #0f172a; }
      .stats-table { width: 100%; border-collapse: collapse; font-size: 13px; }
      .stats-table th, .stats-table td { padding: 12px 14px; border-bottom: 1px solid #f0f0f0; text-align: left; }
      .stats-table th { background: #f8fafc; color: #475569; font-weight: 600; }
      .stats-table tbody tr:hover td { background: #fafbff; }
    `
  ]
})
export class KpiDashboardComponent {
  loading = signal(false);
  errorMessage = signal('');
  report = signal<KpiReport | null>(null);

  constructor(private kpiService: KpiService) {}

  get columnEntries() {
    return computed(() => {
      if (!this.report()) {
        return [];
      }
      return Object.entries(this.report()!.columns);
    });
  }

  get columnTypeSlices() {
    return computed(() => {
      if (!this.report()) {
        return [];
      }
      return Object.entries(this.report()!.global.columnsByType).map(([name, value]) => ({ name, value, color: this.getColor(name) }));
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    if (!file) {
      return;
    }
    this.analyze(file);
  }

  private analyze(file: File): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.report.set(null);

    this.kpiService.analyzeFile(file).subscribe({
      next: (report) => {
        this.report.set(report);
        this.loading.set(false);
      },
      error: (error) => {
        this.errorMessage.set(error?.error?.message || 'Impossible d’analyser le fichier');
        this.loading.set(false);
      }
    });
  }

  private getColor(name: string): string {
    return name === 'numeric' ? '#0d6efd' : name === 'text' ? '#10b981' : name === 'fuchsia' ? '#8b5cf6' : '#f59e0b';
  }
}
