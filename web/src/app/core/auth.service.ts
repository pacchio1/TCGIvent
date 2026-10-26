import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, firstValueFrom, of, tap } from 'rxjs';
import { Role } from './models';

export interface AuthResponse {
  role: Role;
  accountId: number;
  expiresAt: number;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private roleSignal = signal<Role | null>(null);
  private accountIdSignal = signal<number | null>(null);
  private expiresAtSignal = signal<number | null>(null);

  constructor() {
    try {
      if (typeof localStorage !== 'undefined') localStorage.removeItem('tcgivent_token');
    } catch {
      // Storage may be disabled; the session uses an HttpOnly cookie regardless.
    }
  }

  readonly role = computed(() => this.roleSignal());
  readonly accountId = computed(() => this.accountIdSignal());

  registerUser(payload: {
    email: string;
    password: string;
    username: string;
    firstName: string;
    lastName: string;
    city?: string;
    favoriteGameIds?: number[];
  }): Observable<AuthResponse> {
    return this.http.post<AuthResponse>('/api/auth/register/user', payload)
      .pipe(tap((session) => this.setSession(session)));
  }

  registerHost(payload: {
    email: string;
    password: string;
    firstName: string;
    lastName: string;
    birthDate: string;
    storeName: string;
    city: string;
    address: string;
    taxCode: string;
    phone: string;
  }): Observable<AuthResponse> {
    return this.http.post<AuthResponse>('/api/auth/register/host', payload)
      .pipe(tap((session) => this.setSession(session)));
  }

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>('/api/auth/login', { email, password })
      .pipe(tap((session) => this.setSession(session)));
  }

  restoreSession(): Promise<void> {
    return firstValueFrom(this.http.get<AuthResponse>('/api/auth/session').pipe(
      tap((session) => this.setSession(session)),
      catchError(() => {
        this.clearSession();
        return of(null);
      }),
    )).then(() => undefined);
  }

  loggedIn(): boolean {
    const expiration = this.expiresAtSignal();
    return expiration !== null && expiration * 1000 > Date.now();
  }

  logout(): void {
    this.clearSession();
    this.http.post<void>('/api/auth/logout', {}).subscribe({ error: () => undefined });
  }

  clearSession(): void {
    this.roleSignal.set(null);
    this.accountIdSignal.set(null);
    this.expiresAtSignal.set(null);
  }

  private setSession(session: AuthResponse): void {
    this.roleSignal.set(session.role);
    this.accountIdSignal.set(session.accountId);
    this.expiresAtSignal.set(session.expiresAt);
  }
}
