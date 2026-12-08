import { Component, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../environments/environment';

export interface ImportResult {
  totalLignes: number;
  importees: number;
  rejetees: number;
  erreurs: Array<{ numeroLigne: number; message: string }>;
  anomalies: Array<{ numeroLigne: number; champ: string; message: string }>;
  kpiStatistiques?: KpiStatistiques;
}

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
  statistiquesColonnes?: Map<string, StatistiquesColonne>;
  resumeNettoyage: string;
}

export interface StatistiquesColonne {
  nomColonne: string;
  totalValeurs: number;
  valeursManquantes: number;
  valeursRemplacees: number;
  tauxRemplissage: number;
  typeDonnees: string;
  valeurDominante?: string;
  valeurMoinsFrequente?: string;
  moyenne?: number;
  ecartType?: number;
  lignesAvecValeursManquantes?: number[];
  outliers?: string[];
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
  selector: 'app-page-placeholder',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <main class="placeholder-page">
      <section class="placeholder-card">
        <h1>{{ titre }}</h1>
        <p>Importez vos fichiers (.csv, .xlsx, .txt) pour générer les statistiques.</p>

        <!-- Sélecteur de période -->
        <div class="period-form">
          <div class="field-row">
            <label>
              Début de période
              <input type="date" [value]="dateDebut()" (input)="dateDebut.set($any($event.target).value)" />
            </label>
            <label>
              Fin de période
              <input type="date" [value]="dateFin()" (input)="dateFin.set($any($event.target).value)" />
            </label>
          </div>
        </div>

