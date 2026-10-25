import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class GameService {
  private http = inject(HttpClient);

  list() {
    return this.http.get<{ id: number; name: string }[]>('/api/games');
  }
}
