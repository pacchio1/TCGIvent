import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, from } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { Attendee, EventItem } from './models';

export interface EventPayload {
  title: string;
  description?: string;
  dateTime: string;
  city: string;
  address: string;
  price: number;
  maxParticipants: number;
  gameId?: number | null;
}

@Injectable({ providedIn: 'root' })
export class EventService {
  private http = inject(HttpClient);
  private base = '/api/events';

  list(city?: string | null, gameId?: number | null): Observable<EventItem[]> {
    const params: Record<string, string> = {};
    if (city) params['city'] = city;
    if (gameId) params['gameId'] = String(gameId);
    return this.http.get<EventItem[]>(this.base, { params });
  }

  get(id: number): Observable<EventItem> {
    return this.http.get<EventItem>(`${this.base}/${id}`);
  }

  create(payload: EventPayload): Observable<EventItem> {
    return this.http.post<EventItem>(this.base, payload);
  }

  update(id: number, payload: EventPayload): Observable<EventItem> {
    return this.http.put<EventItem>(`${this.base}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  uploadPhoto(id: number, file: File): Observable<EventItem> {
    return from(file.arrayBuffer()).pipe(
      switchMap((buf) => {
        const bytes = new Uint8Array(buf);
        let binary = '';
        for (let i = 0; i < bytes.length; i++) binary += String.fromCharCode(bytes[i]);
        const b64 = btoa(binary);
        return this.http.post<EventItem>(`${this.base}/${id}/photo`, {
          data: b64,
          contentType: file.type || 'image/jpeg',
        });
      })
    );
  }

  signup(id: number): Observable<void> {
    return this.http.post<void>(`${this.base}/${id}/signup`, {});
  }

  cancelSignup(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}/signup`);
  }

  attendees(id: number): Observable<Attendee[]> {
    return this.http.get<Attendee[]>(`${this.base}/${id}/attendees`);
  }
}
