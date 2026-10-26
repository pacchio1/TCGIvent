import { Component, inject, signal } from '@angular/core';
import { Location, DatePipe } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { EventService } from '../core/event.service';
import { MeService } from '../core/me.service';
import { Attendee, EventItem, TournamentMatch } from '../core/models';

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
  tournament = signal<TournamentMatch[] | null>(null);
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
        this.loadTournament(id);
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

  loadTournament(id?: number) {
    const eid = id ?? this.event()?.id;
    if (!eid) return;
    this.eventService.tournament(eid).subscribe({
      // The API returns [] when no bracket exists. Keep that distinct from a
      // generated tournament so the page shows the generate action instead of
      // an empty bracket with a misleading Delete button.
      next: (t) => this.tournament.set(t.length ? t : null),
      error: () => this.tournament.set(null),
    });
  }

  canEditTournament(): boolean {
    return this.isOwner();
  }

  generateTournament() {
    const e = this.event();
    if (!e) return;
    this.busy.set(true);
    this.eventService.generateTournament(e.id).subscribe({
      next: () => {
        this.busy.set(false);
        this.message.set('Torneo generato');
        this.loadTournament(e.id);
      },
      error: () => {
        this.busy.set(false);
        this.error.set('Impossibile generare il torneo');
      },
    });
  }

  kickAttendee(a: Attendee) {
    const e = this.event();
    if (!e || !confirm('Rimuovere ' + a.username + '?')) return;
    this.eventService.kickAttendee(e.id, a.accountId).subscribe({
      next: () => {
        this.attendees.update((list) => list ? list.filter((x) => x.accountId !== a.accountId) : list);
        this.eventService.get(e.id).subscribe((fresh) => this.event.set(fresh));
      },
      error: () => this.error.set("Impossibile rimuovere l'utente"),
    });
  }

  deleteTournament() {
    const e = this.event();
    if (!e || !confirm('Eliminare il torneo?')) return;
    this.eventService.deleteTournament(e.id).subscribe(() => {
      this.tournament.set(null);
      this.message.set('Torneo eliminato');
    });
  }

  setMatchResult(m: TournamentMatch, result: string) {
    const e = this.event();
    if (!e) return;
    this.eventService.setMatchResult(e.id, m.id, result).subscribe({
      next: () => this.loadTournament(e.id),
      error: () => this.error.set('Errore aggiornamento risultato'),
    });
  }

  winnersMatches(): TournamentMatch[] {
    return (this.tournament() || []).filter((m) => m.bracket === 'WINNERS').sort((a,b) => a.round - b.round || a.position - b.position);
  }
  rounds(bracket: TournamentMatch['bracket']): TournamentMatch[][] {
    const matches = (this.tournament() || []).filter((m) => m.bracket === bracket);
    const roundNumbers = [...new Set(matches.map((m) => m.round))].sort((a, b) => a - b);
    return roundNumbers.map((round) => matches.filter((m) => m.round === round).sort((a, b) => a.position - b.position));
  }

  roundLabel(round: number, total: number): string {
    if (round === total) return 'Finale';
    if (round === total - 1) return 'Semifinale';
    return `Turno ${round}`;
  }

  podium(): { first: string; second: string; third: string } {
    const matches = this.tournament() || [];
    const final = matches.find((m) => m.bracket === 'GRAND_FINAL');
    const loserFinals = matches.filter((m) => m.bracket === 'LOSERS');
    const lastLosersRound = Math.max(0, ...loserFinals.map((m) => m.round));
    const thirdMatch = loserFinals.find((m) => m.round === lastLosersRound);
    const winnerName = (m: TournamentMatch, side: 1 | 2) => side === 1 ? m.p1Name : m.p2Name;
    const winnerId = (m: TournamentMatch) => m.result === 'WIN_P1' ? m.p1AccountId : m.result === 'WIN_P2' ? m.p2AccountId : null;
    const loserName = (m: TournamentMatch) => m.result === 'WIN_P1' ? m.p2Name : m.result === 'WIN_P2' ? m.p1Name : null;
    const championId = final ? winnerId(final) : null;
    return {
      first: championId && final ? (championId === final.p1AccountId ? winnerName(final, 1) : winnerName(final, 2)) || 'In attesa' : 'In attesa',
      second: final?.result === 'WIN_P1' || final?.result === 'WIN_P2' ? loserName(final) || 'In attesa' : 'In attesa',
      third: thirdMatch?.result === 'WIN_P1' || thirdMatch?.result === 'WIN_P2' ? loserName(thirdMatch) || 'In attesa' : 'In attesa',
    };
  }
  losersMatches(): TournamentMatch[] {
    return (this.tournament() || []).filter((m) => m.bracket === 'LOSERS').sort((a,b) => a.round - b.round || a.position - b.position);
  }
  grandMatches(): TournamentMatch[] {
    return (this.tournament() || []).filter((m) => m.bracket === 'GRAND_FINAL');
  }
  ranking(): { name: string; wins: number }[] {
    const matches = this.tournament() || [];
    const wins = new Map<number, number>();
    const names = new Map<number, string>();
    for (const m of matches) {
      if (m.p1AccountId) { names.set(m.p1AccountId, m.p1Name || 'utente'); wins.set(m.p1AccountId, wins.get(m.p1AccountId) || 0); }
      if (m.p2AccountId) { names.set(m.p2AccountId, m.p2Name || 'utente'); wins.set(m.p2AccountId, wins.get(m.p2AccountId) || 0); }
      if (m.result === 'WIN_P1' && m.p1AccountId) wins.set(m.p1AccountId, (wins.get(m.p1AccountId) || 0) + 1);
      if (m.result === 'WIN_P2' && m.p2AccountId) wins.set(m.p2AccountId, (wins.get(m.p2AccountId) || 0) + 1);
    }
    return Array.from(wins.entries())
      .map(([id, w]) => ({ name: names.get(id) || 'utente', wins: w }))
      .sort((a, b) => b.wins - a.wins || a.name.localeCompare(b.name));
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
    const playerId = prompt('Inserisci il tuo Player ID (obbligatorio):');
    if (!playerId || !playerId.trim()) {
      this.error.set('Player ID obbligatorio');
      return;
    }
    this.busy.set(true);
    this.error.set('');
    this.eventService.signup(e.id, playerId.trim()).subscribe({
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
