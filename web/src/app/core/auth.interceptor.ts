import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const sessionReq = req.clone({ withCredentials: true });

  return next(sessionReq).pipe(
    catchError((err) => {
      const isAuthRoute = req.url.includes('/api/auth/');
      if ((err.status === 401 || err.status === 403) && !isAuthRoute) {
        auth.clearSession();
        router.navigate(['/login']);
      }
      return throwError(() => err);
    })
  );
};
