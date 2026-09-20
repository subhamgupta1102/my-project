import { Injectable } from '@angular/core';
import { Client, IMessage } from '@stomp/stompjs';
import { TokenService } from '../auth/token.service';

@Injectable({ providedIn: 'root' })
export class WebSocketService {

  private client!: Client;

  constructor(private tokenService: TokenService) {}

  connect(): void {
    this.client = new Client({
      brokerURL: 'ws://localhost:8080/ws',
      connectHeaders: {
        Authorization: `Bearer ${this.tokenService.getToken()}`
      },
      reconnectDelay: 5000,
      debug: (msg) => console.log(msg)
    });

    this.client.activate();
  }

  subscribeUserQueue(destination: string, callback: (msg: IMessage) => void) {
    return this.client.subscribe(`/user/queue/${destination}`, callback);
  }

  subscribeTopic(destination: string, callback: (msg: IMessage) => void) {
    return this.client.subscribe(`/topic/${destination}`, callback);
  }

  disconnect(): void {
    this.client?.deactivate();
  }
}
