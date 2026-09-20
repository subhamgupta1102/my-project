import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class UserService {

  private readonly API = 'http://localhost:8080/api/users';

  constructor(private http: HttpClient) {}

  createUser(data: any): Observable<any> {
    return this.http.post(this.API, data);
  }
  getCurrentUser(): Observable<any> {
  return this.http.get(`${this.API}/me`);
}
getAgents() {
  return this.http.get<string[]>('http://localhost:8080/api/users/agents');
}
}