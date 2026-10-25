import { DatePipe } from '@angular/common';
import { Component, computed, HostListener, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EventService } from '../core/event.service';
import { HttpClient } from '@angular/common/http';
import { GameService } from '../core/game.service';
import { EventItem, Game } from '../core/models';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.html',
  imports: [RouterLink, DatePipe],
})
export class Home {
  private eventService = inject(EventService);
  private gameService = inject(GameService);
  private http = inject(HttpClient);
  auth = inject(AuthService);

  events = signal<EventItem[]>([]);
  games = signal<Game[]>([]);
  loading = signal(true);
  error = signal('');

  cityFilter = signal('');
  newGameName = signal('');
  gameError = signal('');
  gameFilter = signal<number | null>(null);
  gameFilterOpen = signal(false);

  readonly filtered = computed(() => {
    const city = this.cityFilter().trim().toLowerCase();
    const game = this.gameFilter();
    const now = Date.now();
    return this.events().filter(
      (e) =>
        (!city || e.city.toLowerCase().includes(city)) &&
        (game === null || e.gameId === game) &&
        new Date(e.dateTime).getTime() >= now - 3 * 60 * 60 * 1000
    );
  });

  constructor() {
    this.reload();
    this.gameService.list().subscribe((g) => this.games.set(g));
  }

  reload() {
    this.loading.set(true);
    this.eventService.list().subscribe({
      next: (res) => {
        this.events.set(res);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Impossibile caricare gli eventi');
        this.loading.set(false);
      },
    });
  }

  isHost(): boolean {
    const r = this.auth.role();
    return r === 'HOST' || r === 'ADMIN';
  }

  isAdmin(): boolean {
    return this.auth.role() === 'ADMIN';
  }

  addGame() {
    const name = this.newGameName().trim();
    if (!name) return;
    this.gameError.set('');
    this.http.post<Game>('/api/games', { name }).subscribe({
      next: (g) => {
        this.games.update((gs) => [...gs, g].sort((a, b) => a.name.localeCompare(b.name)));
        this.newGameName.set('');
      },
      error: (e) => this.gameError.set(e?.error?.message || 'Errore'),
    });
  }

  selectedGameName(): string {
    return this.games().find((game) => game.id === this.gameFilter())?.name ?? 'Tutti i giochi';
  }

  selectGame(id: number | null) {
    this.gameFilter.set(id);
    this.gameFilterOpen.set(false);
  }

  @HostListener('document:click', ['$event'])
  closeGameFilterOutside(event: MouseEvent) {
    const target = event.target;
    if (target instanceof Element && !target.closest('[data-home-game-filter]')) {
      this.gameFilterOpen.set(false);
    }
  }

  @HostListener('document:keydown.escape')
  closeGameFilterOnEscape() {
    this.gameFilterOpen.set(false);
  }
}
