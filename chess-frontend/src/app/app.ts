import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { canPlay, hasAccount } from './domain/session';
import { CurrentSession } from './session/current-session';
import { signInPath } from './session/require-session';
import { EndSession } from './use-cases/end-session';

@Component({
  imports: [RouterOutlet, RouterLink],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly endSession = inject(EndSession);
  private readonly router = inject(Router);

  protected readonly session = inject(CurrentSession).session;
  protected readonly hasAccount = hasAccount;
  protected readonly canPlay = canPlay;

  protected signOut(): void {
    this.endSession.signOut().subscribe(() => this.router.navigateByUrl(signInPath));
  }
}
