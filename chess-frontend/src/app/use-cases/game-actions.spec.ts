import { publicRoom } from '../testing/games';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { MockGameService } from '../adapters/mock-game-service';
import { Game } from '../domain/game';
import { gameService } from '../ports/game-service';
import { GameActions, missingCodeReason, unknownPlayerReason } from './game-actions';

describe('GameActions', () => {
  let service: MockGameService;
  let actions: GameActions;
  let room: Game;

  beforeEach(async () => {
    service = new MockGameService();
    TestBed.configureTestingModule({ providers: [{ provide: gameService, useValue: service }] });
    actions = TestBed.inject(GameActions);
    room = await firstValueFrom(service.createRoom('ana', '5', publicRoom));
  });

  it('joins the room as the black player', async () => {
    const game = await firstValueFrom(actions.join(room.id, '  luis '));

    expect(game.blackPlayerId).toBe('luis');
    expect(game.status).toBe('IN_PROGRESS');
  });

  it('sends the move of the player', async () => {
    await firstValueFrom(actions.join(room.id, 'luis'));

    const game = await firstValueFrom(actions.move(room.id, 'ana', { from: 'e2', to: 'e4' }));

    expect(game.moves).toEqual([{ from: 'e2', to: 'e4' }]);
  });

  it('ends the game when the player resigns, closes the room or claims the time', async () => {
    expect((await firstValueFrom(actions.closeRoom(room.id, 'ana'))).status).toBe('ABANDONED');
    expect((await firstValueFrom(actions.resign(room.id, 'ana'))).status).toBe('RESIGNED');
    expect((await firstValueFrom(actions.claimTimeout(room.id, 'ana'))).status).toBe('TIMEOUT');
  });

  it('asks for a player name before acting', async () => {
    await expect(firstValueFrom(actions.join(room.id, '   '))).rejects.toThrow(unknownPlayerReason);
    await expect(firstValueFrom(actions.move(room.id, '', { from: 'e2', to: 'e4' }))).rejects.toThrow(unknownPlayerReason);
  });

  it('joins a private room with its code written in any way', async () => {
    const privateRoom = await firstValueFrom(service.createRoom('eva', '5', { name: '', isPrivate: true }));

    const game = await firstValueFrom(actions.joinByCode(` ${privateRoom.code!.toLowerCase()} `, 'luis'));

    expect(game.id).toBe(privateRoom.id);
    expect(game.blackPlayerId).toBe('luis');
  });

  it('asks for the code before joining by code', async () => {
    await expect(firstValueFrom(actions.joinByCode('   ', 'luis'))).rejects.toThrow(missingCodeReason);
  });
});
