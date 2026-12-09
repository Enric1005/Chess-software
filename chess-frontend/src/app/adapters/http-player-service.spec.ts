import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { HttpPlayerService } from './http-player-service';

describe('HttpPlayerService', () => {
  it('asks for a player by its id', async () => {
    TestBed.configureTestingModule({ providers: [HttpPlayerService, provideHttpClient(), provideHttpClientTesting()] });
    const server = TestBed.inject(HttpTestingController);
    const player = firstValueFrom(TestBed.inject(HttpPlayerService).player('player 1'));

    const request = server.expectOne('/api/players/player%201');
    expect(request.request.method).toBe('GET');
    request.flush({ id: 'player 1', username: 'ana', accountId: 'account-1', guest: false });

    expect((await player).username).toBe('ana');
    server.verify();
  });
});
