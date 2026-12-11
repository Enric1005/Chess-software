import { publicRoom } from '../testing/games';
import { TestBed } from '@angular/core/testing';
import { Subject, firstValueFrom, lastValueFrom, throwError } from 'rxjs';
import { MockGameService } from '../adapters/mock-game-service';
import { GameService, gameService } from '../ports/game-service';
import { failingGameService } from '../testing/failing-game-service';
import { GameUpdate, WatchGame } from './watch-game';

describe('WatchGame', () => {
  function watchWith(service: GameService): WatchGame {
    TestBed.configureTestingModule({ providers: [{ provide: gameService, useValue: service }] });
    return TestBed.inject(WatchGame);
  }

  it('shows the game as soon as it starts', async () => {
    const service = new MockGameService();
    const room = await firstValueFrom(service.createRoom('ana', '10', publicRoom));

    const update = await firstValueFrom(watchWith(service).watch(room.id, new Subject<void>()));

    expect(update.game?.whitePlayerId).toBe('ana');
    expect(update.failure).toBeNull();
  });

  it('loads the game again when asked to refresh', async () => {
    const service = new MockGameService();
    const room = await firstValueFrom(service.createRoom('ana', '10', publicRoom));
    const refreshes = new Subject<void>();
    const updates: GameUpdate[] = [];
    const subscription = watchWith(service).watch(room.id, refreshes).subscribe((update) => updates.push(update));
    await vi.waitFor(() => expect(updates).toHaveLength(1));

    await firstValueFrom(service.join(room.id, 'luis'));
    refreshes.next();
    await vi.waitFor(() => expect(updates).toHaveLength(2));
    subscription.unsubscribe();

    expect(updates[0].game?.status).toBe('WAITING');
    expect(updates[1].game?.status).toBe('IN_PROGRESS');
  });

  it('keeps going with the reason when the game cannot be loaded', async () => {
    const update = await firstValueFrom(watchWith(failingGameService('Sin conexión')).watch('game-1', new Subject<void>()));

    expect(update.game).toBeNull();
    expect(update.failure).toBe('Sin conexión');
  });

  it('keeps the last game and the moment it was read when a later load fails', async () => {
    const service = new MockGameService();
    const room = await firstValueFrom(service.createRoom('ana', '10', publicRoom));
    const refreshes = new Subject<void>();
    const updates: GameUpdate[] = [];
    const subscription = watchWith(service).watch(room.id, refreshes).subscribe((update) => updates.push(update));
    await vi.waitFor(() => expect(updates).toHaveLength(1));

    vi.spyOn(service, 'game').mockReturnValueOnce(throwError(() => new Error('Sin conexión')));
    refreshes.next();
    await vi.waitFor(() => expect(updates).toHaveLength(2));
    refreshes.next();
    await vi.waitFor(() => expect(updates).toHaveLength(3));
    subscription.unsubscribe();

    expect(updates[1]).toEqual({ ...updates[0], failure: 'Sin conexión' });
    expect(updates[2].game).toEqual(room);
    expect(updates[2].failure).toBeNull();
  });

  it('stops asking once it has shown the finished game', async () => {
    const service = new MockGameService();
    const room = await firstValueFrom(service.createRoom('ana', '10', publicRoom));
    await firstValueFrom(service.resign(room.id));
    const loads = vi.spyOn(service, 'game');

    const lastUpdate = await lastValueFrom(watchWith(service).watch(room.id, new Subject<void>()));

    expect(lastUpdate.game?.status).toBe('RESIGNED');
    expect(loads).toHaveBeenCalledTimes(1);
  });
});
