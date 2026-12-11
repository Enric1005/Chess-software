import { publicRoom } from '../testing/games';
import { firstValueFrom } from 'rxjs';
import { MockGameService, mockMissingGameReason, mockUnknownCodeReason } from './mock-game-service';

describe('MockGameService', () => {
  it('lists the newest rooms first', async () => {
    const service = new MockGameService();
    await firstValueFrom(service.createRoom('ana', '10', publicRoom));
    await firstValueFrom(service.createRoom('luis', '15', publicRoom));

    const rooms = await firstValueFrom(service.games('WAITING'));

    expect(rooms.map((room) => room.whitePlayerId)).toEqual(['luis', 'ana']);
    expect(new Set(rooms.map((room) => room.id)).size).toBe(2);
  });

  it('gives each player the chosen time', async () => {
    const room = await firstValueFrom(new MockGameService().createRoom('ana', '3', publicRoom));

    expect(room.clock.whiteRemainingMillis).toBe(180_000);
    expect(room.clock.blackRemainingMillis).toBe(180_000);
  });

  it('starts the game when a rival joins and plays the moves', async () => {
    const service = new MockGameService();
    const room = await firstValueFrom(service.createRoom('ana', '10', publicRoom));
    await firstValueFrom(service.join(room.id, 'luis'));

    await firstValueFrom(service.move(room.id, 'ana', { from: 'e2', to: 'e4' }));
    const game = await firstValueFrom(service.game(room.id));

    expect(game.status).toBe('IN_PROGRESS');
    expect(game.blackPlayerId).toBe('luis');
    expect(game.fen.split(' ')[1]).toBe('b');
    expect(game.version).toBe(2);
    expect(await firstValueFrom(service.games('WAITING'))).toEqual([]);
  });

  it('says when the game does not exist', async () => {
    await expect(firstValueFrom(new MockGameService().game('unknown'))).rejects.toThrow(mockMissingGameReason);
  });

  it('keeps private rooms out of the list and lets a rival join with the code', async () => {
    const service = new MockGameService();
    const room = await firstValueFrom(service.createRoom('ana', '10', { name: 'Sala de Ana', isPrivate: true }));

    expect(await firstValueFrom(service.games('WAITING'))).toEqual([]);
    expect(room.name).toBe('Sala de Ana');
    const game = await firstValueFrom(service.joinByCode(room.code!, 'luis'));
    expect(game.status).toBe('IN_PROGRESS');
    await expect(firstValueFrom(service.joinByCode('ZZZZZZ', 'luis'))).rejects.toThrow(mockUnknownCodeReason);
  });
});
