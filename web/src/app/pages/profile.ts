import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { GameService } from '../core/game.service';
import { EventService } from '../core/event.service';
import { MeService } from '../core/me.service';
import { Attendee, EventItem, Game, HostMe, SignupItem, UserMe } from '../core/models';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.html',
  imports: [FormsModule, RouterLink, DatePipe],
})
export class Profile {
  private meService = inject(MeService);
  private gameService = inject(GameService);
  private eventService = inject(EventService);

  user = signal<UserMe | null>(null);
  host = signal<HostMe | null>(null);
  games = signal<Game[]>([]);
  signups = signal<SignupItem[]>([]);
  createdEvents = signal<EventItem[]>([]);
  attendeesByEvent = signal<Record<number, Attendee[]>>({});
  expandedAttendeeEvents = signal<Set<number>>(new Set());
  loadingAttendeeEvents = signal<Set<number>>(new Set());
  attendeeErrors = signal<Record<number, string>>({});
  bookingsError = signal('');
  cancelingSignupId = signal<number | null>(null);
  createdEventsError = signal('');
  selectedGames = signal<Set<number>>(new Set());
  message = signal('');
  error = signal('');

  // campi host modificabili
  firstName = '';
  lastName = '';
  birthDate = '';
  storeName = '';
  cityHost = '';
  address = '';
  taxCode = '';
  phone = '';

  // campi utente
  username = '';
  firstNameUser = '';
  lastNameUser = '';
  cityUser = '';

  ngOnInit() {
    this.meService.me().subscribe({
      next: (me) => {
        if ('favoriteGames' in me) {
          const u = me as UserMe;
          this.user.set(u);
          this.username = u.username;
          this.firstNameUser = u.firstName ?? '';
          this.lastNameUser = u.lastName ?? '';
          this.cityUser = u.city ?? '';
          this.selectedGames.set(new Set(u.favoriteGames.map((g) => g.id)));
          this.meService.mySignups().subscribe({
            next: (s) => this.signups.set(s),
            error: () => this.bookingsError.set('Non è stato possibile caricare le prenotazioni.'),
          });
        } else {
          const h = me as HostMe;
          this.host.set(h);
          this.firstName = h.firstName;
          this.lastName = h.lastName;
          this.birthDate = h.birthDate;
          this.storeName = h.storeName;
          this.cityHost = h.city;
          this.address = h.address;
          this.taxCode = h.taxCode;
          this.phone = h.phone;
          this.meService.myEvents().subscribe({
            next: (events) => this.createdEvents.set(events),
            error: () => this.createdEventsError.set('Non è stato possibile caricare gli eventi creati.'),
          });
        }
      },
      error: () => this.error.set('Impossibile caricare il profilo'),
    });

    this.gameService.list().subscribe((g) => this.games.set(g));
  }

  toggleGame(id: number) {
    const next = new Set(this.selectedGames());
    next.has(id) ? next.delete(id) : next.add(id);
    this.selectedGames.set(next);
  }

  cancelSignup(eventId: number) {
    if (this.cancelingSignupId() !== null) return;
    this.bookingsError.set('');
    this.cancelingSignupId.set(eventId);
    this.eventService.cancelSignup(eventId).subscribe({
      next: () => {
        this.signups.update((signups) => signups.filter((signup) => signup.eventId !== eventId));
        this.cancelingSignupId.set(null);
      },
      error: () => {
        this.bookingsError.set('Non è stato possibile annullare la prenotazione. Riprova.');
        this.cancelingSignupId.set(null);
      },
    });
  }

  toggleAttendees(eventId: number) {
    const expanded = new Set(this.expandedAttendeeEvents());
    if (expanded.has(eventId)) {
      expanded.delete(eventId);
      this.expandedAttendeeEvents.set(expanded);
      return;
    }

    expanded.add(eventId);
    this.expandedAttendeeEvents.set(expanded);
    if (this.attendeesByEvent()[eventId] || this.loadingAttendeeEvents().has(eventId)) return;

    const loading = new Set(this.loadingAttendeeEvents());
    loading.add(eventId);
    this.loadingAttendeeEvents.set(loading);
    const errors = { ...this.attendeeErrors() };
    delete errors[eventId];
    this.attendeeErrors.set(errors);

    this.eventService.attendees(eventId).subscribe({
      next: (attendees) => this.attendeesByEvent.update((current) => ({ ...current, [eventId]: attendees })),
      error: () => {
        this.attendeeErrors.update((current) => ({
          ...current,
          [eventId]: 'Non è stato possibile caricare gli iscritti. Riprova.',
        }));
        this.finishAttendeesLoad(eventId);
      },
      complete: () => this.finishAttendeesLoad(eventId),
    });
  }

  private finishAttendeesLoad(eventId: number) {
    const loading = new Set(this.loadingAttendeeEvents());
    loading.delete(eventId);
    this.loadingAttendeeEvents.set(loading);
  }

  saveUser() {
    if (!this.user()) return;
    this.error.set('');
    this.meService
      .updateUser({
        username: this.username.trim(),
        firstName: this.firstNameUser.trim(),
        lastName: this.lastNameUser.trim(),
        city: this.cityUser.trim(),
        favoriteGameIds: [...this.selectedGames()],
      })
      .subscribe({
        next: (u) => {
          this.user.set(u);
          this.message.set('Profilo salvato');
          this.clearMsg();
        },
        error: (err: HttpErrorResponse) =>
          this.error.set(typeof err.error === 'string' ? err.error : 'Salvataggio non riuscito'),
      });
  }

  saveHost() {
    if (!this.host()) return;
    this.error.set('');
    this.meService
      .updateHost({
        firstName: this.firstName.trim(),
        lastName: this.lastName.trim(),
        birthDate: this.birthDate,
        storeName: this.storeName.trim(),
        city: this.cityHost.trim(),
        address: this.address.trim(),
        taxCode: this.taxCode.trim(),
        phone: this.phone.trim(),
      })
      .subscribe({
        next: (h) => {
          this.host.set(h);
          this.message.set('Profilo salvato');
          this.clearMsg();
        },
        error: () => this.error.set('Salvataggio non riuscito'),
      });
  }

  uploadPhoto(event: Event) {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;
    const file = input.files[0];
    this.error.set('');
    this.message.set('');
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
    this.meService.uploadPhoto(file).subscribe({
      next: (res) => {
        const u = this.user();
        if (u) this.user.set({ ...u, photoPath: res.photoPath });
        this.message.set('Foto profilo aggiornata');
        this.clearMsg();
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(typeof err.error === 'string' ? err.error : err.error?.message ?? 'Upload foto non riuscito');
        input.value = '';
      },
      complete: () => (input.value = ''),
    });
  }

  photoUrl(): string | null {
    const path = this.user()?.photoPath;
    return path ? '/api/photos/' + path : null;
  }

  private clearMsg() {
    setTimeout(() => this.message.set(''), 2500);
  }
}
