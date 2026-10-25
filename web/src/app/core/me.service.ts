import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, from } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { EventItem, Game, HostMe, Me, SignupItem, UserMe } from './models';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class MeService {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  isUser(): boolean {
    return this.auth.role() === 'USER';
  }

  me(): Observable<Me> {
    return this.http.get<Me>('/api/me');
  }

  updateUser(payload: {
    username: string;
    firstName: string;
    lastName: string;
    city?: string;
    favoriteGameIds?: number[];
  }): Observable<UserMe> {
    return this.http.put<UserMe>('/api/me/user', payload);
  }

  updateHost(payload: {
    firstName: string;
    lastName: string;
    birthDate: string;
    storeName: string;
    city: string;
    address: string;
    taxCode: string;
    phone: string;
  }): Observable<HostMe> {
    return this.http.put<HostMe>('/api/me/host', payload);
  }

  uploadPhoto(file: File): Observable<{ photoPath: string }> {
    return from(file.arrayBuffer()).pipe(
      switchMap((buf) => {
        const bytes = new Uint8Array(buf);
        let binary = '';
        for (let i = 0; i < bytes.length; i++) binary += String.fromCharCode(bytes[i]);
        const b64 = btoa(binary);
        return this.http.post<{ photoPath: string }>('/api/me/photo', {
          data: b64,
          contentType: file.type || 'image/jpeg',
        });
      })
    );
  }

  setFavorites(gameIds: number[]): Observable<Game[]> {
    return this.http.put<Game[]>('/api/me/favorites', { gameIds });
  }

  mySignups(): Observable<SignupItem[]> {
    return this.http.get<SignupItem[]>('/api/me/signups');
  }

  myEvents(): Observable<EventItem[]> {
    return this.http.get<EventItem[]>('/api/me/host/events');
  }
}
