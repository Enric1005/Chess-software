import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { MockGameService } from '../adapters/mock-game-service';
import { gameService } from '../ports/game-service';
import { CreateRoom, missingPlayerReason } from './create-room';

describe('CreateRoom', () => {
  let createRoom: CreateRoom;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [{ provide: gameService, useClass: MockGameService }] });
    createRoom = TestBed.inject(CreateRoom);
  });

  it('creates a waiting room for the player with the chosen time', async () => {
    const room = await firstValueFrom(createRoom.execute('ana', '5'));

    expect(room.whitePlayerId).toBe('ana');
    expect(room.status).toBe('WAITING');
    expect(room.clock.limitSeconds).toBe(300);
  });

  it('ignores spaces around the player name', async () => {
    const room = await firstValueFrom(createRoom.execute('  ana  ', 'unlimited'));

    expect(room.whitePlayerId).toBe('ana');
    expect(room.clock.limitSeconds).toBeNull();
  });

  it('asks for a player name before creating a room', async () => {
    await expect(firstValueFrom(createRoom.execute('   ', '10'))).rejects.toThrow(missingPlayerReason);
  });
});
