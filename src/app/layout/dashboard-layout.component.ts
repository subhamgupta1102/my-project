import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../core/auth/auth.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { UserService } from '../core/services/user.service';
import { interval, Subscription } from 'rxjs';

@Component({
  standalone: true,
  selector: 'app-dashboard-layout',
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    CommonModule
  ],
  templateUrl: './dashboard-layout.component.html'
})
export class DashboardLayoutComponent implements OnInit, OnDestroy {
isDarkMode = false;
  // 🔥 Collapse state
  isCollapsed = false;

  currentLoginAt: string | null = null;
  lastLoginAt: string | null = null;
  sessionDuration: string = '00:00:00';

  loginTime!: Date;
  private timerSub!: Subscription;

  constructor(
    public auth: AuthService,
    private router: Router,
    private userService: UserService,
    private cd: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadProfile();
      this.loadTheme();

  }

  toggleSidebar() {
    this.isCollapsed = !this.isCollapsed;
  }

  loadProfile() {
    this.userService.getCurrentUser().subscribe({
      next: (res: any) => {

        if (res.currentLoginAt && Array.isArray(res.currentLoginAt)) {

          const arr = res.currentLoginAt;

          this.loginTime = new Date(
            arr[0],
            arr[1] - 1,
            arr[2],
            arr[3],
            arr[4],
            arr[5]
          );

          this.startTimer();
        }

        if (res.lastLoginAt && Array.isArray(res.lastLoginAt)) {

          const arr2 = res.lastLoginAt;

          const lastDate = new Date(
            arr2[0],
            arr2[1] - 1,
            arr2[2],
            arr2[3],
            arr2[4],
            arr2[5]
          );

          this.lastLoginAt = lastDate.toISOString();
        }

        this.cd.detectChanges();
      }
    });
  }

  toggleTheme() {
  this.isDarkMode = !this.isDarkMode;

  if (this.isDarkMode) {
    document.body.classList.add('dark-mode');
    localStorage.setItem('theme', 'dark');
  } else {
    document.body.classList.remove('dark-mode');
    localStorage.setItem('theme', 'light');
  }
}

loadTheme() {
  const savedTheme = localStorage.getItem('theme');

  if (savedTheme === 'dark') {
    this.isDarkMode = true;
    document.body.classList.add('dark-mode');
  }
}

  startTimer() {
    this.timerSub = interval(1000).subscribe(() => {

      const now = new Date().getTime();
      const diff = now - this.loginTime.getTime();

      const hours = Math.floor(diff / (1000 * 60 * 60));
      const minutes = Math.floor((diff / (1000 * 60)) % 60);
      const seconds = Math.floor((diff / 1000) % 60);

      this.sessionDuration =
        this.pad(hours) + ':' +
        this.pad(minutes) + ':' +
        this.pad(seconds);

      this.cd.detectChanges();
    });
  }

  pad(value: number): string {
    return value < 10 ? '0' + value : value.toString();
  }

  ngOnDestroy(): void {
    if (this.timerSub) {
      this.timerSub.unsubscribe();
    }
  }

  isAdmin(): boolean {
    const roles = this.auth.getRoles();
    return roles?.includes('ADMIN') || roles?.includes('ROLE_ADMIN');
  }

  logout() {
    if (confirm('Are you sure you want to logout?')) {
      this.auth.logout();
      this.router.navigate(['/login']);
    }
  }
}