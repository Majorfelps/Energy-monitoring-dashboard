import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { Client } from '@stomp/stompjs';
import * as SockJS from 'sockjs-client';

export interface Meter {
  id: number;
  name: string;
  location: string;
}

export interface EnergyConsumption {
  id: number;
  consumptionValue: number;
  timestamp: string;
  meter: Meter;
}

@Injectable({
  providedIn: 'root'
})
export class EnergyService {
  private apiUrl = 'http://localhost:8080/api';
  private stompClient: Client;
  private consumptionSubject = new Subject<EnergyConsumption>();

  constructor(private http: HttpClient) {
    this.stompClient = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8080/ws'),
      debug: (str) => console.log(str),
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    this.stompClient.onConnect = () => {
      this.stompClient.subscribe('/topic/consumption', (message) => {
        if (message.body) {
          const consumption: EnergyConsumption = JSON.parse(message.body);
          this.consumptionSubject.next(consumption);
        }
      });
    };

    this.stompClient.activate();
  }

  getMeters(): Observable<Meter[]> {
    return this.http.get<Meter[]>(`${this.apiUrl}/meters`);
  }

  getHourlyConsumption(meterId: number, date: string): Observable<EnergyConsumption[]> {
    return this.http.get<EnergyConsumption[]>(`${this.apiUrl}/consumption/hourly/${meterId}?date=${date}`);
  }

  getRealTimeConsumption(): Observable<EnergyConsumption> {
    return this.consumptionSubject.asObservable();
  }
}
