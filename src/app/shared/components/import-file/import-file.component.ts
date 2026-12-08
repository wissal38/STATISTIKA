import { Component, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface KpiStatistiques {
  totalLignes: number;
  lignesNettoyees: number;
  lignesImportees: number;
  doublonsElimines: number;
  valeursManquantesRemplacees: number;
  tauxNettoyage: number;
  tauxReussite: number;
  tauxDoublons: number;
  statistiquesColonnes?: Record<string, KpiStatistiquesColonne>;
  resumeNettoyage?: string;
}

export interface KpiStatistiquesColonne {
  nomColonne: string;
  totalValeurs: number;
  valeursManquantes: number;
  valeursRemplacees: number;
  tauxRemplissage: number;
  typeDonnees: string;
}

export interface ImportResult {
  totalLignes: number;
  importees: number;
  rejetees: number;
  erreurs: Array<{ numeroLigne: number; message: string }>;
  anomalies: Array<{ numeroLigne: number; champ: string; message: string }>;
  kpiStatistiques?: KpiStatistiques;
}

export interface StatistiqueResult {
  success: boolean;
  message: string;
  periode: {
    dateDebut: string;
    dateFin: string;
    annee: number;
    moisDebut: number;
    moisFin: number;
  };
  data: any;
  tableau: Array<{ categorie: string; valeur: any }>;
}

@Component({
  selector: 'app-import-file',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="import-file-card">
      <h2>Import de données</h2>
      <p class="subtitle">Importez vos fichiers (.csv, .xlsx, .txt) pour générer les statistiques.</p>

      <!-- Sélecteur de période -->
      <div class="period-selector">
        <div class="form-group">
          <label for="dateDebut">Date début</label>
          <input 
            type="date" 
            id="dateDebut" 
            [value]="dateDebut()" 
            (input)="dateDebut.set($any($event.target).value)"
            class="form-input"
          />
        </div>
        <div class="form-group">
          <label for="dateFin">Date fin</label>
          <input 
            type="date" 
            id="dateFin" 
            [value]="dateFin()" 
            (input)="dateFin.set($any($event.target).value)"
            class="form-input"
          />
        </div>
      </div>

      <!-- Zone d'upload -->
      <div class="upload-zone" [class.drag-over]="isDragOver()" (dragover)="onDragOver($event)" (dragleave)="onDragLeave($event)" (drop)="onDrop($event)">
        <input 
          type="file" 
          #fileInput
          accept=".csv,.xlsx,.txt" 
          (change)="onFileSelected($event)" 
          class="file-input"
          [disabled]="loading()"
        />
        <div class="upload-content">
          <div class="upload-icon">📁</div>
          <p class="upload-text">
            @if (selectedFile()) {
              <span class="file-name">{{ selectedFile()!.name }}</span>
            } @else {
              Glissez-déposez votre fichier ou cliquez pour sélectionner
            }
          </p>
          <p class="upload-hint">Formats acceptés : CSV, XLSX, TXT</p>
        </div>
        <button 
          type="button" 
          class="btn-browse" 
          (click)="fileInput.click()"
          [disabled]="loading()"
        >
          Parcourir
        </button>
      </div>

      <!-- Bouton d'import -->
      <button 
        type="button" 
        class="btn-import" 
        [disabled]="!canImport() || loading()" 
        (click)="importFile()"
      >
        @if (loading()) {
          <span class="spinner"></span>
          <span>Importation en cours...</span>
        } @else {
          <span>Importer</span>
        }
      </button>

      <!-- Barre de progression -->
      @if (loading()) {
        <div class="progress-container">
          <div class="progress-bar" [style.width.%]="progress()"></div>
          <span class="progress-text">{{ progress() }}%</span>
        </div>
      }

      <!-- Messages de retour -->
      @if (errorMessage()) {
        <div class="alert error">
          <div class="alert-icon">⚠️</div>
          <div class="alert-content">
            <strong>Erreur</strong>
            <p>{{ errorMessage() }}</p>
          </div>
        </div>
      }

      @if (successMessage()) {
        <div class="alert success">
          <div class="alert-icon">✅</div>
          <div class="alert-content">
            <strong>Succès</strong>
            <p>{{ successMessage() }}</p>
          </div>
        </div>
      }

      <!-- Rapport d'import -->
      @if (importResult() && importResult()!.erreurs && importResult()!.erreurs.length > 0) {
        <div class="report-section">
          <h3>Erreurs détectées</h3>
          <div class="report-stats">
            <div class="stat-item">
              <span class="stat-value">{{ importResult()!.totalLignes }}</span>
              <span class="stat-label">Total lignes</span>
            </div>
            <div class="stat-item">
              <span class="stat-value success">{{ importResult()!.importees }}</span>
              <span class="stat-label">Importées</span>
            </div>
            <div class="stat-item">
              <span class="stat-value error">{{ importResult()!.rejetees }}</span>
              <span class="stat-label">Rejetées</span>
            </div>
          </div>
          <div class="report-summary">
            <p>{{ importResult()!.erreurs.length }} erreur(s) détectée(s) sur le fichier. Les détails ligne par ligne ne sont pas affichés.</p>
          </div>
        </div>
      }

      @if (importResult() && importResult()!.anomalies && importResult()!.anomalies.length > 0) {
        <div class="report-section warning">
          <h3>⚠️ Résumé des anomalies détectées</h3>
          <div class="report-stats">
            <div class="stat-item">
              <span class="stat-value warning">{{ importResult()!.anomalies.length }}</span>
              <span class="stat-label">Anomalies totales</span>
            </div>
          </div>
        </div>
      }

      <!-- Dashboard KPI de nettoyage -->
      @if (importResult() && importResult()?.kpiStatistiques) {
        <div class="stats-section">
          <div class="dashboard-header">
            <div class="dashboard-header-main">
              <div class="dashboard-icon">📊</div>
              <div>
                <h3>Dashboard statistique du fichier</h3>
                <p>Vue d’ensemble des données détectées dans le fichier importé.</p>
              </div>
            </div>
            <div class="dashboard-badge">Fichier traité</div>
          </div>

          <div class="category-toolbar" role="tablist" aria-label="Catégories du fichier">
            @for (category of categoryTabs(); track category.key) {
              <button
                type="button"
                class="category-tab"
                [class.active]="activeCategory() === category.key"
                (click)="activeCategory.set(category.key)"
              >
                <span class="category-icon">{{ category.icon }}</span>
                <span>{{ category.label }}</span>
              </button>
            }
          </div>

          <div class="category-summary-box">
            <strong>{{ activeCategoryLabel() }}</strong>
            <p>{{ categorySummary() }}</p>
          </div>

          <div class="dashboard-grid">
            @for (metric of dashboardMetrics(); track metric.label) {
              <div class="metric-card">
                <div class="metric-head">
                  <span class="metric-icon">{{ metric.icon }}</span>
                  <span class="metric-label">{{ metric.label }}</span>
                </div>
                <div class="gauge-card">
                  <div class="gauge-ring" [style.--percent]="metric.progress" [style.--gauge-color]="metric.color">
                    <div class="gauge-inner">
                      <div class="gauge-value">{{ metric.value }}</div>
                      <div class="gauge-unit">{{ metric.unit }}</div>
                    </div>
                  </div>
                </div>
              </div>
            }
          </div>

          <div class="charts-grid">
            <div class="chart-card chart-card-wide">
              <div class="chart-card-header">
                <h4>Bar chart — complétude par colonne</h4>
              </div>

              <div class="bar-list">
                @for (column of columnBars(); track column.nomColonne) {
                  <div class="bar-row">
                    <div class="bar-row-top">
                      <span>{{ column.nomColonne }}</span>
                      <small>{{ column.tauxRemplissage | number:'1.0-0' }}%</small>
                    </div>
                    <div class="bar-track">
                      <div class="bar-fill" [style.width.%]="column.tauxRemplissage" [style.background]="column.color"></div>
                    </div>
                    <div class="bar-meta">
                      <span>Valeurs manquantes : {{ column.valeursManquantes }}</span>
                      <span>Remplacées : {{ column.valeursRemplacees }}</span>
                    </div>
                  </div>
                }
              </div>
            </div>

            <div class="donut-stack">
              <div class="chart-card">
                <div class="chart-card-header">
                  <h4>Donut — qualité du fichier</h4>
                </div>
                <div class="donut-layout">
                  <div class="donut-ring" [style.--donut-percent]="qualityScore()">
                    <div class="donut-inner">
                      <span>{{ qualityScore() | number:'1.0-0' }}%</span>
                      <small>Qualité</small>
                    </div>
                  </div>
                  <div class="donut-legend">
                    <div class="legend-item">
                      <span class="legend-dot success"></span>
                      <span>Complétude moyenne : {{ averageFillRate() | number:'1.0-0' }}%</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-dot warning"></span>
                      <span>Lignes analysées : {{ importResult()?.kpiStatistiques?.totalLignes ?? 0 }}</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-dot danger"></span>
                      <span>Valeurs manquantes : {{ totalMissingValues() }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div class="chart-card">
                <div class="chart-card-header">
                  <h4>Donut — couverture d’import</h4>
                </div>
                <div class="donut-layout">
                  <div class="donut-ring" [style.--donut-percent]="importCoverageScore()">
                    <div class="donut-inner">
                      <span>{{ importCoverageScore() | number:'1.0-0' }}%</span>
                      <small>Importées</small>
                    </div>
                  </div>
                  <div class="donut-legend">
                    <div class="legend-item">
                      <span class="legend-dot success"></span>
                      <span>Importées : {{ importResult()?.importees ?? 0 }}</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-dot danger"></span>
                      <span>Rejetées : {{ importResult()?.rejetees ?? 0 }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          @if (statistiqueResult() && statistiqueResult()!.success) {
            <div class="summary-table-section">
              <h4>Résumé statistique généré</h4>
              <div class="table-container">
                <table class="stats-table">
                  <thead>
                    <tr>
                      <th>Catégorie</th>
                      <th>Valeur</th>
                    </tr>
                  </thead>
                  <tbody>
                    @for (row of statistiqueResult()!.tableau; track row.categorie) {
                      <tr>
                        <td>{{ row.categorie }}</td>
                        <td>{{ row.valeur }}</td>
                      </tr>
                    }
                  </tbody>
                </table>
              </div>
            </div>
          }
        </div>
      }
    </div>
  `,
  styles: [`
    .import-file-card {
      max-width: 900px;
      margin: 24px auto;
      background: white;
      border-radius: 12px;
      padding: 32px;
      box-shadow: 0 8px 30px rgba(0,0,0,0.06);
    }

    h2 {
      font-size: 24px;
      font-weight: 600;
      color: #1a1a2e;
      margin-bottom: 8px;
    }

    .subtitle {
      color: #666;
      font-size: 14px;
      margin-bottom: 24px;
    }

    .period-selector {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 16px;
      margin-bottom: 24px;
    }

    .form-group {
      display: flex;
      flex-direction: column;
      gap: 6px;
    }

    .form-group label {
      font-size: 13px;
      font-weight: 500;
      color: #444;
    }

    .form-input {
      padding: 10px 12px;
      border: 1px solid #e8ecf0;
      border-radius: 8px;
      font-size: 14px;
      font-family: inherit;
      transition: border-color 0.15s;
    }

    .form-input:focus {
      outline: none;
      border-color: #0d6efd;
    }

    .upload-zone {
      border: 2px dashed #e8ecf0;
      border-radius: 12px;
      padding: 32px;
      text-align: center;
      cursor: pointer;
      transition: all 0.2s;
      margin-bottom: 20px;
      position: relative;
    }

    .upload-zone:hover {
      border-color: #0d6efd;
      background: #f8f9ff;
    }

    .upload-zone.drag-over {
      border-color: #0d6efd;
      background: #e8f0fe;
    }

    .file-input {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      opacity: 0;
      cursor: pointer;
    }

    .upload-content {
      pointer-events: none;
    }

    .upload-icon {
      font-size: 48px;
      margin-bottom: 12px;
    }

    .upload-text {
      font-size: 15px;
      color: #333;
      margin-bottom: 4px;
    }

    .file-name {
      color: #0d6efd;
      font-weight: 500;
    }

    .upload-hint {
      font-size: 12px;
      color: #888;
    }

    .btn-browse {
      margin-top: 12px;
      padding: 8px 16px;
      background: #f8f9fa;
      border: 1px solid #e8ecf0;
      border-radius: 6px;
      font-size: 13px;
      font-weight: 500;
      cursor: pointer;
      transition: all 0.15s;
    }

    .btn-browse:hover:not(:disabled) {
      background: #e9ecef;
      border-color: #d1d9e6;
    }

    .btn-browse:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    .btn-import {
      width: 100%;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      background: #0d6efd;
      color: white;
      border: none;
      padding: 12px 24px;
      border-radius: 8px;
      font-size: 15px;
      font-weight: 500;
      cursor: pointer;
      transition: background 0.15s;
    }

    .btn-import:hover:not(:disabled) {
      background: #0b5ed7;
    }

    .btn-import:disabled {
      opacity: 1;
      cursor: not-allowed;
      background: #6c757d;
    }

    .spinner {
      width: 16px;
      height: 16px;
      border: 2px solid rgba(255,255,255,0.4);
      border-top-color: white;
      border-radius: 50%;
      display: inline-block;
      animation: spin 0.8s linear infinite;
    }

    @keyframes spin {
      to { transform: rotate(360deg); }
    }

    .progress-container {
      margin-top: 16px;
      position: relative;
    }

    .progress-bar {
      height: 8px;
      background: linear-gradient(90deg, #0d6efd, #0a58ca);
      border-radius: 4px;
      transition: width 0.3s ease;
    }

    .progress-text {
      position: absolute;
      right: 0;
      top: -20px;
      font-size: 12px;
      color: #666;
      font-weight: 500;
    }

    .alert {
      display: flex;
      gap: 12px;
      padding: 14px 16px;
      border-radius: 8px;
      margin-top: 16px;
    }

    .alert.error {
      background: #f8d7da;
      color: #842029;
      border: 1px solid #f5c2c7;
    }

    .alert.success {
      background: #d1e7dd;
      color: #0f5132;
      border: 1px solid #badbcc;
    }

    .alert-icon {
      font-size: 20px;
    }

    .alert-content strong {
      display: block;
      margin-bottom: 4px;
    }

    .alert-content p {
      margin: 0;
      font-size: 13px;
    }

    .report-section {
      margin-top: 24px;
      padding-top: 20px;
      border-top: 1px solid #e9ecef;
    }

    .report-section.warning {
      background: #fff3cd;
      border: 1px solid #ffecb5;
      border-radius: 8px;
      padding: 16px;
    }

    .report-section h3 {
      font-size: 16px;
      font-weight: 600;
      color: #1a1a2e;
      margin-bottom: 12px;
    }

    .report-stats {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
      gap: 12px;
      margin-bottom: 16px;
    }

    .stat-item {
      background: #f8f9fa;
      padding: 12px;
      border-radius: 8px;
      display: flex;
      flex-direction: column;
      gap: 4px;
    }

    .stat-value {
      font-size: 20px;
      font-weight: 600;
      color: #1a1a2e;
    }

    .stat-value.success {
      color: #0f5132;
    }

    .stat-value.error {
      color: #dc3545;
    }

    .stat-label {
      font-size: 12px;
      color: #666;
    }

    .errors-list, .missing-data-list {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .error-item, .missing-item {
      display: flex;
      gap: 12px;
      padding: 10px 12px;
      background: #fff5f5;
      border-left: 3px solid #dc3545;
      border-radius: 4px;
      font-size: 13px;
    }

    .missing-item {
      background: #fffbf0;
      border-left-color: #ffc107;
    }

    .error-line, .missing-line {
      font-weight: 600;
      color: #dc3545;
      min-width: 80px;
    }

    .missing-line {
      color: #856404;
    }

    .error-field, .missing-field {
      color: #666;
    }

    .error-message {
      color: #842029;
      flex: 1;
    }

    .stats-section {
      margin-top: 24px;
      padding-top: 20px;
      border-top: 1px solid #e9ecef;
      display: grid;
      gap: 18px;
    }

    .dashboard-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      padding: 16px 18px;
      background: linear-gradient(135deg, #eff6ff, #f8fbff);
      border: 1px solid #dbeafe;
      border-radius: 14px;
    }

    .dashboard-header-main {
      display: flex;
      align-items: center;
      gap: 14px;
    }

    .dashboard-icon {
      width: 48px;
      height: 48px;
      border-radius: 14px;
      display: grid;
      place-items: center;
      font-size: 24px;
      background: #dbeafe;
    }

    .dashboard-header h3 {
      margin: 0 0 6px;
      font-size: 18px;
      font-weight: 700;
      color: #0f172a;
    }

    .dashboard-header p {
      margin: 0;
      color: #475569;
      font-size: 13px;
    }

    .dashboard-badge {
      padding: 8px 12px;
      border-radius: 999px;
      background: #0d6efd;
      color: #fff;
      font-size: 12px;
      font-weight: 700;
      white-space: nowrap;
    }

    .category-toolbar {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
      padding: 4px;
    }

    .category-tab {
      display: inline-flex;
      align-items: center;
      gap: 8px;
      border: 1px solid #dbeafe;
      background: #f8fbff;
      color: #1e40af;
      padding: 10px 14px;
      border-radius: 999px;
      font-size: 12px;
      font-weight: 700;
      cursor: pointer;
      transition: all 0.15s ease;
    }

    .category-tab:hover,
    .category-tab.active {
      background: #0d6efd;
      color: #ffffff;
      border-color: #0d6efd;
    }

    .category-icon {
      font-size: 14px;
    }

    .category-summary-box {
      padding: 14px 16px;
      border-radius: 12px;
      background: #f8fafc;
      border: 1px solid #e2e8f0;
      display: grid;
      gap: 4px;
    }

    .category-summary-box strong {
      color: #0f172a;
    }

    .category-summary-box p {
      margin: 0;
      font-size: 12px;
      color: #475569;
    }

    .dashboard-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 14px;
    }

    .metric-card,
    .chart-card,
    .summary-table-section {
      background: #ffffff;
      border: 1px solid #e8ecf0;
      border-radius: 14px;
      box-shadow: 0 10px 24px rgba(15, 23, 42, 0.05);
    }

    .metric-card {
      padding: 14px;
    }

    .metric-head {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 12px;
    }

    .metric-icon {
      width: 30px;
      height: 30px;
      border-radius: 10px;
      background: #f8fafc;
      display: grid;
      place-items: center;
    }

    .metric-label {
      font-size: 12px;
      color: #64748b;
      font-weight: 600;
    }

    .gauge-card {
      display: grid;
      place-items: center;
      padding: 4px 0 8px;
    }

    .gauge-ring {
      width: 120px;
      height: 120px;
      border-radius: 50%;
      display: grid;
      place-items: center;
      background:
        radial-gradient(circle at center, #ffffff 0 57%, transparent 58%),
        conic-gradient(var(--gauge-color) calc(var(--percent) * 1%), #dbeafe 0);
    }

    .gauge-inner {
      width: 84px;
      height: 84px;
      border-radius: 50%;
      background: #ffffff;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      text-align: center;
      box-shadow: inset 0 0 0 1px #e2e8f0;
    }

    .gauge-value {
      font-size: 18px;
      font-weight: 700;
      color: #0f172a;
    }

    .gauge-unit {
      font-size: 10px;
      color: #64748b;
      margin-top: 2px;
    }

    .charts-grid {
      display: grid;
      grid-template-columns: 1.35fr 1fr;
      gap: 16px;
      align-items: start;
    }

    .chart-card {
      padding: 16px;
    }

    .chart-card-wide {
      min-height: 100%;
    }

    .donut-stack {
      display: grid;
      gap: 16px;
    }

    .chart-card-header h4,
    .summary-table-section h4 {
      margin: 0 0 12px;
      font-size: 15px;
      font-weight: 700;
      color: #0f172a;
    }

    .bar-list {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }

    .bar-row {
      display: flex;
      flex-direction: column;
      gap: 6px;
    }

    .bar-row-top,
    .bar-meta {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 8px;
      font-size: 12px;
      color: #475569;
    }

    .bar-track {
      width: 100%;
      height: 10px;
      border-radius: 999px;
      background: #e2e8f0;
      overflow: hidden;
    }

    .bar-fill {
      height: 100%;
      border-radius: 999px;
    }

    .donut-layout {
      display: grid;
      gap: 16px;
      justify-items: center;
    }

    .donut-ring {
      width: 160px;
      height: 160px;
      border-radius: 50%;
      background:
        radial-gradient(circle at center, #ffffff 0 60%, transparent 61%),
        conic-gradient(#10b981 calc(var(--donut-percent) * 1%), #dbeafe 0 100%);
      display: grid;
      place-items: center;
    }

    .donut-inner {
      width: 96px;
      height: 96px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      border-radius: 50%;
      background: #fff;
      box-shadow: inset 0 0 0 1px #e2e8f0;
      text-align: center;
    }

    .donut-inner span {
      font-size: 20px;
      font-weight: 700;
      color: #0f172a;
    }

    .donut-inner small {
      color: #64748b;
      font-size: 11px;
    }

    .donut-legend {
      width: 100%;
      display: grid;
      gap: 8px;
    }

    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 12px;
      color: #475569;
    }

    .legend-dot {
      width: 10px;
      height: 10px;
      border-radius: 50%;
      display: inline-block;
    }

    .legend-dot.success { background: #10b981; }
    .legend-dot.warning { background: #f59e0b; }
    .legend-dot.danger { background: #ef4444; }

    .summary-table-section {
      padding: 16px;
    }

    .table-container {
      overflow-x: auto;
      border-radius: 8px;
      border: 1px solid #e8ecf0;
    }

    .stats-table {
      width: 100%;
      border-collapse: collapse;
      font-size: 13px;
    }

    .stats-table th {
      background: #f8f9fa;
      padding: 12px 14px;
      text-align: left;
      font-weight: 600;
      color: #444;
      border-bottom: 1px solid #e8ecf0;
    }

    .stats-table td {
      padding: 12px 14px;
      border-bottom: 1px solid #f0f0f0;
      color: #333;
    }

    .stats-table tr:last-child td {
      border-bottom: none;
    }

    .stats-table tr:hover td {
      background: #fafbfc;
    }

    .graphique-container {
      margin-top: 16px;
      padding: 20px;
      background: #f8f9fa;
      border-radius: 8px;
      text-align: center;
    }

    .graphique-placeholder {
      color: #666;
      font-size: 14px;
    }
  `]
})
export class ImportFileComponent {
  // Signals pour l'état
  selectedFile = signal<File | null>(null);
  dateDebut = signal<string>('');
  dateFin = signal<string>('');
  loading = signal<boolean>(false);
  progress = signal<number>(0);
  errorMessage = signal<string>('');
  successMessage = signal<string>('');
  importResult = signal<ImportResult | null>(null);
  statistiqueResult = signal<StatistiqueResult | null>(null);
  isDragOver = signal<boolean>(false);

  // Computed
  canImport = computed(() => {
    return this.selectedFile() !== null && 
           this.dateDebut() !== '' && 
           this.dateFin() !== '' &&
           !this.loading();
  });

  readonly dashboardMetrics = computed(() => {
    const kpi = this.importResult()?.kpiStatistiques;
    if (!kpi) {
      return [];
    }

    const columns = Object.values(kpi.statistiquesColonnes ?? {});
    const columnCount = columns.length;
    const averageFill = columns.length
      ? columns.reduce((sum, column: any) => sum + (column.tauxRemplissage ?? 0), 0) / columns.length
      : 0;

    return [
      {
        icon: '🧾',
        label: 'Lignes lues',
        value: `${kpi.totalLignes}`,
        unit: 'enregistrements',
        progress: this.clamp(kpi.totalLignes > 0 ? 100 : 0, 0, 100),
        color: '#2563eb'
      },
      {
        icon: '🧮',
        label: 'Colonnes',
        value: `${columnCount}`,
        unit: 'détectées',
        progress: this.clamp(columnCount * 12, 0, 100),
        color: '#10b981'
      },
      {
        icon: '📈',
        label: 'Complétude',
        value: `${this.round(averageFill)}%`,
        unit: 'moyenne',
        progress: this.clamp(averageFill, 0, 100),
        color: '#8b5cf6'
      },
      {
        icon: '⚠️',
        label: 'Manquants',
        value: `${this.totalMissingValues()}`,
        unit: 'valeurs',
        progress: this.clamp(this.totalMissingValues() > 0 ? 100 : 0, 0, 100),
        color: '#ef4444'
      }
    ];
  });

  readonly columnBars = computed(() => {
    const columns = Object.values(this.importResult()?.kpiStatistiques?.statistiquesColonnes ?? {});
    return columns.map((column: any, index: number) => ({
      ...column,
      color: ['#2563eb', '#10b981', '#f59e0b', '#8b5cf6', '#ef4444'][index % 5]
    }));
  });

  readonly anomalySummary = computed(() => {
    const anomalies = this.importResult()?.anomalies ?? [];
    const grouped = new Map<string, { key: string; count: number; champ: string; message: string }>();

    anomalies.forEach((anomalie) => {
      const key = `${anomalie.champ ?? 'inconnu'}::${anomalie.message ?? 'message inconnu'}`;
      const existing = grouped.get(key);

      if (existing) {
        existing.count += 1;
      } else {
        grouped.set(key, {
          key,
          count: 1,
          champ: anomalie.champ || 'Inconnu',
          message: anomalie.message || 'Anomalie détectée'
        });
      }
    });

    return Array.from(grouped.values())
      .sort((a, b) => b.count - a.count)
      .slice(0, 8);
  });

  readonly qualityScore = computed(() => {
    const kpi = this.importResult()?.kpiStatistiques;
    if (!kpi) {
      return 0;
    }

    return this.clamp(this.averageFillRate(), 0, 100);
  });

  readonly averageFillRate = computed(() => {
    const columns = Object.values(this.importResult()?.kpiStatistiques?.statistiquesColonnes ?? {});
    if (!columns.length) {
      return 0;
    }

    const total = columns.reduce((sum, column: any) => sum + (column.tauxRemplissage ?? 0), 0);
    return total / columns.length;
  });

  readonly totalMissingValues = computed(() => {
    const columns = Object.values(this.importResult()?.kpiStatistiques?.statistiquesColonnes ?? {});
    return columns.reduce((sum, column: any) => sum + (column.valeursManquantes ?? 0), 0);
  });

  constructor(private http: HttpClient) {}

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile.set(input.files?.[0] ?? null);
    this.resetMessages();
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.isDragOver.set(true);
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    this.isDragOver.set(false);
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.isDragOver.set(false);
    
    const files = event.dataTransfer?.files;
    if (files && files.length > 0) {
      const file = files[0];
      this.selectedFile.set(file);
      this.resetMessages();
    }
  }

  async importFile(): Promise<void> {
    if (!this.canImport()) return;

    this.loading.set(true);
    this.progress.set(0);
    this.resetMessages();
    this.importResult.set(null);
    this.statistiqueResult.set(null);

    const formData = new FormData();
    formData.append('file', this.selectedFile()!, this.selectedFile()!.name);
    formData.append('dateDebut', this.dateDebut());
    formData.append('dateFin', this.dateFin());

    try {
      // Simulation de progression
      this.simulateProgress();

      // Appel API d'import
      const importResponse = await this.http.post<ImportResult>(
        `${environment.apiUrl}/import/file`,
        formData
      ).toPromise();

      this.importResult.set(importResponse || null);
      this.progress.set(100);

      // Vérifier si l'import a réussi (au moins une ligne importée)
      if (importResponse && importResponse.importees > 0) {
        this.successMessage.set(`Import réussi ! ${importResponse.importees} lignes importées sur ${importResponse.totalLignes}`);

        // Appel automatique de l'endpoint de statistiques
        await this.generateStatistiques();
      } else if (importResponse && importResponse.rejetees > 0) {
        this.errorMessage.set(`Import partiel : ${importResponse.importees} lignes importées, ${importResponse.rejetees} rejetées`);
      } else {
        this.errorMessage.set('Erreur lors de l\'import : aucune ligne importée');
      }
    } catch (error: any) {
      this.errorMessage.set(
        error?.error?.message || 
        error?.error?.error || 
        'Une erreur est survenue pendant l\'import'
      );
    } finally {
      this.loading.set(false);
    }
  }

  private async generateStatistiques(): Promise<void> {
    try {
      const statsResponse = await this.http.post<StatistiqueResult>(
        `${environment.apiUrl}/statistiques/generer`,
        {
          dateDebut: this.dateDebut(),
          dateFin: this.dateFin()
        }
      ).toPromise();

      this.statistiqueResult.set(statsResponse || null);
    } catch (error: any) {
      console.error('Erreur génération statistiques:', error);
      // On ne bloque pas l'import si les stats échouent
    }
  }

  private simulateProgress(): void {
    let currentProgress = 0;
    const interval = setInterval(() => {
      if (currentProgress < 90 && this.loading()) {
        currentProgress += Math.random() * 15;
        this.progress.set(Math.min(currentProgress, 90));
      } else {
        clearInterval(interval);
      }
    }, 300);
  }

  private resetMessages(): void {
    this.errorMessage.set('');
    this.successMessage.set('');
  }

  private clamp(value: number, min: number, max: number): number {
    return Math.max(min, Math.min(max, value));
  }

  private round(value: number): number {
    return Math.round(value * 10) / 10;
  }
}
