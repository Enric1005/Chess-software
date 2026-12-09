import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Player } from '../domain/player';

export interface PlayerService {
  player(playerId: string): Observable<Player>;
}

export const playerService = new InjectionToken<PlayerService>('PlayerService');
