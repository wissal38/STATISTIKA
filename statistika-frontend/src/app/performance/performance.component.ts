import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FileImportComponent } from '../shared/file-import.component';

@Component({
  selector: 'app-performance',
  standalone: true,
  imports: [CommonModule, FileImportComponent],
  template: `
    <section class="performance-page">
      <div class="page-header">
        <h1>Performance Portuaire</h1>
        <p>Indicateurs de performance et d'efficacité du port</p>
      </div>

      <!-- Section d'import -->
      <app-file-import
        category="performance"
        endpoint="/api/import/escales"
        (importComplete)="onImportComplete($event)"
      />

      <!-- Section des statistiques -->
      <div class="stats-section">
        <h2>Statistiques de performance</h2>
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-icon">⚡</div>
            <div class="stat-content">
              <h3>Taux d'occupation</h3>
              <p class="stat-value">-- %</p>
              <p class="stat-label">Global</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">🚢</div>
            <div class="stat-content">
              <h3>Navires traités</h3>
              <p class="stat-value">--</p>
              <p class="stat-label">Ce mois</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">⏱️</div>
            <div class="stat-content">
              <h3>Temps d'attente</h3>
              <p class="stat-value">-- h</p>
              <p class="stat-label">Moyenne</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">📈</div>
            <div class="stat-content">
              <h3>Productivité</h3>
              <p class="stat-value">-- t/h</p>
              <p class="stat-label">Moyenne</p>
            </div>
          </div>
        </div>
      </div>
    </section>
  `,
  styles: [
    `
      .performance-page { min-height: 100vh; padding: 32px; background: #f7f8fb; }
      .page-header { margin-bottom: 32px; }
      .page-header h1 { margin: 0 0 8px; font-size: 28px; font-weight: 700; color: #1a1a2e; }
      .page-header p { margin: 0; color: #64748b; font-size: 14px; }
      
      .stats-section { margin-top: 32px; }
      .stats-section h2 { margin: 0 0 20px; font-size: 20px; font-weight: 600; color: #1a1a2e; }
      
      .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 20px; }
      .stat-card { background: #fff; border-radius: 16px; padding: 24px; display: flex; gap: 16px; box-shadow: 0 4px 12px rgba(15, 23, 42, 0.05); }
      .stat-icon { width: 56px; height: 56px; border-radius: 12px; background: #eff6ff; display: grid; place-items: center; font-size: 28px; }
      .stat-content { flex: 1; }
      .stat-content h3 { margin: 0 0 8px; font-size: 16px; font-weight: 600; color: #1a1a2e; }
      .stat-value { margin: 0 0 4px; font-size: 28px; font-weight: 700; color: #0d6efd; }
      .stat-label { margin: 0; font-size: 13px; color: #64748b; }
    `
  ]
})
export class PerformanceComponent {
  onImportComplete(result: any): void {
    console.log('Import completed for Performance:', result);
    // Refresh statistics here
  }
}
