// ============================================================
// auth.service.ts — Service d'authentification STATISTIKA
// ============================================================
import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap, catchError, throwError } from 'rxjs';
import { User, AuthResponse, RefreshRequest, ApiResponse, CompteInfo } from '../models/user.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {

  // ── Signals réactifs ────────────────────────────────────────
  currentUser   = signal<User | null>(null);
  isLoading     = signal<boolean>(false);
  loginError    = signal<string>('');

  // ── Computed ────────────────────────────────────────────────
  isLoggedIn  = computed(() => !!this.currentUser());
  isAdmin     = computed(() => this.currentUser()?.role === 'ADMIN_DED' || this.currentUser()?.role === 'SUPER_ADMIN');
  portCode    = computed(() => this.currentUser()?.portCode ?? null);
  portNom     = computed(() => this.currentUser()?.portNom ?? '');
  initiales   = computed(() => {
    const u = this.currentUser();
    if (!u) return '--';
    return (u.prenom[0] + u.nom[0]).toUpperCase();
  });

  // ── Clés localStorage ───────────────────────────────────────
  private readonly KEY_TOKEN   = 'stat_access_token';
  private readonly KEY_REFRESH = 'stat_refresh_token';
  private readonly KEY_USER    = 'stat_user';
  private readonly KEY_EXPIRY  = 'stat_expiry';

  constructor(private http: HttpClient, private router: Router) {
    this.restoreSession();
  }

  // ── Get Comptes ───────────────────────────────────────────────
  getComptes(): Observable<CompteInfo[]> {
    return this.http.get<CompteInfo[]>(`${environment.apiUrl}/auth/comptes`).pipe(
      catchError(err => {
        console.error('Erreur lors de la récupération des comptes:', err);
        return throwError(() => err);
      })
    );
  }

  // ── Login ────────────────────────────────────────────────────
  login(compteId: number, motDePasse: string): Observable<AuthResponse> {
    this.isLoading.set(true);
    this.loginError.set('');

    return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/login`, { compteId, motDePasse }).pipe(
      tap(res => {
        this.saveSession(res);
        this.isLoading.set(false);
      }),
      catchError(err => {
        this.isLoading.set(false);

        const status = err?.status;
        const serverMessage = err?.error?.error || err?.error?.message || '';

        let msg = 'Erreur de connexion. Vérifiez votre réseau puis réessayez.';
        if (status === 401) {
          msg = 'Identifiants incorrects, veuillez réessayer.';
        } else if (status === 403) {
          msg = 'Compte désactivé. Contactez l\'administrateur.';
        } else if (status === 500 || status === 0) {
          msg = 'Impossible de joindre le serveur. Réessayez plus tard.';
        } else if (serverMessage) {
          msg = serverMessage;
        }

        this.loginError.set(msg);
        return throwError(() => err);
      })
    );
  }

  // ── Logout ───────────────────────────────────────────────────
  logout(): void {
    const refreshToken = this.getRefreshToken();
    // Informer le backend (best effort)
    if (refreshToken) {
      this.http.post<ApiResponse>(`${environment.apiUrl}/auth/logout`, { refreshToken })
        .subscribe({ error: () => {} });
    }
    this.clearSession();
    this.router.navigate(['/login']);
  }

  // ── Refresh token ────────────────────────────────────────────
  refreshAccessToken(): Observable<AuthResponse> {
    const refreshToken = this.getRefreshToken();
    if (!refreshToken) {
      this.logout();
      return throwError(() => new Error('No refresh token'));
    }
    return this.http.post<AuthResponse>(
      `${environment.apiUrl}/auth/refresh`,
      { refreshToken } as RefreshRequest
    ).pipe(
      tap(res => this.saveSession(res)),
      catchError(err => {
        this.logout();
        return throwError(() => err);
      })
    );
  }

  // ── Getters tokens ───────────────────────────────────────────
  getAccessToken(): string | null {
    return localStorage.getItem(this.KEY_TOKEN);
  }

  getRefreshToken(): string | null {
    return localStorage.getItem(this.KEY_REFRESH);
  }

  isTokenExpired(): boolean {
    const expiry = localStorage.getItem(this.KEY_EXPIRY);
    if (!expiry) return true;
    return Date.now() > parseInt(expiry, 10);
  }

  // ── Vérification permission par port ────────────────────────
  canAccessPort(portCode: number | string | null): boolean {
    if (this.isAdmin()) return true;                   // DED/SUPER_ADMIN sees all ports
    const userPort = this.portCode();
    if (!userPort || portCode === null || portCode === undefined) return false;
    return userPort === portCode.toString();          // AGENT_PORT sees only its own port
  }

  // ── Session ─────────────────────────────────────────────────
  private saveSession(res: AuthResponse): void {
    const expiryMs = Date.now() + res.expiresIn * 1000;
    localStorage.setItem(this.KEY_TOKEN,   res.accessToken);
    localStorage.setItem(this.KEY_REFRESH, res.refreshToken);
    localStorage.setItem(this.KEY_USER,    JSON.stringify(res.utilisateur));
    localStorage.setItem(this.KEY_EXPIRY,  expiryMs.toString());
    this.currentUser.set(res.utilisateur);
  }

  private restoreSession(): void {
    const userStr = localStorage.getItem(this.KEY_USER);
    const token   = localStorage.getItem(this.KEY_TOKEN);
    if (userStr && token && !this.isTokenExpired()) {
      this.currentUser.set(JSON.parse(userStr));
    } else if (userStr && token) {
      // Token expiré → tenter refresh automatique
      this.refreshAccessToken().subscribe({
        error: () => this.clearSession()
      });
    }
  }

  private clearSession(): void {
    localStorage.removeItem(this.KEY_TOKEN);
    localStorage.removeItem(this.KEY_REFRESH);
    localStorage.removeItem(this.KEY_USER);
    localStorage.removeItem(this.KEY_EXPIRY);
    this.currentUser.set(null);
  }
}
