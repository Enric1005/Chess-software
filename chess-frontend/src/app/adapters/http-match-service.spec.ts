import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { matchWith } from '../testing/matches';
import { HttpMatchService } from './http-match-service';
import { unreachableServerReason } from './http-errors';

describe('HttpMatchService', () => {
  let service: HttpMatchService;
  let server: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [HttpMatchService, provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(HttpMatchService);
    server = TestBed.inject(HttpTestingController);
  });

  afterEach(() => server.verify());

  it('asks for the finished games of a player', async () => {
    const matches = firstValueFrom(service.playerMatches('ana'));

    const request = server.expectOne('/api/matches?playerId=ana');
    expect(request.request.method).toBe('GET');
    request.flush([]);

    expect(await matches).toEqual([]);
  });

  it('asks for one game with its moves', async () => {
    const match = firstValueFrom(service.match('game-1'));

    server.expectOne('/api/matches/game-1').flush(matchWith({}));

    expect((await match).moves).toHaveLength(4);
  });

  it('passes on the reason the server gives', async () => {
    const match = firstValueFrom(service.match('game-9'));

    server.expectOne('/api/matches/game-9').flush('La partida no existe', { status: 404, statusText: 'Not Found' });

    await expect(match).rejects.toThrow('La partida no existe');
  });

  it('explains when the server cannot be reached', async () => {
    const matches = firstValueFrom(service.playerMatches('ana'));

    server.expectOne('/api/matches?playerId=ana').error(new ProgressEvent('error'));

    await expect(matches).rejects.toThrow(unreachableServerReason);
  });
});
