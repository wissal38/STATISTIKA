import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ImportService, RapportImport } from '../../core/services/import.service';

@Component({
  selector: 'app-import',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="import-card">
      <h2>Import Excel des escales</h2>
      <p>Sélectionnez un fichier Excel .xlsx pour importer les données vers la table ESC_ESCALE.</p>

      <div class="upload-box">
        <input type="file" accept=".xlsx" (change)="onFileSelected($event)" />
        <button type="button" class="btn-import" [disabled]="!selectedFile || loading" (click)="importFile()">
          @if (loading) {
            <span class="spinner"></span>
          }
          {{ loading ? 'Importation...' : 'Importer' }}
        </button>
      </div>

      @if (errorMessage) {
        <div class="alert error">{{ errorMessage }}</div>
      }

      @if (rapport) {
        <div class="report-box">
          <h3>Rapport d'import</h3>
          <div class="stats">
            <div><strong>{{ rapport.totalLignes }}</strong><span>Total lignes</span></div>
            <div><strong>{{ rapport.importees }}</strong><span>Importées</span></div>
            <div><strong>{{ rapport.rejetees }}</strong><span>Rejetées</span></div>
          </div>

          @if (rapport.erreurs.length) {
            <div class="errors">
              <h4>Erreurs</h4>
              <table>
                <thead>
                  <tr>
                    <th>Ligne</th>
                    <th>Message</th>
                  </tr>
                </thead>
                <tbody>
                  @for (error of rapport.erreurs; track error.numeroLigne + error.message) {
                    <tr>
                      <td>{{ error.numeroLigne }}</td>
                      <td>{{ error.message }}</td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }
        </div>
      }
    </div>
  `,
  styles: [`
    .import-card { max-width: 980px; margin: 24px auto; background: white; border-radius: 12px; padding: 24px; box-shadow: 0 8px 30px rgba(0,0,0,0.06); }
    .upload-box { display: flex; gap: 12px; align-items: center; margin: 18px 0; flex-wrap: wrap; }
    .btn-import { display: inline-flex; align-items: center; justify-content: center; gap: 8px; background: #0d6efd; color: white; border: none; padding: 10px 16px; border-radius: 8px; cursor: pointer; }
    .btn-import:disabled { opacity: 0.6; cursor: not-allowed; }
    .spinner { width: 14px; height: 14px; border: 2px solid rgba(255,255,255,0.4); border-top-color: white; border-radius: 50%; display: inline-block; animation: spin 0.8s linear infinite; }
    .alert { padding: 12px 14px; border-radius: 8px; margin-top: 12px; }
    .alert.error { background: #f8d7da; color: #842029; border: 1px solid #f5c2c7; }
    .report-box { margin-top: 20px; border-top: 1px solid #e9ecef; padding-top: 16px; }
    .stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 12px; margin-top: 12px; }
    .stats > div { background: #f8f9fa; padding: 12px; border-radius: 8px; display: flex; flex-direction: column; gap: 4px; }
    .errors table { width: 100%; border-collapse: collapse; margin-top: 10px; }
    .errors th, .errors td { padding: 10px; text-align: left; border-bottom: 1px solid #e9ecef; }
    @keyframes spin { to { transform: rotate(360deg); } }
  `]
})
export class ImportComponent {
  selectedFile: File | null = null;
  loading = false;
  rapport: RapportImport | null = null;
  errorMessage = '';

  constructor(private importService: ImportService) {}

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile = input.files?.[0] ?? null;
    this.errorMessage = '';
    this.rapport = null;
  }

  importFile(): void {
    if (!this.selectedFile) {
      this.errorMessage = 'Veuillez sélectionner un fichier Excel valide.';
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.rapport = null;

    const formData = new FormData();
    formData.append('file', this.selectedFile, this.selectedFile.name);

    this.importService.importEscales(formData).subscribe({
      next: (response) => {
        this.loading = false;
        this.rapport = response;
        if (response.rejetees > 0) {
          this.errorMessage = '';
        }
      },
      error: (err) => {
        this.loading = false;
        this.rapport = null;
        const message = err?.error?.message || err?.error?.error || 'Une erreur est survenue pendant l’import.';
        this.errorMessage = message;
      }
    });
  }
}
