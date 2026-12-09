import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { Session } from '../../domain/session';
import { StartSession } from '../../use-cases/start-session';

@Component({
  selector: 'app-sign-in-page',
  imports: [FormsModule, RouterLink],
  templateUrl: './sign-in-page.html',
  styleUrl: './sign-in-page.css',
})
export class SignInPage {
  private readonly startSession = inject(StartSession);
  private readonly router = inject(Router);

  protected readonly login = signal('');
  protected readonly password = signal('');
  protected readonly failure = signal<string | null>(null);

  protected signIn(): void {
    this.enter(this.startSession.signIn({ login: this.login(), password: this.password() }));
  }

  protected enterAsGuest(): void {
    this.enter(this.startSession.enterAsGuest());
  }

  private enter(request: Observable<Session>): void {
    request.subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (error: Error) => this.failure.set(error.message),
    });
  }
}
