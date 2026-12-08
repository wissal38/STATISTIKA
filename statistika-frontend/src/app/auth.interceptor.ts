import {
  HttpRequest,
  HttpHandlerFn,
  HttpEvent,
  HttpInterceptorFn,
  HttpErrorResponse
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';

console.log('🔧 AuthInterceptor module loaded');

export const authInterceptor: HttpInterceptorFn = (
  request: HttpRequest<unknown>,
  next: HttpHandlerFn
): Observable<HttpEvent<unknown>> => {
  const token = localStorage.getItem('stat_access_token');
  
  console.log('🔍 AuthInterceptor: Token exists?', !!token);
  console.log('🔍 AuthInterceptor: Request URL:', request.url);
  
  if (token) {
    request = request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    console.log('✅ AuthInterceptor: Added Authorization header');
  } else {
    console.log('⚠️ AuthInterceptor: No token found in localStorage');
  }

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      console.error('❌ AuthInterceptor: HTTP Error', error.status, error.url);
      if (error.status === 401 || error.status === 403) {
        console.error('❌ Authentication error:', error);
        // Token expired or invalid - could redirect to login
        localStorage.removeItem('stat_access_token');
      }
      return throwError(() => error);
    })
  );
};
