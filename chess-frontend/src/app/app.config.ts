import { provideHttpClient } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { environment } from '../environments/environment';
import { HttpGameService } from './adapters/http-game-service';
import { MockGameService } from './adapters/mock-game-service';
import { routes } from './app.routes';
import { gameService } from './ports/game-service';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()),
    provideHttpClient(),
    { provide: gameService, useClass: environment.useMockGameService ? MockGameService : HttpGameService },
  ],
};
