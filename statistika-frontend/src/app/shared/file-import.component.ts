import { Component, signal, computed, input, output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

export interface ImportResult {
  totalLignes: number;
  importees: number;
  rejetees: number;
  erreurs: Array<{ numeroLigne: number; message: string }>;
  avertissements: string[];
}

@Component({
  selector: 'app-file-import',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="file-import-section">
      <div class="import-header">
        <h3>Importez vos fichiers (.csv, .xlsx, .txt) pour générer les statistiques.</h3>
      </div>

      <!-- Sélecteur de période -->
      <div class="period-selector">
        <div class="form-group">
          <label for="dateDebut">Début de période</label>
          <input 
            type="date" 
            id="dateDebut" 
            [value]="dateDebut()" 
            (input)="dateDebut.set($any($event.target).value)"
            class="form-input"
            [disabled]="loading()"
          />
        </div>
        <div class="form-group">
          <label for="dateFin">Fin de période</label>
          <input 
            type="date" 
            id="dateFin" 
            [value]="dateFin()" 
            (input)="dateFin.set($any($event.target).value)"
            class="form-input"
            [disabled]="loading()"
          />
        </div>
      </div>

      <!-- Zone d'upload -->
      <div class="upload-box">
        <input 
          type="file" 
          accept=".csv,.xlsx,.txt" 
          (change)="onFileSelected($event)" 
          [disabled]="loading()"
          class="file-input"
          id="fileInput"
        />
        <label for="fileInput" class="file-label" [class.has-file]="selectedFile() !== null">
          @if (selectedFile()) {
            <span class="file-name">{{ selectedFile()!.name }}</span>
          } @else {
            <span class="placeholder">Aucun fichier n'a été sélectionné</span>
          }
        </label>
        <button 
          type="button" 
          class="btn-import" 
          [disabled]="!canImport() || loading()" 
          (click)="importFile()"
        >
          @if (loading()) {
            <span class="spinner"></span>
            <span>Importation...</span>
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

      @if (warningMessages() && warningMessages()!.length > 0) {
        <div class="alert warning">
          <div class="alert-icon">ℹ️</div>
          <div class="alert-content">
            <strong>Informations</strong>
            <ul>
              @for (warning of warningMessages(); track warning) {
                <li>{{ warning }}</li>
              }
            </ul>
          </div>
        </div>
      }

      <!-- Rapport d'import -->
      @if (importResult()) {
        <div class="report-section">
          <h4>Résumé de l'import</h4>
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
        </div>
      }

      @if (importResult()?.erreurs?.length) {
        <div class="rejection-details">
          <h4>Détails des lignes rejetées ({{ importResult()!.erreurs.length }})</h4>
          <ul>
            @for (erreur of importResult()!.erreurs.slice(0, 10); track $index) {
              <li><strong>Ligne {{ erreur.numeroLigne }} :</strong> {{ erreur.message }}</li>
            }
          </ul>
          @if (importResult()!.erreurs.length > 10) {
            <p>Les 10 premières erreurs sont affichées. {{ importResult()!.erreurs.length - 10 }} autres erreurs ne sont pas affichées.</p>
          }
        </div>
      }

      @if (loadingStatistics()) {
        <div class="loading-state">Génération des statistiques...</div>
      }

      @if (statisticsData()) {
        <div class="statistics-section">
          <h4>Dashboard statistique du fichier</h4>
          <div class="statistics-grid">
            @for (stat of formatStatistics(statisticsData()); track $index) {
              <div class="stat-card">
                <span class="stat-label">{{ stat.label }}</span>
                <span class="stat-value">{{ stat.value }}</span>
                <span class="stat-period">{{ stat.period }}</span>
              </div>
            }
          </div>
          @if (unavailableStatistics(statisticsData()).length > 0) {
            <div class="alert warning">
              <div class="alert-icon">ℹ️</div>
              <div class="alert-content">
                <strong>Indicateurs non calculés</strong>
                <ul>
                  @for (reason of unavailableStatistics(statisticsData()); track reason) {
                    <li>{{ reason }}</li>
                  }
                </ul>
              </div>
            </div>
          }
        </div>
      }
    </div>
  `,
  styles: [
    `
      .file-import-section { padding: 20px; background: #f8f9fa; border-radius: 12px; margin-bottom: 24px; }
      .import-header h3 { margin: 0 0 16px; font-size: 14px; font-weight: 600; color: #1a1a2e; }
      
      .period-selector { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 12px; margin-bottom: 16px; }
      .form-group { display: flex; flex-direction: column; gap: 6px; }
      .form-group label { font-size: 12px; font-weight: 500; color: #444; }
      .form-input { padding: 8px 10px; border: 1px solid #e8ecf0; border-radius: 6px; font-size: 13px; font-family: inherit; transition: border-color 0.15s; }
      .form-input:focus { outline: none; border-color: #0d6efd; }
      .form-input:disabled { background: #f8f9fa; cursor: not-allowed; }
      
      .upload-box { display: flex; gap: 12px; align-items: center; margin-bottom: 12px; flex-wrap: wrap; }
      .file-input { display: none; }
      .file-label {
        flex: 1; padding: 10px 14px; border: 2px dashed #e8ecf0; border-radius: 8px;
        cursor: pointer; transition: all 0.2s; font-size: 13px; color: #666;
        display: flex; align-items: center; justify-content: center;
      }
      .file-label:hover { border-color: #0d6efd; background: #eff6ff; }
      .file-label.has-file { border-color: #0d6efd; background: #eff6ff; color: #0d6efd; }
      .file-name { font-weight: 600; }
      .placeholder { font-style: italic; }
      
      .btn-import { border: none; border-radius: 8px; padding: 10px 16px; background: #0d6efd; color: #fff; cursor: pointer; display: inline-flex; align-items: center; gap: 8px; font-size: 13px; font-weight: 600; }
      .btn-import:disabled { opacity: 0.5; cursor: not-allowed; background: #6c757d; }
      .spinner { width: 12px; height: 12px; border: 2px solid rgba(255,255,255,.4); border-top-color: white; border-radius: 50%; display: inline-block; animation: spin .8s linear infinite; }
      
      .progress-container { margin-top: 12px; position: relative; }
      .progress-bar { height: 6px; background: linear-gradient(90deg, #0d6efd, #0a58ca); border-radius: 3px; transition: width 0.3s ease; }
      .progress-text { position: absolute; right: 0; top: -18px; font-size: 11px; color: #666; font-weight: 500; }
      
      .alert { display: flex; gap: 10px; padding: 12px 14px; border-radius: 6px; margin-top: 12px; }
      .alert.error { background: #f8d7da; color: #842029; border: 1px solid #f5c2c7; }
      .alert.success { background: #d1e7dd; color: #0f5132; border: 1px solid #badbcc; }
      .alert.warning { background: #fff3cd; color: #856404; border: 1px solid #ffecb5; }
      .alert-icon { font-size: 18px; }
      .alert-content { flex: 1; }
      .alert-content strong { display: block; margin-bottom: 4px; font-size: 13px; }
      .alert-content p { margin: 0; font-size: 12px; }
      .alert-content ul { margin: 4px 0 0; padding-left: 18px; font-size: 12px; }
      .alert-content li { margin: 2px 0; }
      
      .report-section { margin-top: 16px; padding-top: 16px; border-top: 1px solid #e9ecef; }
      .report-section h4 { font-size: 13px; font-weight: 600; color: #1a1a2e; margin-bottom: 12px; }
      .report-stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(100px, 1fr)); gap: 10px; }
      .stat-item { background: #fff; padding: 10px; border-radius: 6px; display: flex; flex-direction: column; gap: 4px; }
      .stat-value { font-size: 18px; font-weight: 600; color: #1a1a2e; }
      .stat-value.success { color: #0f5132; }
      .stat-value.error { color: #dc3545; }
      .stat-label { font-size: 11px; color: #666; }

      .rejection-details { margin-top: 12px; padding: 12px 14px; border: 1px solid #f5c2c7; border-radius: 6px; background: #f8d7da; color: #842029; }
      .rejection-details h4 { margin: 0 0 8px; font-size: 13px; }
      .rejection-details ul { margin: 0; padding-left: 20px; font-size: 12px; }
      .rejection-details li { margin: 4px 0; }
      .rejection-details p { margin: 8px 0 0; font-size: 12px; }
      
      .loading-state { grid-column: 1 / -1; padding: 20px; text-align: center; color: #666; font-size: 13px; }
      
      .statistics-section { margin-top: 20px; padding-top: 20px; border-top: 2px solid #e9ecef; }
      .statistics-section h4 { font-size: 14px; font-weight: 600; color: #1a1a2e; margin-bottom: 16px; }
      .statistics-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 12px; }
      .stat-card { background: #fff; padding: 16px; border-radius: 8px; border: 1px solid #e9ecef; display: flex; flex-direction: column; gap: 8px; }
      .stat-card .stat-label { font-size: 12px; font-weight: 500; color: #64748b; text-transform: uppercase; letter-spacing: 0.05em; }
      .stat-card .stat-value { font-size: 24px; font-weight: 700; color: #2563eb; }
      .stat-card .stat-period { font-size: 11px; color: #94a3b8; }
      
      @keyframes spin { to { transform: rotate(360deg); } }
    `
  ]
})
export class FileImportComponent {
  // Inputs
  category = input.required<string>();
  endpoint = input.required<string>();

  // Outputs
  importComplete = output<ImportResult>();

  // Signals pour l'état
  selectedFile = signal<File | null>(null);
  dateDebut = signal<string>('');
  dateFin = signal<string>('');
  loading = signal<boolean>(false);
  progress = signal<number>(0);
  errorMessage = signal<string>('');
  successMessage = signal<string>('');
  warningMessages = signal<string[]>([]);
  importResult = signal<ImportResult | null>(null);
  statisticsData = signal<any>(null);
  loadingStatistics = signal<boolean>(false);

  // Computed
  canImport = computed(() => {
    return this.selectedFile() !== null &&
           this.dateDebut() !== '' &&
           this.dateFin() !== '' &&
           !this.loading();
  });

  constructor(private http: HttpClient) {
    // Initialiser les dates avec le mois courant
    const today = new Date();
    const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
    const lastDay = new Date(today.getFullYear(), today.getMonth() + 1, 0);
    
    this.dateDebut.set(this.formatDateForInput(firstDay));
    this.dateFin.set(this.formatDateForInput(lastDay));
  }

  private formatDateForInput(date: Date): string {
    const year = date.getFullYear().toString().padStart(4, '0');
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.selectedFile.set(file);
    this.resetMessages();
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
    formData.append('category', this.category());

    try {
      this.simulateProgress();

      const importResponse = await this.http.post<ImportResult>(
        this.endpoint(),
        formData
      ).toPromise();

      this.importResult.set(importResponse || null);
      this.progress.set(100);

      if (importResponse) {
        const warnings = [...(importResponse.avertissements ?? [])];

        if (importResponse.importees > 0 && importResponse.rejetees > 0) {
          warnings.unshift(`Import partiel : ${importResponse.importees} lignes importées et ${importResponse.rejetees} rejetées.`);
        } else if (importResponse.importees > 0) {
          this.successMessage.set(`Import réussi ! ${importResponse.importees} lignes importées sur ${importResponse.totalLignes}`);
        } else if (importResponse.rejetees > 0) {
          this.errorMessage.set(`Échec de l'import : aucune ligne importée, ${importResponse.rejetees} rejetées.`);
        } else {
          this.errorMessage.set('Erreur lors de l\'import : aucune ligne importée');
        }

        this.warningMessages.set(warnings);

        // Emit event for parent component
        this.importComplete.emit(importResponse);

        // Generate statistics after successful import
        if (importResponse.importees > 0) {
          this.generateStatistics();
        }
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

  private resetMessages(): void {
    this.errorMessage.set('');
    this.successMessage.set('');
    this.warningMessages.set([]);
  }

  private async generateStatistics(): Promise<void> {
    this.loadingStatistics.set(true);
    try {
      const statsResponse: any = await this.http.post(
        'http://localhost:8080/api/statistiques/generer',
        {
          dateDebut: this.dateDebut(),
          dateFin: this.dateFin()
        }
      ).toPromise();

      console.log('Statistics generated:', statsResponse);
      if (statsResponse && statsResponse.success) {
        this.statisticsData.set(statsResponse.data);
      }
    } catch (error: any) {
      console.error('Error generating statistics:', error);
    } finally {
      this.loadingStatistics.set(false);
    }
  }

  formatStatistics(data: any): any[] {
    const stats: { label: string; value: number | string; period: string }[] = [];
    
    if (data.traficGeneral && data.traficGeneral.disponible !== false) {
      stats.push({
        label: 'Escales',
        value: data.traficGeneral.escales || 0,
        period: 'Trafic général'
      });
    }
    
    if (data.hydrocarbures && data.hydrocarbures.disponible !== false) {
      stats.push({
        label: 'Hydrocarbures',
        value: data.hydrocarbures.volumeTotal || 0,
        period: 'Marchandises'
      });
    }
    
    if (data.conteneursGeneral && data.conteneursGeneral.disponible !== false) {
      stats.push({
        label: 'Conteneurs EVP',
        value: data.conteneursGeneral.conteneursPlein || 0,
        period: 'Conteneurs'
      });
    }
    
    if (data.unitesRoulantes && data.unitesRoulantes.disponible !== false) {
      stats.push({
        label: 'Unités roulantes',
        value: data.unitesRoulantes.totalUnitesRoulantes || 0,
        period: 'UR'
      });
    }
    
    if (data.passagers && data.passagers.disponible !== false) {
      stats.push({
        label: 'Passagers',
        value: data.passagers.totalPassagers || 0,
        period: 'Passagers'
      });
    }

    if (data.attenteRade && data.attenteRade.disponible !== false) {
      stats.push({
        label: 'Attente en rade',
        value: Number(data.attenteRade.attenteRadeHeures).toFixed(2),
        period: 'Heures'
      });
    }

    if (data.escaleMoyenne && data.escaleMoyenne.disponible !== false) {
      stats.push({
        label: 'Durée moyenne d’escale',
        value: Number(data.escaleMoyenne.dureeMoyenneHeures).toFixed(2),
        period: 'Heures'
      });
    }

    if (data.tauxOccupation && data.tauxOccupation.disponible !== false) {
      stats.push({
        label: 'Occupation des quais',
        value: Number(data.tauxOccupation.tauxOccupation).toFixed(1),
        period: '%'
      });
    }
    
    if (data.dashboardKpis && data.dashboardKpis.kpis) {
      data.dashboardKpis.kpis.forEach((kpi: any) => {
        const label = String(kpi.label ?? '').trim().toLowerCase();
        const isDuplicate = stats.some(stat =>
          stat.label.trim().toLowerCase() === label &&
          Number(stat.value) === Number(kpi.valeur)
        );

        if (isDuplicate) {
          return;
        }

        stats.push({
          label: kpi.label,
          value: kpi.valeur,
          period: kpi.periode
        });
      });
    }
    
    return stats;
  }

  unavailableStatistics(data: any): string[] {
    return Array.isArray(data?.indicateursIndisponibles) ? data.indicateursIndisponibles : [];
  }
}
