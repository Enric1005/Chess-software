import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Registration, Role } from '../../domain/session';
import { StartSession } from '../../use-cases/start-session';

@Component({
  selector: 'app-register-page',
  imports: [FormsModule, RouterLink],
  templateUrl: './register-page.html',
  styleUrl: './register-page.css',
})
export class RegisterPage {
  private readonly startSession = inject(StartSession);
  private readonly router = inject(Router);

  protected readonly firstName = signal('');
  protected readonly lastName = signal('');
  protected readonly birthDate = signal('');
  protected readonly email = signal('');
  protected readonly username = signal('');
  protected readonly password = signal('');
  protected readonly role = signal<Role>('PLAYER');
  protected readonly failure = signal<string | null>(null);

  protected register(): void {
    this.startSession.register(this.registration()).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (error: Error) => this.failure.set(error.message),
    });
  }

  private registration(): Registration {
    return {
      firstName: this.firstName(),
      lastName: this.lastName(),
      birthDate: this.birthDate(),
      email: this.email(),
      username: this.username(),
      password: this.password(),
      role: this.role(),
    };
  }
}
