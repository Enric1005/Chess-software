import { Routes } from '@angular/router';
import { requireSession } from './session/require-session';
import { AccountPage } from './ui/account/account-page';
import { RegisterPage } from './ui/account/register-page';
import { SignInPage } from './ui/account/sign-in-page';
import { GamePage } from './ui/game/game-page';
import { RoomsPage } from './ui/rooms/rooms-page';

export const routes: Routes = [
  { path: '', component: RoomsPage, canActivate: [requireSession] },
  { path: 'games/:id', component: GamePage, canActivate: [requireSession] },
  { path: 'account', component: AccountPage, canActivate: [requireSession] },
  { path: 'sign-in', component: SignInPage },
  { path: 'register', component: RegisterPage },
  { path: '**', redirectTo: '' },
];
