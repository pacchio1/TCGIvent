import { Component, HostListener, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';

import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { GameService } from '../core/game.service';
import { EventService, EventPayload } from '../core/event.service';
import { Game } from '../core/models';

interface CalendarCell {
  day: number;
  value: string;
}

@Component({
  selector: 'app-event-form',
  templateUrl: './event-form.html',
  imports: [FormsModule],
})
export class EventForm {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private eventService = inject(EventService);
  private gameService = inject(GameService);

  editingId = signal<number | null>(null);
  games = signal<Game[]>([]);
  error = signal('');
  loading = signal(false);
  photoFile = signal<File | null>(null);
  existingPhotoPath = signal<string | null>(null);
  photoPreviewUrl = signal<string | null>(null);
  datePickerOpen = signal(false);
  gamePickerOpen = signal(false);
  calendarMonth = signal(new Date());
  showPtcgBanner = signal(false);

  readonly ptcgLoginUrl =
    'https://access.pokemon.com/login?login_challenge=aGzSzPi6tQAqzpbPKN9HS5z0JhzKOZwu6X-QAHsNLvRLcGKeMDD9iRvmYosC2z-9IE6AOczmUhHEKT99pbfN0gptyTEVf6O-kyZLd7L6e9Og3J_UEWUXmK0XnikTJCDoUIooguHqNDuQw3yqof7OgL9WQet-LkV7AH5P1WJwHsbch-WKgzPYB0hZIuDBdOMcfW-LL-f8KrKujq5mYqzUfFhSFEUu7jqdbV-5F16rmUWtynufmoVX15XxtsfijhRWm2j-JiqdNstTEVKBn_KlzE4fZWkTwePGKP3J2KTtePY_I0zNqdFE8OVmJICPtRUGN84FUSJgsrKyW--YkPryeANXqiyki4-pPuisGH8-Y_VDgfYZkbpBBgEapmJKMVDGjy2HMGOgW_6fbl8NaT74a2Pvo8pF3GJqKev4P7ETxxqbUWVEm8BiT-Uco123sx4jgxyMGJBZ34GLcKJWTgJH_MEJe4-XFWPRFFpuxYEbFrwCWogpH5iGapRJEKpaq5GhnsCcwRaXPNq_DKjvDOEoZ8LvXq8k7zdC3VjxOpTGshgR83X_RDS8WBGEZVdJDEknRj4BCzQ8nDtW3FZR-3j_kSRR0z8pCyiWwtLhygOiBu_ZINy72-uPrws8KlAgP152rKKlF5DWRVcRr-O6Cu8rP3w_VD7Rhbqx_uru_F9TxdOtE48HB0Ya3byXckPQQcomaERJ5jdiY0eFL6KPgFwxQvm6Grs8t02HSMpm74O4E3rvh7pG5PeAymMXxGVdqgpDH5HYmETpcX6meXylJpP_ljMmHoD9wl9S9lln09jokGVsGsuTJugS4YzuEVSeikS_qcGQSGvG6YDzr77TKnjO4rj8aX9Wc6xxDb8lEUxOIOd7_hbRG4O-Hil4FCuHgISVkA5XaaxAw2V5M4Ozp1_lO1IssQX_7eWh0xAQlFUlSdHdqFcdaq77tAH7wu41nK7gi3SNHITR4zYdPgKbABbnygmMCaPOQy8Ws9gmNhatqY6gSNc8KxPP75sPNt76Ddy1544xfgcpEEonsPl7yPyWYCtSkvWYKEgQT0lnOSjfCekS3Vw6UUTgcFH8HmrMNk6cuNlAuQBzdqv2uATmCBw8LpxKj37Uk0DGSuQ-cQUqNcKwO425Vl0gZkdMII7bgpcyQISfi3S6bR39KvcIqR0--jZW0ZogtVKzIe_3Cf0UhRjjBs2tOnpLlmmhjXoJLh34-yly6JS_GaPqagDhaZcR8ha3bMIke_0lF6z39IvjiYRMsXVWpE_6MtzdrFzDs3NxqN1nBLT4BlUCPFcPU61oEbjWp7TfMe0f531HY_KdMp8Zgm2Wl0Whjz-8SNcUoFEfu9Hw8i-rK36gKTtIngWi5nrtbfP8qpB1DaMIw3Rq6fffuh_mnhOV2WfMXzM%3D';

  title = '';
  description = '';
  dateValue = '';
  timeValue = '';
  readonly minDate = this.toLocalDateInput(new Date());
  city = '';
  address = '';
  price: number | null = null;
  maxParticipants: number | null = 16;
  gameId: number | null = null;

  constructor() {
    this.gameService.list().subscribe({
      next: (g) => this.games.set(g),
      error: (err: HttpErrorResponse) => {
        if (err.status === 0 || err.status === 502 || err.status === 503) {
          this.error.set('Server non raggiungibile. Verifica che il backend sia avviato e riprova.');
        }
      },
    });
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.editingId.set(id);
      this.eventService.get(id).subscribe((e) => {
        this.title = e.title;
        this.description = e.description ?? '';
        // Il backend riceve il formato locale "yyyy-MM-ddTHH:mm".
        this.dateValue = e.dateTime.substring(0, 10);
        this.timeValue = e.dateTime.substring(11, 16);
        this.calendarMonth.set(this.parseLocalDate(this.dateValue));
        this.city = e.city;
        this.address = e.address;
        this.price = e.price;
        this.maxParticipants = e.maxParticipants;
        this.gameId = e.gameId ?? null;
        this.existingPhotoPath.set(e.photoPath ?? null);
      });
    }
  }

  onPhoto(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.error.set('');
    if (!file) return;
    if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
      this.error.set('Formato immagine non supportato (jpeg/png/webp)');
      input.value = '';
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      this.error.set('Immagine troppo grande (max 5 MB)');
      input.value = '';
      return;
    }
    this.photoFile.set(file);
    this.photoPreviewUrl.set(URL.createObjectURL(file));
  }

  toggleDatePicker() {
    if (!this.datePickerOpen()) {
      this.calendarMonth.set(this.dateValue ? this.parseLocalDate(this.dateValue) : new Date());
    }
    this.datePickerOpen.update((open) => !open);
  }

  calendarCells(): (CalendarCell | null)[] {
    const month = this.calendarMonth();
    const firstDay = new Date(month.getFullYear(), month.getMonth(), 1);
    const leadingBlanks = (firstDay.getDay() + 6) % 7;
    const dayCount = new Date(month.getFullYear(), month.getMonth() + 1, 0).getDate();
    return [
      ...Array<null>(leadingBlanks).fill(null),
      ...Array.from({ length: dayCount }, (_, i) => ({
        day: i + 1,
        value: this.toLocalDateInput(new Date(month.getFullYear(), month.getMonth(), i + 1)),
      })),
    ];
  }

  monthLabel(): string {
    return new Intl.DateTimeFormat('it-IT', { month: 'long', year: 'numeric' }).format(this.calendarMonth());
  }

  formattedDate(): string {
    if (!this.dateValue) return '';
    return new Intl.DateTimeFormat('it-IT', {
      weekday: 'long',
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    }).format(this.parseLocalDate(this.dateValue));
  }

  previousMonth() {
    this.calendarMonth.update((month) => new Date(month.getFullYear(), month.getMonth() - 1, 1));
  }

  nextMonth() {
    this.calendarMonth.update((month) => new Date(month.getFullYear(), month.getMonth() + 1, 1));
  }

  isDateDisabled(value: string): boolean {
    return value < this.minDate;
  }

  selectDate(value: string) {
    if (this.isDateDisabled(value)) return;
    this.dateValue = value;
    this.datePickerOpen.set(false);
  }

  selectedGameName(): string {
    return this.games().find((game) => game.id === this.gameId)?.name ?? 'Seleziona un gioco';
  }

  chooseGame(id: number | null) {
    this.gameId = id;
    this.gamePickerOpen.set(false);
  }

  @HostListener('document:click', ['$event'])
  closePickersOutside(event: MouseEvent) {
    const target = event.target;
    if (target instanceof Element && !target.closest('[data-picker-root]')) {
      this.datePickerOpen.set(false);
      this.gamePickerOpen.set(false);
    }
  }

  @HostListener('document:keydown.escape')
  closePickersOnEscape() {
    this.datePickerOpen.set(false);
    this.gamePickerOpen.set(false);
  }

  submit() {
    this.error.set('');
    if (!this.title || !this.dateValue || !this.timeValue || !this.city || !this.address) {
      this.error.set('Compila i campi obbligatori, inclusi data e ora.');
      return;
    }
    if (!/^([01]\d|2[0-3]):[0-5]\d$/.test(this.timeValue)) {
      this.error.set('Inserisci un orario valido nel formato 24 ore, per esempio 19:30.');
      return;
    }
    const dateTime = `${this.dateValue}T${this.timeValue}`;
    if (new Date(dateTime).getTime() < Date.now()) {
      this.error.set('La data e l’ora dell’evento devono essere future.');
      return;
    }
    const payload: EventPayload = {
      title: this.title.trim(),
      description: this.description.trim() || undefined,
      dateTime,
      city: this.city.trim(),
      address: this.address.trim(),
      price: Number(this.price ?? 0),
      maxParticipants: Number(this.maxParticipants ?? 1),
      gameId: this.gameId,
    };
    this.loading.set(true);
    const save$ = this.editingId()
      ? this.eventService.update(this.editingId()!, payload)
      : this.eventService.create(payload);
    save$.subscribe({
      next: (created) => {
        // Se il caricamento copertina fallisce, il form può riprovare senza creare un duplicato.
        this.editingId.set(created.id);
        const file = this.photoFile();
        if (file) {
          this.eventService.uploadPhoto(created.id, file).subscribe({
            next: (updated) => this.router.navigate(['/events', updated.id]),
            error: (err: HttpErrorResponse) => {
              this.loading.set(false);
              this.error.set(
                err.status === 0 || err.status === 502 || err.status === 503
                  ? 'Server non raggiungibile. Verifica che il backend sia avviato e riprova.'
                  : typeof err.error === 'string'
                  ? err.error
                  : err.error?.message ?? 'Evento salvato, ma caricamento della copertina non riuscito. Riprova.'
              );
            },
          });
        } else {
          this.router.navigate(['/events', created.id]);
        }
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(
          err.status === 0 || err.status === 502 || err.status === 503
            ? 'Server non raggiungibile. Verifica che il backend sia avviato e riprova.'
            : typeof err.error === 'string'
            ? err.error
            : err.error?.message ?? 'Errore durante il salvataggio'
        );
      },
    });
  }

  private toLocalDateInput(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private parseLocalDate(value: string): Date {
    const [year, month, day] = value.split('-').map(Number);
    return new Date(year, month - 1, day, 12);
  }
}
