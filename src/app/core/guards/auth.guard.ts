// ============================================================
// auth.guard.ts — Guards de navigation STATISTIKA
// ============================================================
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

// ── Guard : utilisateur connecté ────────────────────────────
export const authGuard: CanActivateFn = (route, state) => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  if (auth.isLoggedIn()) return true;

  // Sauvegarder l'URL demandée pour rediriger après login
  router.navigate(['/login'], {
    queryParams: { returnUrl: state.url }
  });
  return false;
};

// ── Guard : rôle ADMIN_DED uniquement ───────────────────────
export const adminGuard: CanActivateFn = () => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  if (auth.isAdmin()) return true;

  // Agent port → rediriger vers dashboard sans message d'erreur
  return router.createUrlTree(['/dashboard']);
};

// ── Guard : rediriger si déjà connecté (page login) ─────────
export const guestGuard: CanActivateFn = () => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  // Vérifier si l'utilisateur est connecté ET que le token est valide
  if (auth.isLoggedIn() && !auth.isTokenExpired()) {
    return router.createUrlTree(['/dashboard']);
  }

  // Si le token est expiré, nettoyer la session
  if (auth.isLoggedIn() && auth.isTokenExpired()) {
    auth.logout();
  }

  return true;
};
