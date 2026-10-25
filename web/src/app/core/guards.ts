import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  if (auth.loggedIn() && auth.role()) return true;
  inject(Router).navigate(['/login']);
  return false;
};

export const hostGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const r = auth.role();
  if (auth.loggedIn() && (r === 'HOST' || r === 'ADMIN')) return true;
  inject(Router).navigate(['/login']);
  return false;
};

export const userGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  if (auth.loggedIn() && auth.role() === 'USER') return true;
  inject(Router).navigate(['/login']);
  return false;
};
