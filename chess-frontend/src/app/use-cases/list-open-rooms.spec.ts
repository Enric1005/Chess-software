import { TestBed } from '@angular/core/testing';
import { Subject, firstValueFrom, throwError } from 'rxjs';
import { MockGameService } from '../adapters/mock-game-service';
import { GameService, gameService } from '../ports/game-service';
import { failingGameService } from '../testing/failing-game-service';
import { ListOpenRooms, OpenRooms } from './list-open-rooms';

describe('ListOpenRooms', () => {
  function listWith(service: GameService): ListOpenRooms {
    TestBed.configureTestingModule({ providers: [{ provide: gameService, useValue: service }] });
    return TestBed.inject(ListOpenRooms);
  }

  it('shows the rooms waiting for a rival as soon as it starts', async () => {
    const service = new MockGameService();
    await firstValueFrom(service.createRoom('ana', '10'));

    const openRooms = await firstValueFrom(listWith(service).watch(new Subject<void>()));

    expect(openRooms.rooms.map((room) => room.whitePlayerId)).toEqual(['ana']);
    expect(openRooms.failure).toBeNull();
  });

  it('loads the rooms again when asked to refresh', async () => {
    const service = new MockGameService();
    const refreshes = new Subject<void>();
    const loads: OpenRooms[] = [];
    const subscription = listWith(service).watch(refreshes).subscribe((openRooms) => loads.push(openRooms));
    await vi.waitFor(() => expect(loads).toHaveLength(1));

    await firstValueFrom(service.createRoom('luis', '3'));
    refreshes.next();
    await vi.waitFor(() => expect(loads).toHaveLength(2));
    subscription.unsubscribe();

    expect(loads[0].rooms).toEqual([]);
    expect(loads[1].rooms.map((room) => room.whitePlayerId)).toEqual(['luis']);
  });

  it('keeps going with the reason when the rooms cannot be loaded', async () => {
    const openRooms = await firstValueFrom(listWith(failingGameService('Sin conexión')).watch(new Subject<void>()));

    expect(openRooms).toEqual({ rooms: [], failure: 'Sin conexión' });
  });

  it('keeps the last rooms when a later load fails', async () => {
    const service = new MockGameService();
    await firstValueFrom(service.createRoom('ana', '10'));
    const refreshes = new Subject<void>();
    const loads: OpenRooms[] = [];
    const subscription = listWith(service).watch(refreshes).subscribe((openRooms) => loads.push(openRooms));
    await vi.waitFor(() => expect(loads).toHaveLength(1));

    vi.spyOn(service, 'openRooms').mockReturnValueOnce(throwError(() => new Error('Sin conexión')));
    refreshes.next();
    await vi.waitFor(() => expect(loads).toHaveLength(2));
    refreshes.next();
    await vi.waitFor(() => expect(loads).toHaveLength(3));
    subscription.unsubscribe();

    expect(loads[1]).toEqual({ rooms: loads[0].rooms, failure: 'Sin conexión' });
    expect(loads[2]).toEqual(loads[0]);
  });
});
