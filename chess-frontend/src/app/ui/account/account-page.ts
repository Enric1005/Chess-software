import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Role } from '../../domain/session';
import { CurrentSession } from '../../session/current-session';
import { signInPath } from '../../session/require-session';
import { EndSession } from '../../use-cases/end-session';

const roleNames: Record<Role, string> = {
  PLAYER: 'jugador',
  SPECTATOR: 'espectador',
};

@Component({
  selector: 'app-account-page',
  templateUrl: './account-page.html',
  styleUrl: './account-page.css',
})
export class AccountPage {
  private readonly endSession = inject(EndSession);
  private readonly router = inject(Router);

  protected readonly session = inject(CurrentSession).session;
  protected readonly roleNames = roleNames;
  protected readonly confirming = signal(false);
  protected readonly failure = signal<string | null>(null);

  protected deleteAccount(): void {
    this.endSession.deleteAccount().subscribe({
      next: () => this.router.navigateByUrl(signInPath),
      error: (error: Error) => this.failure.set(error.message),
    });
  }
}
