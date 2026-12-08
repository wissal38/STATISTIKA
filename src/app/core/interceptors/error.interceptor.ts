// ============================================================
// error.interceptor.ts — Gestion centralisée des erreurs HTTP
// ============================================================
import { HttpInterceptorFn, HttpRequest, HttpHandlerFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { NotificationService } from '../services/notification.service';
import { AuthService } from '../services/auth.service';

export const errorInterceptor: HttpInterceptorFn = (
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
) => {
  const notification = inject(NotificationService);
  const auth = inject(AuthService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const message = extractErrorMessage(error);

      if (req.url.includes('/auth/login')) {
        return throwError(() => error);
      }

      if (error.status === 401) {
        notification.notify('error', 'Session expirée. Veuillez vous reconnecter.');
        auth.logout();
      } else if (error.status === 403) {
        notification.notify('warning', 'Accès refusé. Vous n’avez pas les droits nécessaires.');
      } else if (error.status === 404) {
        notification.notify('warning', 'Ressource introuvable.');
      } else if (error.status >= 500 || error.status === 0) {
        notification.notify('error', 'Erreur serveur. Réessayez plus tard.');
      } else {
        notification.notify('error', message);
      }
      return throwError(() => error);
    })
  );
};

function extractErrorMessage(error: HttpErrorResponse): string {
  if (!error.error) {
    return 'Erreur inconnue.';
  }

  if (typeof error.error === 'string') {
    return error.error;
  }

  if (error.error.message) {
    return error.error.message;
  }

  if (error.error.error) {
    return error.error.error;
  }

  if (error.error.errors && Array.isArray(error.error.errors)) {
    return error.error.errors.map((item: any) => item.message || item).join(' ');
  }

  return 'Erreur HTTP ' + error.status;
}
