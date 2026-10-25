import { Component, inject, signal } from '@angular/core';
import { Location, DatePipe } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { EventService } from '../core/event.service';
import { MeService } from '../core/me.service';
import { Attendee, EventItem } from '../core/models';

@Component({
  selector: 'app-event-detail',
  templateUrl: './event-detail.html',
  imports: [DatePipe, RouterLink],
})
export class EventDetail {
  private route = inject(ActivatedRoute);
  private eventService = inject(EventService);
  private meService = inject(MeService);
  private auth = inject(AuthService);
  private router = inject(Router);
  private location = inject(Location);

  event = signal<EventItem | null>(null);
  attendees = signal<Attendee[] | null>(null);
  error = signal('');
  message = signal('');
  loading = signal(true);
  busy = signal(false);
  booked = signal(false);

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.eventService.get(id).subscribe({
      next: (e) => {
        this.event.set(e);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Evento non trovato');
        this.loading.set(false);
      },
    });
    if (this.auth.role() === 'USER') {
      this.meService.mySignups().subscribe({
        next: (signups) => this.booked.set(signups.some((signup) => signup.eventId === id)),
      });
    }
    // gli host vedono anche l'elenco dei prenotati quando hanno creato l'evento
    if (this.auth.role() === 'HOST' && this.auth.accountId() !== null) {
      this.eventService.attendees(id).subscribe({
        next: (a) => this.attendees.set(a),
        error: () => this.attendees.set(null),
      });
    }
  }

  isOwner(): boolean {
    const e = this.event();
    const r = this.auth.role();
    if (r === 'ADMIN') return !!e;
    return !!e && r === 'HOST' && this.auth.accountId() === e.hostAccountId;
  }

  signup() {
    const e = this.event();
    if (!e) return;
    this.busy.set(true);
    this.error.set('');
    this.eventService.signup(e.id).subscribe({
      next: () => {
        this.busy.set(false);
        this.booked.set(true);
        this.message.set('Prenotazione confermata!');
        this.eventService.get(e.id).subscribe((fresh) => this.event.set(fresh));
      },
      error: (err) => {
        this.busy.set(false);
        const detail = typeof err.error === 'string' ? err.error : err.error?.message;
        this.error.set(
          detail === 'Sei già prenotato a questo evento'
            ? 'Hai già prenotato un posto per questo evento.'
            : detail || 'Non è stato possibile completare la prenotazione. Riprova.'
        );
      },
    });
  }

  cancelSignup() {
    const e = this.event();
    if (!e) return;
    this.busy.set(true);
    this.error.set('');
    this.eventService.cancelSignup(e.id).subscribe({
      next: () => {
        this.busy.set(false);
        this.booked.set(false);
        this.message.set('Prenotazione annullata');
        this.eventService.get(e.id).subscribe((fresh) => this.event.set(fresh));
      },
      error: () => {
        this.busy.set(false);
        this.error.set('Non è stato possibile annullare la prenotazione. Riprova.');
      },
    });
  }

  deleteEvent() {
    const e = this.event();
    if (!e || !confirm('Eliminare definitivamente questo evento?')) return;
    this.eventService.delete(e.id).subscribe(() => this.router.navigate(['/']));
  }

  back() {
    this.location.back();
  }
}
