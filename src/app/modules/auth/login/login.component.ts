import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { WebSocketService } from '../../../core/websocket/websocket.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],   // 🔴 REQUIRED
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']   // ✅ SCSS
})
export class LoginComponent {

  email: string = '';
  password: string = '';

  constructor(
    private authService: AuthService,
    private router: Router,
    private webSocketService: WebSocketService
  ) {}

login(): void {
  this.authService.login(this.email, this.password).subscribe({
    next: (token: string) => {

      // 1️⃣ Save token
      this.authService.saveToken(token);

      // 2️⃣ Connect WebSocket
      this.webSocketService.connect();

      // 3️⃣ Redirect to dashboard
      this.router.navigate(['/dashboard']);

    },
    error: () => {
      alert('Invalid email or password');
    }
  });
}



}
