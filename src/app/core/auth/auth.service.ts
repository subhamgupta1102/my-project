import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { jwtDecode } from 'jwt-decode';
import { TokenService } from './token.service';
import { WebSocketService } from '../websocket/websocket.service';

interface JwtPayload {
  sub: string;
  roles: string[];
  exp: number;
}

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly API = 'http://localhost:8080/api/auth';

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
    private websocketService: WebSocketService
  ) {}

  login(email: string, password: string) {
  return this.http.post(
    `${this.API}/login`,
    { email, password },
    { responseType: 'text' }   // 🔴 IMPORTANT
  );
}



  saveToken(token: string): void {
    this.tokenService.setToken(token);
  }

  logout(): void {
  this.websocketService.disconnect();
  this.tokenService.clear();
}


  isAuthenticated(): boolean {
    return !!this.tokenService.getToken();
  }

  getRoles(): string[] {
    const token = this.tokenService.getToken();
    if (!token) return [];

    const decoded = jwtDecode<JwtPayload>(token);
    return decoded.roles || [];
  }

  hasRole(role: string): boolean {
    return this.getRoles().includes(role);
  }
  getEmailFromToken(): string | null {
  const token = this.tokenService.getToken();
  if (!token) return null;

  const decoded: any = jwtDecode(token);
  return decoded.sub;
}
}
