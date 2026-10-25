import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.html',
  imports: [FormsModule, RouterLink],
})
export class Login {
  private router = inject(Router);
  private auth = inject(AuthService);

  email = '';
  password = '';
  error = signal('');

  submit() {
    this.error.set('');
    this.auth.login(this.email.trim(), this.password).subscribe({
      next: (res) => this.router.navigate([res.role === 'HOST' ? '/' : '/']),
      error: (err) =>
        this.error.set(
          typeof err.error === 'string' ? err.error : 'Credenziali non valide'
        ),
    });
  }
}
