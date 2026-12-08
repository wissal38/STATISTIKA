import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

interface AccountOption {
  id: number;
  email: string;
  nom: string;
  prenom: string;
  portNom: string;
  role: string;
}

interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  utilisateur: {
    id: number;
    nom: string;
    prenom: string;
    email: string;
    role: string;
    portCode: string | null;
    portNom: string;
    actif: boolean;
  };
  expiresIn: number;
}

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="login-page">
      <div class="login-card">
        <div class="brand-block">
          <div class="brand-icon">⚓</div>
          <div>
            <h1>STATISTIKA</h1>
            <p>Office de la Marine Marchande et des Ports</p>
          </div>
        </div>

        <form [formGroup]="loginForm" (ngSubmit)="onSubmit()" class="login-form" novalidate>
          <div class="field-group">
            <label for="account">Compte utilisateur</label>
            <select id="account" formControlName="compteId" required>
              <option value="" disabled>Sélectionner un compte...</option>
              <option *ngFor="let compte of comptes" [value]="compte.id">
                {{ compte.portNom }} — {{ compte.nom }} {{ compte.prenom }} ({{ compte.role }})
              </option>
            </select>
          </div>

          <div class="field-group">
            <label for="password">Mot de passe</label>
            <input id="password" formControlName="motDePasse" type="password" placeholder="••••••••" />
          </div>

          <div class="error-message" *ngIf="errorMessage">
            {{ errorMessage }}
          </div>

          <button type="submit" [disabled]="loginForm.invalid || loading" class="submit-btn">
            <span *ngIf="!loading">Se connecter</span>
            <span *ngIf="loading">Connexion en cours...</span>
          </button>
        </form>
      </div>
    </section>
  `,
  styles: [
    `
    :host { display: block; min-height: 100vh; background: #f3f4f6; color: #111827; }
    .login-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 24px; }
    .login-card { width: 100%; max-width: 420px; background: #ffffff; border-radius: 24px; padding: 32px; box-shadow: 0 20px 80px rgba(15, 23, 42, 0.08); }
    .brand-block { display: flex; align-items: center; gap: 16px; margin-bottom: 28px; }
    .brand-icon { width: 48px; height: 48px; border-radius: 14px; display: grid; place-items: center; background: #1d4ed8; color: #ffffff; font-size: 1.4rem; }
    h1 { margin: 0; font-size: 1.75rem; color: #0f172a; }
    p { margin: 4px 0 0; color: #475569; font-size: 0.95rem; line-height: 1.6; }
    .login-form { display: grid; gap: 18px; }
    .field-group { display: grid; gap: 8px; }
    label { font-size: 0.85rem; font-weight: 700; color: #475569; }
    select,
    input { width: 100%; min-height: 48px; border-radius: 16px; border: 1px solid #cbd5e1; padding: 0 14px; font-size: 0.95rem; color: #0f172a; background: #f8fafc; }
    select:focus,
    input:focus { outline: none; border-color: #2563eb; box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15); background: #ffffff; }
    select option { color: #0f172a; }
    .submit-btn { width: 100%; min-height: 48px; border: none; border-radius: 16px; background: #2563eb; color: #ffffff; font-size: 1rem; font-weight: 700; cursor: pointer; transition: transform 0.15s ease, box-shadow 0.15s ease; }
    .submit-btn:hover:not(:disabled) { transform: translateY(-1px); box-shadow: 0 12px 24px rgba(37, 99, 235, 0.18); }
    .submit-btn:disabled { background: #93c5fd; cursor: not-allowed; }
    .error-message { padding: 12px 14px; border-radius: 14px; background: #fef2f2; color: #b91c1c; font-size: 0.92rem; }
    @media (max-width: 520px) {
      .login-card { padding: 24px; }
    }
    `
  ]
})
export class LoginComponent implements OnInit {
  loginForm: FormGroup;
  comptes: AccountOption[] = [];
  loading = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private router: Router
  ) {
    this.loginForm = this.fb.group({
      compteId: ['', Validators.required],
      motDePasse: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadComptes();
  }

  loadComptes(): void {
    this.http.get<AccountOption[]>('http://localhost:8080/api/auth/comptes').subscribe({
      next: (comptes) => this.comptes = comptes,
      error: () => {
        this.errorMessage = 'Impossible de charger la liste des comptes. Vérifiez le backend.';
      }
    });
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    const payload = {
      compteId: Number(this.loginForm.value.compteId),
      motDePasse: this.loginForm.value.motDePasse
    };

    this.http.post<AuthResponse>('http://localhost:8080/api/auth/login', payload).subscribe({
      next: (response) => {
        localStorage.setItem('stat_access_token', response.accessToken);
        localStorage.setItem('stat_user', JSON.stringify(response.utilisateur));
        this.loading = false;

        if (response.utilisateur.role === 'ADMIN_DED') {
          this.router.navigate(['/dashboard']);
        } else {
          this.router.navigate(['/dashboard']);
        }
      },
      error: (err) => {
        this.loading = false;
        const serverMessage = err?.error?.error || err?.error?.message || 'Identifiants incorrects, veuillez réessayer';
        this.errorMessage = serverMessage;
      }
    });
  }
}
