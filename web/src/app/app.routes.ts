import { Routes } from '@angular/router';
import { Login } from './pages/login';
import { Register } from './pages/register';
import { Home } from './pages/home';
import { EventDetail } from './pages/event-detail';
import { EventForm } from './pages/event-form';
import { Profile } from './pages/profile';
import { authGuard, hostGuard, userGuard } from './core/guards';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'events/new', component: EventForm, canActivate: [hostGuard] },
  { path: 'events/:id/edit', component: EventForm, canActivate: [hostGuard] },
  { path: 'events/:id', component: EventDetail },
  { path: 'profile', component: Profile, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];
