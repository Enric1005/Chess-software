import { Routes } from '@angular/router';
import { GamePage } from './ui/game/game-page';
import { RoomsPage } from './ui/rooms/rooms-page';

export const routes: Routes = [
  { path: '', component: RoomsPage },
  { path: 'games/:id', component: GamePage },
  { path: '**', redirectTo: '' },
];
