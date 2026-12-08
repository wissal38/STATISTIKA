import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FileImportComponent } from '../shared/file-import.component';

@Component({
  selector: 'app-ur-navires',
  standalone: true,
  imports: [CommonModule, FileImportComponent],
  template: `
    <section class="ur-navires-page">
      <div class="page-header">
        <h1>UR & Navires</h1>
        <p>Trafic des unités roulantes et navires</p>
      </div>

      <!-- Section d'import -->
      <app-file-import
        category="ur-navires"
        endpoint="/api/import/manifeste"
        (importComplete)="onImportComplete($event)"
      />

      <!-- Section des statistiques -->
      <div class="stats-section">
        <h2>Statistiques UR & Navires</h2>
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-icon">🚗</div>
            <div class="stat-content">
              <h3>Unités roulantes</h3>
              <p class="stat-value">--</p>
              <p class="stat-label">Total importé</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">🚢</div>
            <div class="stat-content">
              <h3>Navires</h3>
              <p class="stat-value">--</p>
              <p class="stat-label">Total escales</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">📦</div>
            <div class="stat-content">
              <h3>Conteneurs</h3>
              <p class="stat-value">--</p>
              <p class="stat-label">TEU traités</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">⚓</div>
            <div class="stat-content">
              <h3>Trafic maritime</h3>
              <p class="stat-value">--</p>
              <p class="stat-label">Navires traités</p>
            </div>
          </div>
        </div>
      </div>
    </section>
  `,
  styles: [
    `
      .ur-navires-page { min-height: 100vh; padding: 32px; background: #f7f8fb; }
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
export class UrNaviresComponent {
  onImportComplete(result: any): void {
    console.log('Import completed for UR & Navires:', result);
    // Refresh statistics here
  }
}
