import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class LoginGuard implements CanActivate {

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  canActivate(): boolean {
    if (this.authService.isAuthenticated()) {
      const roles = this.authService.getRoles();
      this.router.navigate([roles.includes('ADMIN') ? '/admin' : '/agent']);
      return false;
    }
    return true;
  }
}
