import { Component, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

export interface ImportResponse {
  totalLignes: number;
  importees: number;
  rejetees: number;
  erreurs: Array<{ numeroLigne: number; message: string }>;
  avertissements: string[];
  mappingReport?: string;
}

export interface TrafficType {
  id: string;
  label: string;
  icon: string;
  description: string;
}

@Component({
  selector: 'app-manifeste-import',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="manifeste-import-page">
      <div class="import-card">
        <h2>Import de Manifestes</h2>
        <p>Importez vos fichiers de manifestes (.xlsx) pour générer les statistiques par type de trafic.</p>

        <!-- Sélecteur de type de trafic -->
        <div class="traffic-selector">
          <h3>Type de trafic</h3>
          <div class="traffic-grid">
            @for (traffic of trafficTypes(); track traffic.id) {
              <button 
                class="traffic-card" 
                [class.active]="selectedTraffic() === traffic.id"
                (click)="selectTraffic(traffic.id)"
                [disabled]="loading()"
              >
                <span class="traffic-icon">{{ traffic.icon }}</span>
                <span class="traffic-label">{{ traffic.label }}</span>
                <span class="traffic-desc">{{ traffic.description }}</span>
              </button>
            }
          </div>
        </div>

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
              [disabled]="loading()"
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
              [disabled]="loading()"
            />
          </div>
        </div>

        <!-- Zone d'upload -->
        <div class="upload-box">
          <input 
            type="file" 
            accept=".xlsx" 
            (change)="onFileSelected($event)" 
            [disabled]="loading()"
            class="file-input"
          />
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
            <h3>Résumé de l'import</h3>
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
            
            @if (importResult()!.mappingReport) {
              <div class="mapping-report">
                <h4>Mapping des colonnes</h4>
                <pre>{{ importResult()!.mappingReport }}</pre>
              </div>
            }
          </div>
        }

        @if (importResult() && importResult()!.erreurs && importResult()!.erreurs.length > 0) {
          <div class="report-section error-section">
            <h3>Erreurs détectées</h3>
            <div class="errors-list">
              @for (error of importResult()!.erreurs.slice(0, 10); track error.numeroLigne) {
                <div class="error-item">
                  <span class="error-line">Ligne {{ error.numeroLigne }}</span>
                  <span class="error-message">{{ error.message }}</span>
                </div>
              }
              @if (importResult()!.erreurs.length > 10) {
                <p class="more-errors">... et {{ importResult()!.erreurs.length - 10 }} autres erreurs</p>
              }
            </div>
          </div>
        }
      </div>
    </section>
  `,
  styles: [
    `
      .manifeste-import-page { min-height: 100vh; padding: 32px; background: #f7f8fb; }
      .import-card { max-width: 1000px; margin: 0 auto; background: #fff; border-radius: 24px; padding: 32px; box-shadow: 0 18px 45px rgba(15, 23, 42, 0.08); }
      
      .import-card h2 { margin: 0 0 8px; font-size: 24px; font-weight: 700; color: #1a1a2e; }
      .import-card > p { margin: 0 0 24px; color: #64748b; font-size: 14px; }
      
      .traffic-selector { margin-bottom: 24px; }
      .traffic-selector h3 { margin: 0 0 16px; font-size: 16px; font-weight: 600; color: #1a1a2e; }
      .traffic-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 12px; }
      
      .traffic-card {
        display: flex; flex-direction: column; gap: 8px;
        padding: 16px; border: 2px solid #e8ecf0; border-radius: 12px;
        background: #f8fafc; cursor: pointer; transition: all 0.2s ease;
        text-align: left;
      }
      .traffic-card:hover:not(:disabled) { border-color: #0d6efd; background: #eff6ff; }
      .traffic-card.active { border-color: #0d6efd; background: #eff6ff; }
      .traffic-card:disabled { opacity: 0.5; cursor: not-allowed; }
      
      .traffic-icon { font-size: 24px; }
      .traffic-label { font-size: 14px; font-weight: 600; color: #1a1a2e; }
      .traffic-desc { font-size: 12px; color: #64748b; }
      
      .period-selector { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; margin-bottom: 24px; }
      .form-group { display: flex; flex-direction: column; gap: 6px; }
      .form-group label { font-size: 13px; font-weight: 500; color: #444; }
      .form-input { padding: 10px 12px; border: 1px solid #e8ecf0; border-radius: 8px; font-size: 14px; font-family: inherit; transition: border-color 0.15s; }
      .form-input:focus { outline: none; border-color: #0d6efd; }
      .form-input:disabled { background: #f8f9fa; cursor: not-allowed; }
      
      .upload-box { display: flex; gap: 12px; align-items: center; margin: 18px 0; flex-wrap: wrap; }
      .file-input { flex: 1; padding: 10px; border: 2px dashed #e8ecf0; border-radius: 8px; cursor: pointer; }
      .file-input:disabled { opacity: 0.5; cursor: not-allowed; }
      .btn-import { border: none; border-radius: 12px; padding: 10px 16px; background: #0d6efd; color: #fff; cursor: pointer; display: inline-flex; align-items: center; gap: 8px; font-size: 14px; font-weight: 600; }
      .btn-import:disabled { opacity: 0.5; cursor: not-allowed; background: #6c757d; }
      .spinner { width: 14px; height: 14px; border: 2px solid rgba(255,255,255,.4); border-top-color: white; border-radius: 50%; display: inline-block; animation: spin .8s linear infinite; }
      
      .progress-container { margin-top: 16px; position: relative; }
      .progress-bar { height: 8px; background: linear-gradient(90deg, #0d6efd, #0a58ca); border-radius: 4px; transition: width 0.3s ease; }
      .progress-text { position: absolute; right: 0; top: -20px; font-size: 12px; color: #666; font-weight: 500; }
      
      .alert { display: flex; gap: 12px; padding: 14px 16px; border-radius: 8px; margin-top: 16px; }
      .alert.error { background: #f8d7da; color: #842029; border: 1px solid #f5c2c7; }
      .alert.success { background: #d1e7dd; color: #0f5132; border: 1px solid #badbcc; }
      .alert.warning { background: #fff3cd; color: #856404; border: 1px solid #ffecb5; }
      .alert-icon { font-size: 20px; }
      .alert-content { flex: 1; }
      .alert-content strong { display: block; margin-bottom: 4px; }
      .alert-content p { margin: 0; font-size: 13px; }
      .alert-content ul { margin: 4px 0 0; padding-left: 20px; font-size: 13px; }
      .alert-content li { margin: 2px 0; }
      
      .report-section { margin-top: 24px; padding-top: 20px; border-top: 1px solid #e9ecef; }
      .report-section.error-section { background: #fff5f5; border: 1px solid #fed7d7; border-radius: 8px; padding: 16px; }
      .report-section h3 { font-size: 16px; font-weight: 600; color: #1a1a2e; margin-bottom: 12px; }
      .report-section h4 { font-size: 14px; font-weight: 600; color: #1a1a2e; margin-bottom: 8px; }
      
      .report-stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(120px, 1fr)); gap: 12px; margin-bottom: 16px; }
      .stat-item { background: #f8f9fa; padding: 12px; border-radius: 8px; display: flex; flex-direction: column; gap: 4px; }
      .stat-value { font-size: 20px; font-weight: 600; color: #1a1a2e; }
      .stat-value.success { color: #0f5132; }
      .stat-value.error { color: #dc3545; }
      .stat-label { font-size: 12px; color: #666; }
      
      .mapping-report { margin-top: 16px; padding: 12px; background: #f8f9fa; border-radius: 8px; }
      .mapping-report pre { margin: 0; font-size: 11px; color: #444; white-space: pre-wrap; word-break: break-all; }
      
      .errors-list { display: flex; flex-direction: column; gap: 8px; }
      .error-item { display: flex; gap: 12px; padding: 10px 12px; background: #fff; border-left: 3px solid #dc3545; border-radius: 4px; font-size: 13px; }
      .error-line { font-weight: 600; color: #dc3545; min-width: 80px; }
      .error-message { color: #842029; flex: 1; }
      .more-errors { margin: 8px 0 0; font-size: 12px; color: #666; font-style: italic; }
      
      @keyframes spin { to { transform: rotate(360deg); } }
    `
  ]
})
export class ManifesteImportComponent {
  // Types de trafic disponibles
  trafficTypes = signal<TrafficType[]>([
    { id: 'global', label: 'Trafic global', icon: '🌍', description: 'Statistiques générales du port' },
    { id: 'marchandises', label: 'Marchandises & Conteneurs', icon: '📦', description: 'Hydrocarbures, conteneurs, marchandises diverses' },
    { id: 'ur_navires', label: 'UR & Navires', icon: '🚢', description: 'Unités roulantes et trafic maritime' },
    { id: 'escale', label: 'Analyse par escale', icon: '📊', description: 'Statistiques détaillées par escale' },
    { id: 'indicateurs', label: 'Indicateurs', icon: '📈', description: 'KPI et indicateurs de performance' },
    { id: 'performance', label: 'Performance portuaire', icon: '⚡', description: 'Taux d\'occupation, temps d\'attente' }
  ]);

  // Signals pour l'état
  selectedTraffic = signal<string>('');
  selectedFile = signal<File | null>(null);
  dateDebut = signal<string>('');
  dateFin = signal<string>('');
  loading = signal<boolean>(false);
  progress = signal<number>(0);
  errorMessage = signal<string>('');
  successMessage = signal<string>('');
  warningMessages = signal<string[]>([]);
  importResult = signal<ImportResponse | null>(null);

  // Computed
  canImport = computed(() => {
    return this.selectedTraffic() !== '' &&
           this.selectedFile() !== null &&
           this.dateDebut() !== '' &&
           this.dateFin() !== '' &&
           !this.loading();
  });

  constructor(private http: HttpClient) {
    // Initialiser les dates avec le mois courant
    const today = new Date();
    const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
    const lastDay = new Date(today.getFullYear(), today.getMonth() + 1, 0);
    
    this.dateDebut.set(firstDay.toISOString().split('T')[0]);
    this.dateFin.set(lastDay.toISOString().split('T')[0]);
  }

  selectTraffic(trafficId: string): void {
    this.selectedTraffic.set(trafficId);
    this.resetMessages();
    this.importResult.set(null);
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

    try {
      this.simulateProgress();

      const importResponse = await this.http.post<ImportResponse>(
        '/api/import/manifeste',
        formData
      ).toPromise();

      this.importResult.set(importResponse || null);
      this.progress.set(100);

      if (importResponse) {
        if (importResponse.importees > 0) {
          this.successMessage.set(`Import réussi ! ${importResponse.importees} lignes importées sur ${importResponse.totalLignes}`);
        } else if (importResponse.rejetees > 0) {
          this.errorMessage.set(`Import partiel : ${importResponse.importees} lignes importées, ${importResponse.rejetees} rejetées`);
        } else {
          this.errorMessage.set('Erreur lors de l\'import : aucune ligne importée');
        }

        if (importResponse.avertissements && importResponse.avertissements.length > 0) {
          this.warningMessages.set(importResponse.avertissements);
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
}
