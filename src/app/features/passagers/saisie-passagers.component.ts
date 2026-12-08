import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TopbarComponent } from '../../layout/topbar/topbar.component';
import { StatistiqueService } from '../../core/services/statistique.service';
import { PassagerVehiculeRequest } from '../../core/models/user.model';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-saisie-passagers',
  standalone: true,
  imports: [CommonModule, FormsModule, TopbarComponent],
  template: `
    <div class="page-wrap">
      <app-topbar titre="Saisie manuelle — Passagers & véhicules"></app-topbar>
      <div class="page-content">

        <div class="form-card">
          <div class="form-title">Nouvelle saisie</div>

          <div class="form-grid">
            <div class="form-group">
              <label>Code Port</label>
              <input type="text" [(ngModel)]="saisie.portCode" placeholder="ex: LG" />
            </div>
            <div class="form-group">
              <label>Nombre de passagers</label>
              <input type="number" [(ngModel)]="saisie.nbrePassagers" min="0" />
            </div>
            <div class="form-group">
              <label>Nombre de véhicules</label>
              <input type="number" [(ngModel)]="saisie.nbreVehicules" min="0" />
            </div>
            <div class="form-group">
              <label>Nombre de motos</label>
              <input type="number" [(ngModel)]="saisie.nbreMotos" min="0" />
            </div>
            <div class="form-group">
              <label>Type de passager</label>
              <select [(ngModel)]="saisie.typePassager">
                <option value="CROISIERE">Croisière</option>
                <option value="FERRY">Ferry</option>
                <option value="REGULIER">Régulier</option>
              </select>
            </div>
          </div>

          <div class="paste-section">
            <label>Import via copier-coller (Excel)</label>
            <textarea [(ngModel)]="pasteData" rows="5"
              placeholder="Collez ici les données copiées depuis Excel (colonnes : portCode | nbrePassagers | nbreVehicules | nbreMotos | typePassager)"
              (paste)="onPaste($event)"></textarea>
            <button class="btn-secondary" (click)="parserPaste()">Analyser le collage</button>
          </div>

          <div class="form-actions">
            <button class="btn-primary" (click)="soumettre()">Enregistrer la saisie</button>
            <button class="btn-reset" (click)="reinitialiser()">Réinitialiser</button>
          </div>

          <div class="success-msg" *ngIf="successMsg">{{ successMsg }}</div>
        </div>

        <div class="recent-card">
          <div class="form-title">Saisies récentes</div>
          <table class="data-table">
            <thead>
              <tr>
                <th>Port</th>
                <th class="num">Passagers</th>
                <th class="num">Véhicules</th>
                <th class="num">Motos</th>
                <th>Type</th>
              </tr>
            </thead>
            <tbody>
              @for (s of historiqueLocal; track s.portCode) {
                <tr>
                  <td>{{ s.portCode }}</td>
                  <td class="num">{{ s.nbrePassagers | number }}</td>
                  <td class="num">{{ s.nbreVehicules | number }}</td>
                  <td class="num">{{ s.nbreMotos | number }}</td>
                  <td>{{ s.typePassager }}</td>
                </tr>
              }
              @empty {
                <tr><td colspan="5" style="text-align:center;color:#aaa;padding:20px;">Aucune saisie pour cette session</td></tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .page-wrap { display: flex; flex-direction: column; height: 100%; }
    .page-content { flex: 1; padding: 24px; overflow-y: auto; background: #f5f7fa; }
    .form-card, .recent-card {
      background: white; border-radius: 10px; border: 1px solid #e8ecf0;
      padding: 20px 24px; margin-bottom: 20px;
    }
    .form-title { font-size: 14px; font-weight: 600; color: #1a1a2e; margin-bottom: 18px; }
    .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 14px; margin-bottom: 20px; }
    .form-group { display: flex; flex-direction: column; gap: 5px; }
    label { font-size: 12px; color: #666; font-weight: 500; }
    input[type=text], input[type=date], input[type=number] {
      padding: 8px 10px; border: 1px solid #ddd; border-radius: 8px;
      font-size: 13px; outline: none;
    }
    input:focus { border-color: #185FA5; }
    .paste-section { margin-bottom: 18px; }
    .paste-section label { display: block; font-size: 12px; color: #666; margin-bottom: 6px; font-weight: 500; }
    textarea { width: 100%; border: 1px solid #ddd; border-radius: 8px; font-size: 12px; padding: 10px; font-family: monospace; resize: vertical; outline: none; box-sizing: border-box; }
    .form-actions { display: flex; gap: 10px; }
    .btn-primary { padding: 9px 20px; background: #185FA5; color: white; border: none; border-radius: 8px; font-size: 13px; cursor: pointer; font-weight: 500; }
    .btn-primary:hover { background: #0C447C; }
    .btn-secondary { padding: 7px 14px; background: #f0f4f8; color: #333; border: 1px solid #ddd; border-radius: 8px; font-size: 12px; cursor: pointer; margin-top: 8px; }
    .btn-reset { padding: 9px 16px; background: transparent; color: #888; border: 1px solid #ddd; border-radius: 8px; font-size: 13px; cursor: pointer; }
    .success-msg { margin-top: 12px; padding: 10px 14px; background: #eafaf1; color: #27ae60; border-radius: 8px; font-size: 13px; }
    .data-table { width: 100%; border-collapse: collapse; font-size: 13px; }
    .data-table th { background: #f8f9fa; padding: 9px 12px; text-align: left; font-size: 12px; font-weight: 600; color: #555; border-bottom: 1px solid #e8ecf0; }
    .data-table td { padding: 9px 12px; border-bottom: 1px solid #f5f5f5; }
    .num { text-align: right; }
  `]
})
export class SaisiePassagersComponent {
  constructor(
    private statistiqueService: StatistiqueService,
    private authService: AuthService
  ) {
    // Initialize with user's port code
    this.reinitialiser();
  }
  saisie: PassagerVehiculeRequest = {
    portCode: '',
    nbrePassagers: 0,
    nbreVehicules: 0,
    nbreMotos: 0,
    typePassager: 'CROISIERE'
  };
  pasteData = '';
  successMsg = '';
  historiqueLocal: any[] = [];

