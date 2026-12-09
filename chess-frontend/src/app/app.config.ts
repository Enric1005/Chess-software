import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { environment } from '../environments/environment';
import { HttpAccountService } from './adapters/http-account-service';
import { HttpGameService } from './adapters/http-game-service';
import { HttpMatchService } from './adapters/http-match-service';
import { HttpPlayerService } from './adapters/http-player-service';
import { MockAccountService } from './adapters/mock-account-service';
import { MockGameService } from './adapters/mock-game-service';
import { MockMatchService } from './adapters/mock-match-service';
import { MockPlayerService } from './adapters/mock-player-service';
import { routes } from './app.routes';
import { accountService } from './ports/account-service';
import { gameService } from './ports/game-service';
import { matchService } from './ports/match-service';
import { playerService } from './ports/player-service';
import { authorization } from './session/authorization-interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()),
    provideHttpClient(withInterceptors([authorization])),
    { provide: gameService, useClass: environment.useMocks ? MockGameService : HttpGameService },
    { provide: matchService, useClass: environment.useMocks ? MockMatchService : HttpMatchService },
    { provide: playerService, useClass: environment.useMocks ? MockPlayerService : HttpPlayerService },
    { provide: accountService, useClass: environment.useMocks ? MockAccountService : HttpAccountService },
  ],
};
