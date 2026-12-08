import { Component, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ImportService, RapportImport } from './import.service';
import * as XLSX from 'xlsx';

export interface KpiStatistiques {
  totalLignes: number;
  lignesNettoyees: number;
  lignesImportees: number;
  doublonsElimines: number;
  valeursManquantesRemplacees: number;
  totalValeursManquantes: number;
  tauxNettoyage: number;
  tauxReussite: number;
  tauxDoublons: number;
  completenessRate: number;
  qualityScore: number;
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
  valeurDominante?: string;
}

export interface ImportResult {
  totalLignes: number;
  importees: number;
  rejetees: number;
  erreurs: Array<{ numeroLigne: number; message: string }>;
  anomalies: Array<{ numeroLigne: number; champ: string; message: string }>;
  kpiStatistiques?: KpiStatistiques;
}

export interface FileColumnStat {
  nomColonne: string;
  min: number;
  max: number;
  moyenne: number;
  valeurs: number;
}

@Component({
  selector: 'app-import',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="import-page">
      <div class="import-card">
        <h2>Import de données</h2>
        <p>Importez vos fichiers (.csv, .xlsx, .txt) pour générer les statistiques.</p>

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
        <div class="upload-box">
          <input type="file" accept=".csv,.xlsx,.txt" (change)="onFileSelected($event)" [disabled]="loading()" />
          <button type="button" class="btn-import" [disabled]="!canImport() || loading()" (click)="importFile()">
            @if (loading()) {
              <span class="spinner"></span>
              <span>Importation en cours...</span>
            } @else {
              <span>Importer</span>
            }
          </button>
        </div>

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

        @if (warningMessage()) {
          <div class="alert warning">
            <div class="alert-icon">ℹ️</div>
            <div class="alert-content">
              <strong>Import partiel</strong>
              <p>{{ warningMessage() }}</p>
            </div>
          </div>
        }

        @if (fileStats() && importResult()) {
          <div class="report-section">
            <h3>Résumé KPI du fichier importé</h3>
            <div class="report-stats">
              <div class="stat-item">
                <span class="stat-value">{{ fileStats()!.length }}</span>
                <span class="stat-label">Colonnes numériques</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ importResult()!.totalLignes }}</span>
                <span class="stat-label">Lignes analysées</span>
              </div>
            </div>
            <div class="summary-table-section">
              <div class="table-container">
                <table class="stats-table">
                  <thead>
                    <tr>
                      <th>Colonne</th>
                      <th>Min</th>
                      <th>Max</th>
                      <th>Moyenne</th>
                      <th>Valeurs</th>
                    </tr>
                  </thead>
                  <tbody>
                    @for (column of fileStats(); track column.nomColonne) {
                      <tr>
                        <td>{{ column.nomColonne }}</td>
                        <td>{{ column.min }}</td>
                        <td>{{ column.max }}</td>
                        <td>{{ column.moyenne | number:'1.2-2' }}</td>
                        <td>{{ column.valeurs }}</td>
                      </tr>
                    }
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        }

        @if (importResult()?.kpiStatistiques; as kpi) {
          <div class="report-section">
            <h3>Qualité et nettoyage calculés par le serveur</h3>
            <div class="report-stats">
              <div class="stat-item">
                <span class="stat-value">{{ kpi.totalLignes }}</span>
                <span class="stat-label">Lignes analysées</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ kpi.lignesImportees }}</span>
                <span class="stat-label">Lignes importées</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ kpi.doublonsElimines }}</span>
                <span class="stat-label">Doublons éliminés</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ kpi.totalValeursManquantes }}</span>
                <span class="stat-label">Valeurs manquantes</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ kpi.valeursManquantesRemplacees }}</span>
                <span class="stat-label">Valeurs remplacées</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ kpi.completenessRate | number:'1.1-1' }}%</span>
                <span class="stat-label">Complétude</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ kpi.qualityScore | number:'1.1-1' }}%</span>
                <span class="stat-label">Qualité</span>
              </div>
            </div>
            @if (kpi.resumeNettoyage) {
              <p class="report-summary">{{ kpi.resumeNettoyage }}</p>
            }
            @if (columnEntries().length > 0) {
              <div class="summary-table-section">
                <h4>Complétude par colonne</h4>
                <div class="table-container">
                  <table class="stats-table">
                    <thead>
                      <tr>
                        <th>Colonne</th>
                        <th>Type</th>
                        <th>Valeurs</th>
                        <th>Manquantes</th>
                        <th>Remplacées</th>
                        <th>Remplissage</th>
                        <th>Valeur dominante</th>
                      </tr>
                    </thead>
                    <tbody>
                      @for (column of columnEntries(); track column.nomColonne) {
                        <tr>
                          <td>{{ column.nomColonne }}</td>
                          <td>{{ column.typeDonnees }}</td>
                          <td>{{ column.totalValeurs }}</td>
                          <td>{{ column.valeursManquantes }}</td>
                          <td>{{ column.valeursRemplacees }}</td>
                          <td>{{ column.tauxRemplissage | number:'1.1-1' }}%</td>
                          <td>{{ column.valeurDominante || '—' }}</td>
                        </tr>
                      }
                    </tbody>
                  </table>
                </div>
              </div>
            }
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
              <p>{{ importResult()!.erreurs.length }} erreur(s) détectée(s).</p>
              <ul>
                @for (error of importResult()!.erreurs.slice(0, 10); track $index) {
                  <li>Ligne {{ error.numeroLigne }} : {{ error.message }}</li>
                }
              </ul>
              @if (importResult()!.erreurs.length > 10) {
                <p>Les 10 premières erreurs sont affichées.</p>
              }
            </div>
          </div>
        }

        @if (importResult() && importResult()!.anomalies && importResult()!.anomalies.length > 0) {
          <div class="report-section warning">
            <h3>⚠️ Anomalies détectées</h3>
            <div class="report-stats">
              <div class="stat-item">
                <span class="stat-value warning">{{ importResult()!.anomalies.length }}</span>
                <span class="stat-label">Occurrences totalisées</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ importResult()!.anomalies.length }}</span>
                <span class="stat-label">Types d’anomalies</span>
              </div>
            </div>
          </div>
        }

      </div>
    </section>
  `,
  styles: [
    `
      .import-page {
        min-height: 100vh;
        padding: 32px 20px 48px;
        background: radial-gradient(circle at top left, rgba(59, 130, 246, 0.12), transparent 35%),
                    radial-gradient(circle at bottom right, rgba(99, 102, 241, 0.08), transparent 30%),
                    #f4f7fd;
      }

      .import-card {
        max-width: 1040px;
        margin: 0 auto;
        background: #ffffff;
        border-radius: 32px;
        padding: 36px;
        box-shadow: 0 24px 60px rgba(15, 23, 42, 0.08);
        border: 1px solid rgba(15, 23, 42, 0.06);
      }

      .import-card h2 {
        margin: 0 0 8px;
        font-size: 2rem;
        line-height: 1.1;
        color: #0f172a;
      }

      .import-card p {
        margin: 0 0 28px;
        color: #475569;
        font-size: 0.98rem;
        max-width: 760px;
      }

      .period-selector {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
        gap: 18px;
        margin-bottom: 28px;
      }

      .form-group {
        display: flex;
        flex-direction: column;
        gap: 8px;
      }

      .form-group label {
        font-size: 0.9rem;
        font-weight: 600;
        color: #334155;
      }

      .form-input {
        width: 100%;
        padding: 14px 16px;
        border: 1px solid #d8e2ef;
        border-radius: 14px;
        background: #f8fafc;
        font-size: 0.95rem;
        transition: border-color 0.2s ease, box-shadow 0.2s ease;
      }

      .form-input:focus {
        outline: none;
        border-color: #2563eb;
        box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.12);
      }

      .upload-box {
        display: grid;
        grid-template-columns: 1fr auto;
        gap: 16px;
        align-items: center;
        margin: 18px 0 24px;
      }

      .upload-box input[type="file"] {
        width: 100%;
        padding: 24px 18px;
        border: 2px dashed #cbd5e1;
        border-radius: 22px;
        background: #f8fafc;
        cursor: pointer;
        color: #64748b;
      }

      .upload-box input[type="file"]:disabled {
        opacity: 0.7;
        cursor: not-allowed;
      }

      .btn-import {
        min-width: 160px;
        border: none;
        border-radius: 14px;
        padding: 14px 18px;
        background: linear-gradient(135deg, #2563eb, #4f46e5);
        color: #fff;
        cursor: pointer;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        gap: 10px;
        font-weight: 700;
        box-shadow: 0 12px 24px rgba(37, 99, 235, 0.18);
        transition: transform 0.15s ease, box-shadow 0.15s ease, background 0.2s ease;
      }

      .btn-import:hover:not(:disabled) {
        transform: translateY(-1px);
        background: linear-gradient(135deg, #1d4ed8, #4338ca);
      }

      .btn-import:disabled {
        opacity: 0.65;
        cursor: not-allowed;
        background: #94a3b8;
        box-shadow: none;
      }

      .spinner {
        width: 16px;
        height: 16px;
        border: 2px solid rgba(255, 255, 255, 0.5);
        border-top-color: #fff;
        border-radius: 50%;
        display: inline-block;
        animation: spin 0.8s linear infinite;
      }

      .progress-container {
        margin-top: 18px;
        position: relative;
        height: 12px;
        background: #e2e8f0;
        border-radius: 999px;
        overflow: hidden;
      }

      .progress-bar {
        height: 100%;
        background: linear-gradient(90deg, #2563eb, #4338ca);
        border-radius: 999px;
        transition: width 0.3s ease;
      }

      .progress-text {
        position: absolute;
        right: 14px;
        top: -24px;
        font-size: 12px;
        color: #475569;
        font-weight: 600;
      }

      .alert {
        display: grid;
        grid-template-columns: auto 1fr;
        gap: 12px;
        padding: 18px 20px;
        border-radius: 18px;
        margin-top: 18px;
        align-items: center;
      }

      .alert.error { background: #f8d7da; color: #842029; border: 1px solid #f5c2c7; }
      .alert.success { background: #d1e7dd; color: #0f5132; border: 1px solid #badbcc; }
      .alert.warning { background: #fff3cd; color: #664d03; border: 1px solid #ffecb5; }
      .alert-icon { font-size: 20px; }
      .alert-content strong { display: block; margin-bottom: 4px; font-size: 0.95rem; }
      .alert-content p { margin: 0; font-size: 0.92rem; line-height: 1.5; }

      .report-section {
        margin-top: 28px;
        padding: 24px;
        border-radius: 24px;
        background: #f8fafc;
        border: 1px solid #e2e8f0;
      }

      .report-section.warning {
        background: #fff7e6;
        border-color: #ffe8a1;
      }

      .report-section h3 {
        font-size: 1rem;
        font-weight: 700;
        color: #0f172a;
        margin-bottom: 16px;
      }

      .report-stats {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
        gap: 14px;
        margin-bottom: 18px;
      }

      .stat-item {
        background: #ffffff;
        padding: 18px;
        border-radius: 18px;
        border: 1px solid #e2e8f0;
        display: flex;
        flex-direction: column;
        gap: 6px;
      }

      .stat-value {
        font-size: 1.5rem;
        font-weight: 700;
        color: #0f172a;
      }

      .stat-value.success { color: #0f5132; }
      .stat-value.error { color: #be123c; }

      .stat-label {
        font-size: 0.85rem;
        color: #64748b;
      }

      .errors-list, .missing-data-list {
        display: grid;
        gap: 10px;
      }

      .error-item, .missing-item {
        display: flex;
        gap: 12px;
        padding: 14px 16px;
        border-radius: 14px;
        background: #ffffff;
        border: 1px solid #e2e8f0;
        font-size: 0.93rem;
      }

      .error-item { border-left: 4px solid #dc3545; }
      .missing-item { border-left: 4px solid #f59e0b; }
      .error-line, .missing-line { font-weight: 700; color: inherit; min-width: 90px; }
      .error-message, .missing-message { color: #334155; flex: 1; }

      .summary-table-section {
        overflow-x: auto;
      }

      .stats-table {
        width: 100%;
        border-collapse: collapse;
        min-width: 640px;
        background: #ffffff;
        border-radius: 18px;
        overflow: hidden;
        border: 1px solid #e2e8f0;
      }

      .stats-table th,
      .stats-table td {
        padding: 14px 16px;
        text-align: left;
        border-bottom: 1px solid #eef2f7;
      }

      .stats-table th {
        font-size: 0.82rem;
        font-weight: 700;
        text-transform: uppercase;
        letter-spacing: 0.04em;
        color: #475569;
        background: #f8fafc;
      }

      .stats-table tbody tr:hover { background: #f8fafc; }

      @keyframes spin {
        to { transform: rotate(360deg); }
      }

      @media (max-width: 840px) {
        .import-card { padding: 24px; }
        .upload-box { grid-template-columns: 1fr; }
      }

      @media (max-width: 640px) {
        .import-page { padding: 22px 16px 32px; }
        .import-card { border-radius: 24px; padding: 22px; }
        .report-stats { grid-template-columns: 1fr; }
      }
    `
  ]
})
export class ImportComponent {
  // Signals pour l'état
  selectedFile = signal<File | null>(null);
  dateDebut = signal<string>('');
  dateFin = signal<string>('');
  loading = signal<boolean>(false);
  progress = signal<number>(0);
  errorMessage = signal<string>('');
  successMessage = signal<string>('');
  warningMessage = signal<string>('');
  importResult = signal<ImportResult | null>(null);
  fileStats = signal<FileColumnStat[] | null>(null);
  readonly columnEntries = computed(() =>
    Object.values(this.importResult()?.kpiStatistiques?.statistiquesColonnes ?? {})
  );

  // Computed
  canImport = computed(() => {
    return this.selectedFile() !== null && 
           this.dateDebut() !== '' && 
           this.dateFin() !== '' &&
           !this.loading();
  });

  constructor(private importService: ImportService, private http: HttpClient) {}

  async onFileSelected(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.selectedFile.set(file);
    this.fileStats.set(null);
    this.resetMessages();

    if (file) {
      await this.computeFileStats(file);
    }
  }

  async importFile(): Promise<void> {
    if (!this.canImport()) return;

    this.loading.set(true);
    this.progress.set(0);
    this.resetMessages();
    this.importResult.set(null);

    const formData = new FormData();
    formData.append('file', this.selectedFile()!, this.selectedFile()!.name);
    formData.append('dateDebut', this.dateDebut());
    formData.append('dateFin', this.dateFin());

    try {
      this.simulateProgress();

      const importResponse = await this.http.post<ImportResult>(
        '/api/import/file',
        formData
      ).toPromise();

      this.importResult.set(importResponse || null);
      this.progress.set(100);

      if (importResponse && importResponse.importees > 0 && importResponse.rejetees > 0) {
        this.warningMessage.set(
          `Import partiel : ${importResponse.importees} lignes importées et ${importResponse.rejetees} rejetées.`
        );
      } else if (importResponse && importResponse.importees > 0) {
        this.successMessage.set(`Import réussi ! ${importResponse.importees} lignes importées sur ${importResponse.totalLignes}`);
      } else if (importResponse && importResponse.rejetees > 0) {
        this.errorMessage.set(`Échec de l'import : aucune ligne importée, ${importResponse.rejetees} rejetées.`);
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

  private async computeFileStats(file: File): Promise<void> {
    try {
      const extension = file.name.split('.').pop()?.toLowerCase() ?? '';
      let rows: any[][] = [];

      if (extension === 'xlsx') {
        rows = await this.parseXlsx(file);
      } else if (extension === 'csv' || extension === 'txt') {
        const text = await file.text();
        rows = this.parseCsvText(text, extension === 'txt' ? '\t' : ',');
      } else {
        this.fileStats.set(null);
        return;
      }

      if (rows.length < 2) {
        this.fileStats.set(null);
        return;
      }

      const header = rows[0].map((value) => String(value || '').trim() || 'Colonne');
      const dataRows = rows.slice(1).filter((row) => row.some((cell) => String(cell).trim() !== ''));
      const stats = this.computeColumnStats(header, dataRows);
      this.fileStats.set(stats.length ? stats : null);
    } catch (error) {
      this.fileStats.set(null);
    }
  }

  private parseCsvText(text: string, delimiter: string): any[][] {
    const lines = text.split(/\r?\n/).filter((line) => line.trim() !== '');
    return lines.map((line) => {
      const values: string[] = [];
      let current = '';
      let inQuotes = false;

      for (let i = 0; i < line.length; i++) {
        const char = line[i];

        if (char === '"') {
          inQuotes = !inQuotes;
          continue;
        }

        if (char === delimiter && !inQuotes) {
          values.push(current);
          current = '';
          continue;
        }

        current += char;
      }

      values.push(current);
      return values;
    });
  }

  private async parseXlsx(file: File): Promise<any[][]> {
    const arrayBuffer = await file.arrayBuffer();
    const workbook = XLSX.read(arrayBuffer, { type: 'array' });
    const sheetName = workbook.SheetNames[0];
    const sheet = workbook.Sheets[sheetName];
    return XLSX.utils.sheet_to_json(sheet, { header: 1, raw: false }) as any[][];
  }

  private computeColumnStats(header: string[], rows: any[][]): FileColumnStat[] {
    const numericColumns: Record<string, number[]> = {};

    rows.forEach((row) => {
      row.forEach((cell, index) => {
        const raw = String(cell ?? '').trim().replace(',', '.');
        const value = Number(raw);

        if (raw === '' || Number.isNaN(value)) {
          return;
        }

        const columnName = header[index] ?? `Colonne ${index + 1}`;
        numericColumns[columnName] = numericColumns[columnName] ?? [];
        numericColumns[columnName].push(value);
      });
    });

    return Object.entries(numericColumns).map(([nomColonne, valeurs]) => {
      const min = Math.min(...valeurs);
      const max = Math.max(...valeurs);
      const moyenne = valeurs.reduce((acc, current) => acc + current, 0) / valeurs.length;
      return {
        nomColonne,
        min,
        max,
        moyenne,
        valeurs: valeurs.length,
      };
    });
  }

  private resetMessages(): void {
    this.errorMessage.set('');
    this.successMessage.set('');
    this.warningMessage.set('');
  }

  private clamp(value: number, min: number, max: number): number {
    return Math.max(min, Math.min(max, value));
  }

  private round(value: number): number {
    return Math.round(value * 10) / 10;
  }
}
