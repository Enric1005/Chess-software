import { publicRoom } from '../testing/games';
import { TestBed } from '@angular/core/testing';
import { Subject, firstValueFrom, throwError } from 'rxjs';
import { MockGameService } from '../adapters/mock-game-service';
import { GameService, gameService } from '../ports/game-service';
import { failingGameService } from '../testing/failing-game-service';
import { GameList, ListGames } from './list-games';

describe('ListGames', () => {
  function listWith(service: GameService): ListGames {
    TestBed.configureTestingModule({ providers: [{ provide: gameService, useValue: service }] });
    return TestBed.inject(ListGames);
  }

  it('shows the rooms waiting for a rival as soon as it starts', async () => {
    const service = new MockGameService();
    await firstValueFrom(service.createRoom('ana', '10', publicRoom));

    const openRooms = await firstValueFrom(listWith(service).watch('WAITING', new Subject<void>()));

    expect(openRooms.games.map((room) => room.whitePlayerId)).toEqual(['ana']);
    expect(openRooms.failure).toBeNull();
  });

  it('loads the rooms again when asked to refresh', async () => {
    const service = new MockGameService();
    const refreshes = new Subject<void>();
    const loads: GameList[] = [];
    const subscription = listWith(service).watch('WAITING', refreshes).subscribe((openRooms) => loads.push(openRooms));
    await vi.waitFor(() => expect(loads).toHaveLength(1));

    await firstValueFrom(service.createRoom('luis', '3', publicRoom));
    refreshes.next();
    await vi.waitFor(() => expect(loads).toHaveLength(2));
    subscription.unsubscribe();

    expect(loads[0].games).toEqual([]);
    expect(loads[1].games.map((room) => room.whitePlayerId)).toEqual(['luis']);
  });

  it('keeps going with the reason when the rooms cannot be loaded', async () => {
    const openRooms = await firstValueFrom(listWith(failingGameService('Sin conexión')).watch('WAITING', new Subject<void>()));

    expect(openRooms).toEqual({ games: [], failure: 'Sin conexión' });
  });

  it('keeps the last rooms when a later load fails', async () => {
    const service = new MockGameService();
    await firstValueFrom(service.createRoom('ana', '10', publicRoom));
    const refreshes = new Subject<void>();
    const loads: GameList[] = [];
    const subscription = listWith(service).watch('WAITING', refreshes).subscribe((openRooms) => loads.push(openRooms));
    await vi.waitFor(() => expect(loads).toHaveLength(1));

    vi.spyOn(service, 'games').mockReturnValueOnce(throwError(() => new Error('Sin conexión')));
    refreshes.next();
    await vi.waitFor(() => expect(loads).toHaveLength(2));
    refreshes.next();
    await vi.waitFor(() => expect(loads).toHaveLength(3));
    subscription.unsubscribe();

    expect(loads[1]).toEqual({ games: loads[0].games, failure: 'Sin conexión' });
    expect(loads[2]).toEqual(loads[0]);
  });

  it('lists the games being played apart from the rooms', async () => {
    const service = new MockGameService();
    const room = await firstValueFrom(service.createRoom('ana', '10', publicRoom));
    await firstValueFrom(service.join(room.id, 'luis'));
    await firstValueFrom(service.createRoom('eva', '5', publicRoom));

    const playing = await firstValueFrom(listWith(service).watch('IN_PROGRESS', new Subject<void>()));

    expect(playing.games.map((game) => game.whitePlayerId)).toEqual(['ana']);
  });
});
