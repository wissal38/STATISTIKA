// ============================================================
// login.component.ts — Page de connexion STATISTIKA (Sécurisé)
// ============================================================
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { CompteInfo } from '../../core/models/user.model';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="login-bg">
      <div class="login-wrapper">

        <!-- Panneau gauche : branding -->
        <div class="login-left">
          <div class="brand">
            <div class="brand-anchor">⚓</div>
            <h1>STATISTIKA</h1>
            <p>Office de la Marine Marchande et des Ports</p>
          </div>
          <ul class="feature-list">
            <li>📦 Trafic marchandises — 7 ports</li>
            <li>🔲 Conteneurs & unités roulantes</li>
            <li>🚢 Statistiques navires</li>
            <li>👥 Passagers & croisiéristes</li>
          </ul>
        </div>

        <!-- Panneau droit : formulaire -->
        <div class="login-right">
          <div class="login-card">
            <div class="card-header">
              <div class="card-logo">⚓</div>
              <h2>Connexion</h2>
              <span class="card-subtitle">Accès réservé au personnel OMMP</span>
            </div>

            <form [formGroup]="loginForm" (ngSubmit)="onSubmit()" novalidate>

              <!-- Compte utilisateur -->
              <div class="form-field"
                [class.field-error]="compteIdCtrl.invalid && compteIdCtrl.touched">
                <label for="compteId">Compte utilisateur</label>
                <div class="input-wrap">
                  <span class="input-icon">👤</span>
                  <select
                    id="compteId"
                    formControlName="compteId"
                    class="compte-select"
                    [disabled]="authService.isLoading() || loadingComptes"
                  >
                    <option value="">-- Sélectionner un compte --</option>
                    <option *ngFor="let compte of comptes" [value]="compte.id">
                      {{ compte.portNom }} ({{ compte.nom }} {{ compte.prenom }})
                    </option>
                  </select>
                </div>
                <span class="field-hint" *ngIf="compteIdCtrl.invalid && compteIdCtrl.touched">
                  Veuillez sélectionner un compte.
                </span>
              </div>

              <!-- Mot de passe -->
              <div class="form-field"
                [class.field-error]="motDePasseCtrl.invalid && motDePasseCtrl.touched">
                <label for="password">Mot de passe</label>
                <div class="input-wrap">
                  <span class="input-icon">🔒</span>
                  <input
                    id="password"
                    [type]="showPassword ? 'text' : 'password'"
                    formControlName="motDePasse"
                    placeholder="••••••••"
                    autocomplete="current-password"
                    [disabled]="authService.isLoading() || bloqueTemporairement"
                  />
                  <button type="button" class="toggle-pwd"
                    (click)="showPassword = !showPassword"
                    [title]="showPassword ? 'Masquer' : 'Afficher'">
                    {{ showPassword ? '🙈' : '👁️' }}
                  </button>
                </div>
                <span class="field-hint" *ngIf="motDePasseCtrl.invalid && motDePasseCtrl.touched">
                  Minimum 6 caractères.
                </span>
              </div>

              <!-- Erreur serveur -->
              <div class="alert-error" *ngIf="authService.loginError()">
                <span>⚠️</span>
                {{ authService.loginError() }}
              </div>

              <!-- Message de blocage -->
              <div class="alert-warning" *ngIf="bloqueTemporairement">
                <span>🔒</span>
                Trop de tentatives incorrectes. Compte bloqué pour {{ tempsRestant() }} secondes.
              </div>

              <!-- Bouton submit -->
              <button type="submit" class="btn-submit"
                [disabled]="authService.isLoading() || loginForm.invalid || bloqueTemporairement">
                <span *ngIf="!authService.isLoading()">Se connecter</span>
                <span *ngIf="authService.isLoading()" class="spinner-wrap">
                  <span class="spinner"></span> Connexion en cours...
                </span>
              </button>

            </form>

            <div class="card-footer">
              OMMP — Système STATISTIKA v1.0
            </div>
          </div>
        </div>

      </div>
    </div>
  `,
  styles: [`
    .login-bg {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #0a2e5c 0%, #185FA5 100%);
      padding: 20px;
      font-family: 'Segoe UI', system-ui, sans-serif;
    }

    .login-wrapper {
      display: flex;
      width: 100%;
      max-width: 900px;
      background: #fff;
      border-radius: 16px;
      overflow: hidden;
      box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
    }

    .login-left {
      flex: 1;
      background: linear-gradient(135deg, #0a2e5c 0%, #185FA5 100%);
      padding: 40px;
      color: #fff;
      display: flex;
      flex-direction: column;
      justify-content: center;
    }

    .brand {
      margin-bottom: 40px;
    }

    .brand-anchor {
      font-size: 48px;
      margin-bottom: 16px;
    }

    .brand h1 {
      font-size: 28px;
      font-weight: 700;
      margin: 0 0 8px 0;
      letter-spacing: 1px;
    }

    .brand p {
      font-size: 14px;
      opacity: 0.9;
      margin: 0;
    }

    .feature-list {
      list-style: none;
      padding: 0;
      margin: 0;
    }

    .feature-list li {
      padding: 12px 0;
      font-size: 14px;
      opacity: 0.9;
      border-bottom: 1px solid rgba(255,255,255,0.1);
    }

    .feature-list li:last-child {
      border-bottom: none;
    }

    .login-right {
      flex: 1;
      padding: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .login-card {
      width: 100%;
      max-width: 380px;
    }

    .card-header {
      text-align: center;
      margin-bottom: 32px;
    }

    .card-logo {
      font-size: 40px;
      margin-bottom: 16px;
    }

    .card-header h2 {
      font-size: 24px;
      font-weight: 700;
      color: #0a2e5c;
      margin: 0 0 8px 0;
    }

    .card-subtitle {
      font-size: 13px;
      color: #666;
    }

    .form-field {
      margin-bottom: 20px;
    }

    .form-field label {
      display: block;
      font-size: 13px;
      font-weight: 600;
      color: #333;
      margin-bottom: 8px;
    }

    .input-wrap {
      position: relative;
      display: flex;
      align-items: center;
    }

    .input-icon {
      position: absolute;
      left: 12px;
      font-size: 16px;
      z-index: 1;
    }

    .input-wrap input,
    .input-wrap select {
      width: 100%;
      padding: 12px 12px 12px 40px;
      border: 1px solid #ddd;
      border-radius: 8px;
      font-size: 14px;
      transition: border-color 0.15s, box-shadow 0.15s;
    }

    .input-wrap input:focus,
    .input-wrap select:focus {
      outline: none;
      border-color: #185FA5;
      box-shadow: 0 0 0 3px rgba(24, 95, 165, 0.1);
    }

    .compte-select {
      cursor: pointer;
      background-color: #fff;
    }

    .toggle-pwd {
      position: absolute;
      right: 12px;
      background: none;
      border: none;
      cursor: pointer;
      font-size: 16px;
      padding: 4px;
      opacity: 0.6;
      transition: opacity 0.15s;
    }

    .toggle-pwd:hover {
      opacity: 1;
    }

    .field-error input,
    .field-error select {
      border-color: #dc3545;
    }

    .field-hint {
      display: block;
      font-size: 11px;
      color: #dc3545;
      margin-top: 4px;
    }

    .alert-error,
    .alert-warning {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 12px;
      border-radius: 8px;
      font-size: 13px;
      margin-bottom: 20px;
    }

    .alert-error {
      background: #fee;
      color: #c33;
      border: 1px solid #fcc;
    }

    .alert-warning {
      background: #fff3cd;
      color: #856404;
      border: 1px solid #ffc107;
    }

    .btn-submit {
      width: 100%;
      padding: 14px;
      background: #185FA5;
      color: #fff;
      border: none;
      border-radius: 8px;
      font-size: 15px;
      font-weight: 600;
      cursor: pointer;
      transition: background 0.15s, opacity 0.15s;
    }

    .btn-submit:hover:not(:disabled) {
      background: #0a2e5c;
    }

    .btn-submit:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }

    .spinner-wrap {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
    }

    .spinner {
      width: 14px;
      height: 14px;
      border: 2px solid rgba(255,255,255,0.3);
      border-top-color: #fff;
      border-radius: 50%;
      animation: spin 0.7s linear infinite;
      display: inline-block;
    }

    @keyframes spin { to { transform: rotate(360deg); } }

    .card-footer {
      text-align: center;
      font-size: 11px;
      color: #bbb;
      margin-top: 20px;
    }

    /* ── Responsive ── */
    @media (max-width: 680px) {
      .login-left  { display: none; }
      .login-right { width: 100%; }
      .login-wrapper { max-width: 420px; }
    }
  `]
})
export class LoginComponent implements OnInit {
  loginForm: FormGroup;
  comptes: CompteInfo[] = [];
  loadingComptes = false;
  showPassword = false;
  returnUrl = '/dashboard';

  // Sécurité : limitation des tentatives
  private readonly MAX_TENTATIVES = 5;
  private tentatives = 0;
  bloqueTemporairement = false;
  private tempsDeblocage = 0;

  constructor(
    public authService: AuthService,
    private fb: FormBuilder,
    private router: Router,
    private route: ActivatedRoute,
    private cdr: ChangeDetectorRef
  ) {
    this.loginForm = this.fb.group({
      compteId: ['', Validators.required],
      motDePasse: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    // Nettoyer les sessions expirées au chargement
    if (this.authService.isLoggedIn() && this.authService.isTokenExpired()) {
      this.authService.logout();
    }

    // Récupérer l'URL de retour si redirigé par authGuard
    this.returnUrl = this.route.snapshot.queryParams['returnUrl'] ?? '/dashboard';

    // Vérifier si le compte est bloqué
    this.verifierBlocage();

    // Charger les comptes depuis le backend
    this.chargerComptes();
  }

  chargerComptes(): void {
    this.loadingComptes = true;
    this.authService.getComptes().subscribe({
      next: (comptes) => {
        this.comptes = comptes;
        this.loadingComptes = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erreur lors du chargement des comptes:', err);
        this.loadingComptes = false;
        this.cdr.detectChanges();
      }
    });
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      return;
    }

    // Vérifier si le compte est bloqué
    if (this.bloqueTemporairement) {
      this.authService.loginError.set('Trop de tentatives. Réessayez dans ' + this.tempsRestant() + ' secondes.');
      return;
    }

    const formValue = this.loginForm.value;
    const compteId = Number(formValue.compteId);
    const motDePasse = String(formValue.motDePasse ?? '').trim();

    this.authService.login(compteId, motDePasse).subscribe({
      next: () => {
        this.tentatives = 0;
        this.bloqueTemporairement = false;
        this.router.navigateByUrl(this.returnUrl);
      },
      error: () => {
        this.tentatives++;

        if (this.tentatives >= this.MAX_TENTATIVES) {
          this.bloquerCompte();
        }
      }
    });
  }

  private bloquerCompte(): void {
    this.bloqueTemporairement = true;
    this.tempsDeblocage = Date.now() + (15 * 60 * 1000); // 15 minutes
    this.authService.loginError.set('Trop de tentatives incorrectes. Compte bloqué pour 15 minutes.');
    
    // Programmer le déblocage automatique
    setTimeout(() => {
      this.bloqueTemporairement = false;
      this.tentatives = 0;
    }, 15 * 60 * 1000);
  }

  private verifierBlocage(): void {
    if (this.bloqueTemporairement && Date.now() > this.tempsDeblocage) {
      this.bloqueTemporairement = false;
      this.tentatives = 0;
    }
  }

  private tempsRestant(): number {
    if (!this.bloqueTemporairement) return 0;
    const restant = Math.ceil((this.tempsDeblocage - Date.now()) / 1000);
    return Math.max(0, restant);
  }

  // Getters pour les contrôles du formulaire
  get compteIdCtrl() {
    return this.loginForm.get('compteId');
  }

  get motDePasseCtrl() {
    return this.loginForm.get('motDePasse');
  }
}