  onPaste(event: ClipboardEvent) {
    const text = event.clipboardData?.getData('text') ?? '';
    this.pasteData = text;
  }

  parserPaste() {
    const lignes = this.pasteData.trim().split('\n');
    lignes.forEach(ligne => {
      const cols = ligne.split('\t');
      if (cols.length >= 5) {
        this.historiqueLocal.push({
          portCode: cols[0]?.trim(),
          nbrePassagers: parseInt(cols[1]) || 0,
          nbreVehicules: parseInt(cols[2]) || 0,
          nbreMotos: parseInt(cols[3]) || 0,
          typePassager: cols[4]?.trim() || 'CROISIERE',
        });
      }
    });
    this.pasteData = '';
    this.successMsg = `${lignes.length} ligne(s) importée(s) depuis le collage.`;
    setTimeout(() => this.successMsg = '', 4000);
  }

  soumettre() {
    if (!this.saisie.portCode) return;
    
    // Set portCode from current user if not provided
    if (!this.saisie.portCode && this.authService.portCode()) {
      this.saisie.portCode = this.authService.portCode()!;
    }
    
    this.statistiqueService.saisirPassagers(this.saisie).subscribe({
      next: () => {
        this.historiqueLocal.unshift({ ...this.saisie });
        this.successMsg = 'Saisie enregistrée avec succès.';
        setTimeout(() => this.successMsg = '', 4000);
        this.reinitialiser();
      },
      error: (err: any) => {
        this.successMsg = 'Erreur lors de la saisie: ' + (err.error?.message || 'Erreur inconnue');
        setTimeout(() => this.successMsg = '', 4000);
      }
    });
  }

  reinitialiser() {
    this.saisie = {
      portCode: this.authService.portCode() || '',
      nbrePassagers: 0,
      nbreVehicules: 0,
      nbreMotos: 0,
      typePassager: 'CROISIERE'
    };
  }
}