        <!-- Zone d'upload -->
        <div class="upload-section">
          <input type="file" accept=".csv,.xlsx,.txt" (change)="onFileSelected($event)" [disabled]="loading()" class="file-input" />
          <button type="button" [disabled]="!canImport() || loading()" (click)="importFile()" class="btn-import">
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
          <div class="error-message">
            <div class="alert-icon">⚠️</div>
            <div class="alert-content">
              <strong>Erreur</strong>
              <p>{{ errorMessage() }}</p>
            </div>
          </div>
        }

        @if (successMessage()) {
          <div class="success-message">
            <div class="alert-icon">✅</div>
            <div class="alert-content">
              <strong>Succès</strong>
              <p>{{ successMessage() }}</p>
            </div>
          </div>
        }

        @if (warningMessage()) {
          <div class="warning-message">
            <div class="alert-icon">ℹ️</div>
            <div class="alert-content">
              <strong>Import partiel</strong>
              <p>{{ warningMessage() }}</p>
            </div>
          </div>
        }

        <!-- Dashboard statistique du fichier -->
        @if (importResult() && importResult()?.kpiStatistiques) {
          <div class="kpi-section">
            <h3>📊 Dashboard statistique du fichier</h3>
            <div class="kpi-summary">
              <p>Vue d’ensemble des données détectées dans le fichier importé.</p>
            </div>
            <div class="kpi-grid">
              <div class="kpi-card">
                <div class="kpi-value">{{ importResult()?.kpiStatistiques?.totalLignes }}</div>
                <div class="kpi-label">Lignes lues</div>
              </div>
              <div class="kpi-card">
                <div class="kpi-value">{{ importResult()?.kpiStatistiques?.lignesImportees }}</div>
                <div class="kpi-label">Lignes importées</div>
              </div>
              <div class="kpi-card">
                <div class="kpi-value">{{ importResult()?.kpiStatistiques?.doublonsElimines }}</div>
                <div class="kpi-label">Doublons détectés</div>
              </div>
              <div class="kpi-card">
                <div class="kpi-value">{{ importResult()?.kpiStatistiques?.totalValeursManquantes || 0 }}</div>
                <div class="kpi-label">Valeurs manquantes</div>
              </div>
              <div class="kpi-card">
                <div class="kpi-value">{{ importResult()?.kpiStatistiques?.completenessRate?.toFixed(1) || 0 }}%</div>
                <div class="kpi-label">Complétude</div>
              </div>
              <div class="kpi-card">
                <div class="kpi-value">{{ importResult()?.kpiStatistiques?.qualityScore?.toFixed(1) || 0 }}%</div>
                <div class="kpi-label">Qualité du fichier</div>
              </div>
            </div>
            
            @if (importResult()?.kpiStatistiques?.statistiquesColonnes) {
              <div class="colonnes-stats">
                <h4>Complétude par colonne</h4>
                <div class="colonnes-table">
                  <div class="table-header">
                    <div>Colonne</div>
                    <div>Type</div>
                    <div>Total</div>
                    <div>Manquantes</div>
                    <div>Remplacées</div>
                    <div>Taux Remplissage</div>
                    <div>Valeur Dominante</div>
                    <div>Valeur Min Fréquente</div>
                    <div>Moyenne</div>
                    <div>Écart Type</div>
                    <div>Outliers</div>
                  </div>
                  @for (colonne of columnEntries(); track colonne.nomColonne) {
                    <div class="table-row">
                      <div>{{ colonne.nomColonne }}</div>
                      <div>{{ colonne.typeDonnees }}</div>
                      <div>{{ colonne.totalValeurs }}</div>
                      <div>{{ colonne.valeursManquantes }}</div>
                      <div>{{ colonne.valeursRemplacees }}</div>
                      <div>{{ colonne.tauxRemplissage?.toFixed(1) || 0 }}%</div>
                      <div>{{ colonne.valeurDominante || '-' }}</div>
                      <div>{{ colonne.valeurMoinsFrequente || '-' }}</div>
                      <div>{{ colonne.moyenne?.toFixed(2) || '-' }}</div>
                      <div>{{ colonne.ecartType?.toFixed(2) || '-' }}</div>
                      <div>{{ colonne.outliers?.length > 0 ? colonne.outliers.join(', ') : '-' }}</div>
                    </div>
                  }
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
            <div class="errors-list">
              @for (error of importResult()!.erreurs; track error.numeroLigne + error.message) {
                <div class="error-item">
                  <span class="error-line">Ligne {{ error.numeroLigne }}</span>
                  <span class="error-message">{{ error.message }}</span>
                </div>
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
                <span class="stat-value">{{ anomalySummary().length }}</span>
                <span class="stat-label">Types d’anomalies</span>
              </div>
            </div>
          </div>
        }

        <!-- Résultats statistiques -->
        @if (statistiqueResult() && statistiqueResult()!.success) {
          <div class="stats-section">
            <h3>📊 Statistiques générées</h3>
            <p class="stats-message">{{ statistiqueResult()!.message }}</p>
            @if (statistiqueResult()!.data?.indicateursIndisponibles?.length > 0) {
              <div class="report-section warning">
                <h3>Indicateurs non calculés</h3>
                <ul>
                  @for (reason of statistiqueResult()!.data.indicateursIndisponibles; track reason) {
                    <li>{{ reason }}</li>
                  }
                </ul>
              </div>
            }
            
            @if (statistiqueResult()!.tableau && statistiqueResult()!.tableau.length > 0) {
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
            }
          </div>
        }

        <a routerLink="/dashboard" class="back-link">Retour au tableau de bord</a>
      </section>
    </main>
  `,
  styles: [
    `
    :host { display: block; min-height: 100vh; background: #ffffff; color: #1f2937; }
    .placeholder-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 24px; }
    .placeholder-card { width: 100%; max-width: 720px; background: #ffffff; border-radius: 20px; padding: 36px; box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12); border: 1px solid #e5e7eb; }
    h1 { margin: 0 0 14px; font-size: 2rem; color: #0f172a; }
    p { margin: 0 0 24px; color: #4b5563; line-height: 1.7; }
    
    .period-form { display: grid; gap: 16px; margin-bottom: 22px; }
    .field-row { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 16px; }
    label { display: grid; gap: 8px; color: #374151; font-size: 0.95rem; }
    input { width: 100%; border-radius: 10px; border: 1px solid #d1d5db; background: #f9fafb; color: #111827; padding: 10px 12px; }
    
    .upload-section { display: flex; gap: 12px; align-items: center; margin: 18px 0; flex-wrap: wrap; }
    .file-input { flex: 1; }
    .btn-import { border: none; border-radius: 10px; padding: 12px 16px; background: #0d6efd; color: white; font-weight: 700; cursor: pointer; display: inline-flex; align-items: center; gap: 8px; }
    .btn-import:disabled { opacity: 1; cursor: not-allowed; background: #6c757d; }
    .btn-import:not(:disabled):hover { background: #0b5ed7; }
    .spinner { width: 14px; height: 14px; border: 2px solid rgba(255,255,255,.4); border-top-color: white; border-radius: 50%; display: inline-block; animation: spin .8s linear infinite; }
    
    .progress-container { margin-top: 16px; position: relative; }
    .progress-bar { height: 8px; background: linear-gradient(90deg, #0d6efd, #0a58ca); border-radius: 4px; transition: width 0.3s ease; }
    .progress-text { position: absolute; right: 0; top: -20px; font-size: 12px; color: #666; font-weight: 500; }
    
    .error-message, .success-message { display: flex; gap: 12px; padding: 14px 16px; border-radius: 8px; margin-top: 16px; }
    .error-message { background: #f8d7da; color: #842029; border: 1px solid #f5c2c7; }
    .success-message { background: #d1e7dd; color: #0f5132; border: 1px solid #badbcc; }
    .warning-message { display: flex; gap: 12px; padding: 14px 16px; border-radius: 8px; margin-top: 16px; background: #fff3cd; color: #664d03; border: 1px solid #ffecb5; }
    .alert-icon { font-size: 20px; }
    .alert-content strong { display: block; margin-bottom: 4px; }
    .alert-content p { margin: 0; font-size: 13px; }
    
    .kpi-section { margin-top: 24px; padding: 20px; background: #f8f9fa; border-radius: 12px; border: 1px solid #e9ecef; }
    .kpi-section h3 { margin: 0 0 16px; font-size: 18px; font-weight: 600; color: #1a1a2e; }
    .kpi-summary { background: #e7f3ff; padding: 12px 16px; border-radius: 8px; border-left: 4px solid #0d6efd; margin-bottom: 16px; }
    .kpi-summary p { margin: 0; color: #0c5460; font-size: 14px; }
    .kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 12px; margin-bottom: 20px; }
    .kpi-card { background: white; padding: 16px; border-radius: 10px; border: 1px solid #e5e7eb; display: flex; flex-direction: column; align-items: center; gap: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }
    .kpi-value { font-size: 24px; font-weight: 700; color: #0d6efd; }
    .kpi-label { font-size: 12px; color: #666; font-weight: 500; text-align: center; }
    
    .colonnes-stats { margin-top: 20px; }
    .colonnes-stats h4 { margin: 0 0 12px; font-size: 16px; font-weight: 600; color: #1a1a2e; }
    .colonnes-table { background: white; border-radius: 8px; border: 1px solid #e5e7eb; overflow: hidden; }
    .table-header { display: grid; grid-template-columns: repeat(10, 1fr); gap: 8px; padding: 12px 16px; background: #f1f3f4; font-weight: 600; font-size: 12px; color: #1a1a2e; border-bottom: 1px solid #e5e7eb; }
    .table-row { display: grid; grid-template-columns: repeat(10, 1fr); gap: 8px; padding: 10px 16px; border-bottom: 1px solid #f1f3f4; font-size: 12px; color: #374151; }
    .table-row:last-child { border-bottom: none; }
    .table-row:hover { background: #f8f9fa; }
    
    .report-section { margin-top: 24px; padding-top: 20px; border-top: 1px solid #e9ecef; }
    .report-section.warning { background: #fff3cd; border: 1px solid #ffecb5; border-radius: 8px; padding: 16px; }
    .report-section h3 { font-size: 16px; font-weight: 600; color: #1a1a2e; margin-bottom: 12px; }
    .report-stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(120px, 1fr)); gap: 12px; margin-bottom: 16px; }
    .stat-item { background: #f8f9fa; padding: 12px; border-radius: 8px; display: flex; flex-direction: column; gap: 4px; }
    .stat-value { font-size: 20px; font-weight: 600; color: #1a1a2e; }
    .stat-value.success { color: #0f5132; }
    .stat-value.error { color: #dc3545; }
    .stat-label { font-size: 12px; color: #666; }
    .errors-list, .missing-data-list { display: flex; flex-direction: column; gap: 8px; }
    .error-item, .missing-item { display: flex; gap: 12px; padding: 10px 12px; background: #fff5f5; border-left: 3px solid #dc3545; border-radius: 4px; font-size: 13px; }
    .missing-item { background: #fffbf0; border-left-color: #ffc107; }
    .error-line, .missing-line { font-weight: 600; color: #dc3545; min-width: 80px; }
    .missing-line { color: #856404; }
    .error-message, .missing-message { color: #842029; flex: 1; }
    
    .stats-section { margin-top: 24px; padding-top: 20px; border-top: 1px solid #e9ecef; }
    .stats-section h3 { font-size: 16px; font-weight: 600; color: #1a1a2e; margin-bottom: 12px; }
    .stats-message { color: #666; font-size: 14px; margin-bottom: 16px; }
    .table-container { overflow-x: auto; border-radius: 8px; border: 1px solid #e8ecf0; }
    .stats-table { width: 100%; border-collapse: collapse; font-size: 13px; }
    .stats-table th { background: #f8f9fa; padding: 12px 14px; text-align: left; font-weight: 600; color: #444; border-bottom: 1px solid #e8ecf0; }
    .stats-table td { padding: 12px 14px; border-bottom: 1px solid #f0f0f0; color: #333; }
    .stats-table tr:last-child td { border-bottom: none; }
    .stats-table tr:hover td { background: #fafbfc; }
    
    .back-link { display: inline-flex; align-items: center; gap: 8px; color: #2563eb; text-decoration: none; font-weight: 600; margin-top: 24px; }
    .back-link:hover { text-decoration: underline; }
    
    @keyframes spin { to { transform: rotate(360deg); } }
    `
  ]
})
export class PagePlaceholderComponent {
  titre = '';
  path = '';
  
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
  statistiqueResult = signal<StatistiqueResult | null>(null);

  readonly columnEntries = computed(() => {
    const rawColumns = this.importResult()?.kpiStatistiques?.statistiquesColonnes;

    if (!rawColumns) {
      return [];
    }

    if (rawColumns instanceof Map) {
      return Array.from(rawColumns.values());
    }

    if (Array.isArray(rawColumns)) {
      return rawColumns;
    }

    return Object.values(rawColumns as Record<string, any>);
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

  // Computed
  canImport = computed(() => {
    return this.selectedFile() !== null && 
           this.dateDebut() !== '' && 
           this.dateFin() !== '' &&
           !this.loading();
  });

  constructor(
    route: ActivatedRoute,
    private http: HttpClient
  ) {
    this.titre = route.snapshot.data['titre'] ?? 'Page temporaire';
    
    // Debug: Check if token exists on component load
    const token = localStorage.getItem('stat_access_token');
    console.log('🔍 Component load - Token exists?', !!token);
    if (token) {
      console.log('🔍 Token preview:', token.substring(0, 20) + '...');
    }
    this.path = route.snapshot.url.map(segment => segment.path).join('/') || '/';
    this.apiUrl = environment.apiUrl;
  }

  private apiUrl: string;

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile.set(input.files?.[0] ?? null);
    this.resetMessages();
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
      this.simulateProgress();

      const url = `${this.apiUrl}/import/file`;
      console.log('🔍 Requesting URL:', url);
      console.log('📦 FormData contents:', {
        file: this.selectedFile()?.name,
        dateDebut: this.dateDebut(),
        dateFin: this.dateFin()
      });

      const token = localStorage.getItem('stat_access_token');
      const headers: { [key: string]: string } = {};
      if (token) {
        headers['Authorization'] = `Bearer ${token}`;
        console.log('✅ Adding Authorization header');
      } else {
        console.log('⚠️ No token found in localStorage');
      }

      const importResponse = await this.http.post<ImportResult>(
        url,
        formData,
        { headers }
      ).toPromise();

      console.log('✅ Import response:', importResponse);
      this.importResult.set(importResponse || null);
      this.progress.set(100);

      if (importResponse && importResponse.importees > 0) {
        if (importResponse.rejetees > 0) {
          this.warningMessage.set(
            `Import partiel : ${importResponse.importees} lignes importées et ${importResponse.rejetees} rejetées.`
          );
        } else {
          this.successMessage.set(`Import réussi ! ${importResponse.importees} lignes importées sur ${importResponse.totalLignes}`);
        }
        await this.generateStatistiques();
      } else if (importResponse && importResponse.rejetees > 0) {
        this.errorMessage.set(`Échec de l'import : aucune ligne importée, ${importResponse.rejetees} rejetées.`);
      } else {
        this.errorMessage.set('Erreur lors de l\'import : aucune ligne importée');
      }
    } catch (error: any) {
      console.error('❌ Import error details:', {
        status: error?.status,
        statusText: error?.statusText,
        message: error?.error?.message,
        error: error?.error?.error,
        fullError: error
      });

      let errorMsg = 'Une erreur est survenue pendant l\'import';
      
      if (error?.status === 403) {
        errorMsg = '❌ Accès refusé (403) - Vérifiez que vous êtes connecté et que vous avez les permissions nécessaires';
      } else if (error?.status === 401) {
        errorMsg = '❌ Non authentifié (401) - Veuillez vous reconnecter';
      } else if (error?.status === 400) {
        errorMsg = `❌ Erreur de requête (400) - ${error?.error?.message || 'Format de fichier ou paramètres invalides'}`;
      } else if (error?.status === 500) {
        // Try to extract error details from response body
        if (error?.error?.erreurs && error?.error?.erreurs.length > 0) {
          const serverErrors = error?.error?.erreurs.map((e: any) => e.message || e).join(' | ');
          errorMsg = `❌ Erreur serveur: ${serverErrors}`;
        } else {
          errorMsg = '❌ Erreur serveur (500) - Veuillez réessayer plus tard';
        }
      } else {
        errorMsg = error?.error?.message || error?.error?.error || errorMsg;
      }

      this.errorMessage.set(errorMsg);
    } finally {
      this.loading.set(false);
    }
  }

  private async generateStatistiques(): Promise<void> {
    try {
      const token = localStorage.getItem('stat_access_token');
      const headers: { [key: string]: string } = {};
      if (token) {
        headers['Authorization'] = `Bearer ${token}`;
      }

      const statsResponse = await this.http.post<StatistiqueResult>(
        `${this.apiUrl}/statistiques/generer`,
        {
          dateDebut: this.dateDebut(),
          dateFin: this.dateFin()
        },
        { headers }
      ).toPromise();

      this.statistiqueResult.set(statsResponse || null);
    } catch (error: any) {
      console.error('Erreur génération statistiques:', error);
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
    this.warningMessage.set('');
  }
}
