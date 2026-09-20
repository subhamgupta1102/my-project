import { Routes } from '@angular/router';
import { LoginGuard } from './core/auth/login.guard';

export const routes: Routes = [
  {
  path: 'auth/login',
  canActivate: [LoginGuard],
  loadComponent: () =>
    import('./modules/auth/login/login.component')
      .then(m => m.LoginComponent)
}
,
  {
    path: '',
    redirectTo: 'auth/login',
    pathMatch: 'full'
  },
  {
    path: '**',
    redirectTo: 'auth/login'
  }
];
