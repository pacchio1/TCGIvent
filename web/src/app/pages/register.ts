import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { GameService } from '../core/game.service';
import { AuthService } from '../core/auth.service';
import { Game } from '../core/models';

@Component({
  selector: 'app-register',
  templateUrl: './register.html',
  imports: [FormsModule, RouterLink],
})
export class Register {
  private router = inject(Router);
  private auth = inject(AuthService);
  private gameService = inject(GameService);

  mode = signal<'user' | 'host'>('user');
  games = signal<Game[]>([]);
  selectedGames = signal<Set<number>>(new Set());
  error = signal('');
  loading = signal(false);

  // user
  username = '';
  firstNameUser = '';
  lastNameUser = '';
  cityUser = '';

  // host
  firstName = '';
  lastName = '';
  birthDate = '';
  storeName = '';
  cityHost = '';
  address = '';
  taxCode = '';
  phone = '';

  // condivisi
  email = '';
  password = '';

  constructor() {
    this.gameService.list().subscribe((g) => this.games.set(g));
  }

  setMode(m: 'user' | 'host') {
    this.mode.set(m);
  }

  toggleGame(id: number) {
    const next = new Set(this.selectedGames());
    next.has(id) ? next.delete(id) : next.add(id);
    this.selectedGames.set(next);
  }

  submit() {
    this.error.set('');
    if (!this.email || this.password.length < 8) {
      this.error.set('Inserisci email e una password di almeno 8 caratteri');
      return;
    }
    this.loading.set(true);
    if (this.mode() === 'user') {
      this.auth
        .registerUser({
          email: this.email.trim(),
          password: this.password,
          username: this.username.trim(),
          firstName: this.firstNameUser.trim(),
          lastName: this.lastNameUser.trim(),
          city: this.cityUser.trim(),
          favoriteGameIds: [...this.selectedGames()],
        })
        .subscribe({ next: () => this.router.navigate(['/']), error: (e) => this.onError(e) });
    } else {
      this.auth
        .registerHost({
          email: this.email.trim(),
          password: this.password,
          firstName: this.firstName.trim(),
          lastName: this.lastName.trim(),
          birthDate: this.birthDate,
          storeName: this.storeName.trim(),
          city: this.cityHost.trim(),
          address: this.address.trim(),
          taxCode: this.taxCode.trim(),
          phone: this.phone.trim(),
        })
        .subscribe({ next: () => this.router.navigate(['/']), error: (e) => this.onError(e) });
    }
  }

  private onError(err: { error?: unknown }) {
    this.loading.set(false);
    const body = err.error;
    const message =
      typeof body === 'string'
        ? body
        : body && typeof body === 'object' && 'message' in body && typeof (body as { message?: unknown }).message === 'string'
          ? (body as { message: string }).message
          : 'Errore di registrazione. Controlla i dati.';
    this.error.set(message);
  }
}
