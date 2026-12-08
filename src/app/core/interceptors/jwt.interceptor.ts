// ============================================================
// jwt.interceptor.ts — Injection automatique du Bearer token
// ============================================================
import { HttpInterceptorFn, HttpRequest, HttpHandlerFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { Router } from '@angular/router';

let isRefreshing = false;

export const jwtInterceptor: HttpInterceptorFn = (
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
) => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  // Ne pas intercepter les routes publiques
  if (isPublicRoute(req.url)) {
    return next(req);
  }

  const token = auth.getAccessToken();
  const authReq = token ? addToken(req, token) : req;

  // Debug logging
  console.log('🔐 JWT Interceptor:', {
    url: req.url,
    hasToken: !!token,
    isPublicRoute: isPublicRoute(req.url),
    headerSet: !!token
  });

  return next(authReq).pipe(
    catchError((err: HttpErrorResponse) => {

      // 401 → essayer de rafraîchir le token
      if (err.status === 401 && !isRefreshing) {
        isRefreshing = true;
        return auth.refreshAccessToken().pipe(
          switchMap(res => {
            isRefreshing = false;
            return next(addToken(req, res.accessToken));
          }),
          catchError(refreshErr => {
            isRefreshing = false;
            router.navigate(['/login']);
            return throwError(() => refreshErr);
          })
        );
      }

      // 403 → accès refusé
      if (err.status === 403) {
        console.error('❌ 403 Forbidden:', {
          url: req.url,
          hadToken: !!token,
          response: err
        });
        router.navigate(['/dashboard']);
      }

      return throwError(() => err);
    })
  );
};

function addToken(req: HttpRequest<unknown>, token: string): HttpRequest<unknown> {
  return req.clone({
    setHeaders: { Authorization: `Bearer ${token}` }
  });
}

function isPublicRoute(url: string): boolean {
  const publicRoutes = ['/auth/login', '/auth/refresh', '/auth/logout'];
  return publicRoutes.some(r => url.includes(r));
}
