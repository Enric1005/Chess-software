import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { unreachableServerReason } from './http-errors';
import { HttpGameService, readTimeoutMillis } from './http-game-service';

describe('HttpGameService', () => {
  let service: HttpGameService;
  let server: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [HttpGameService, provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(HttpGameService);
    server = TestBed.inject(HttpTestingController);
  });

  afterEach(() => server.verify());

  it('asks for the games waiting for a rival', async () => {
    const rooms = firstValueFrom(service.games('WAITING'));

    server.expectOne('/api/games?status=WAITING').flush([]);

    expect(await rooms).toEqual([]);
  });

  it('asks for the games being played', async () => {
    const games = firstValueFrom(service.games('IN_PROGRESS'));

    server.expectOne('/api/games?status=IN_PROGRESS').flush([]);

    expect(await games).toEqual([]);
  });

  it('creates a room with the time and the player who creates it', async () => {
    const room = firstValueFrom(service.createRoom('ana', '5'));

    const request = server.expectOne('/api/games?minutes=5');
    expect(request.request.method).toBe('POST');
    expect(request.request.headers.get('X-Player-Id')).toBe('ana');
    request.flush({ id: 'game-1' });

    expect((await room).id).toBe('game-1');
  });

  it('passes on the reason the server gives', async () => {
    const room = firstValueFrom(service.createRoom('ana', '5'));

    server.expectOne('/api/games?minutes=5').flush('Tiempo no válido', { status: 400, statusText: 'Bad Request' });

    await expect(room).rejects.toThrow('Tiempo no válido');
  });

  it('explains when the server cannot be reached', async () => {
    const rooms = firstValueFrom(service.games('WAITING'));

    server.expectOne('/api/games?status=WAITING').error(new ProgressEvent('error'));

    await expect(rooms).rejects.toThrow(unreachableServerReason);
  });

  it('hides the technical page shown when the server is down', async () => {
    const game = firstValueFrom(service.game('game-1'));

    server.expectOne('/api/games/game-1').flush('<html>502 Bad Gateway</html>', { status: 502, statusText: 'Bad Gateway' });

    await expect(game).rejects.toThrow(unreachableServerReason);
  });

  it('stops waiting when the server takes too long to answer', () => {
    vi.useFakeTimers();
    const reasons: string[] = [];
    service.game('game-1').subscribe({ error: (error: Error) => reasons.push(error.message) });

    vi.advanceTimersByTime(readTimeoutMillis);
    vi.useRealTimers();

    expect(server.expectOne('/api/games/game-1').cancelled).toBe(true);
    expect(reasons).toEqual([unreachableServerReason]);
  });

  it('asks for one game', async () => {
    const game = firstValueFrom(service.game('game 1'));

    server.expectOne('/api/games/game%201').flush({ id: 'game 1' });

    expect((await game).id).toBe('game 1');
  });

  it('sends the move with the player who makes it', async () => {
    const game = firstValueFrom(service.move('game-1', 'ana', { from: 'e7', to: 'e8', promotion: 'Q' }));

    const request = server.expectOne('/api/games/game-1/moves');
    expect(request.request.method).toBe('POST');
    expect(request.request.headers.get('X-Player-Id')).toBe('ana');
    expect(request.request.body).toEqual({ from: 'e7', to: 'e8', promotion: 'Q' });
    request.flush({ id: 'game-1' });

    expect((await game).id).toBe('game-1');
  });

  it('sends each action to its own address', async () => {
    const actions = [
      firstValueFrom(service.join('game-1', 'luis')),
      firstValueFrom(service.resign('game-1', 'ana')),
      firstValueFrom(service.closeRoom('game-1', 'ana')),
      firstValueFrom(service.claimTimeout('game-1', 'ana')),
    ];

    for (const action of ['join', 'resign', 'abandon', 'claim-timeout']) {
      server.expectOne({ method: 'POST', url: `/api/games/game-1/${action}` }).flush({ id: 'game-1' });
    }

    expect(await Promise.all(actions)).toHaveLength(4);
  });
});
