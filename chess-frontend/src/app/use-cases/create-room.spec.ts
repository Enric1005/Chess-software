import { publicRoom } from '../testing/games';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { MockGameService } from '../adapters/mock-game-service';
import { longRoomNameReason } from '../domain/game';
import { gameService } from '../ports/game-service';
import { CreateRoom, missingPlayerReason } from './create-room';

describe('CreateRoom', () => {
  let createRoom: CreateRoom;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [{ provide: gameService, useClass: MockGameService }] });
    createRoom = TestBed.inject(CreateRoom);
  });

  it('creates a waiting room for the player with the chosen time', async () => {
    const room = await firstValueFrom(createRoom.execute('ana', '5', publicRoom));

    expect(room.whitePlayerId).toBe('ana');
    expect(room.status).toBe('WAITING');
    expect(room.clock.limitSeconds).toBe(300);
  });

  it('ignores spaces around the player name', async () => {
    const room = await firstValueFrom(createRoom.execute('  ana  ', 'unlimited', publicRoom));

    expect(room.whitePlayerId).toBe('ana');
    expect(room.clock.limitSeconds).toBeNull();
  });

  it('lets only players create a room', async () => {
    await expect(firstValueFrom(createRoom.execute('   ', '10', publicRoom))).rejects.toThrow(missingPlayerReason);
  });

  it('creates a private room with its name', async () => {
    const room = await firstValueFrom(createRoom.execute('ana', '5', { name: '  Sala de Ana ', isPrivate: true }));

    expect(room.name).toBe('Sala de Ana');
    expect(room.code).not.toBeNull();
  });

  it('rejects a name longer than thirty characters', async () => {
    const tooLong = { name: 'x'.repeat(31), isPrivate: false };

    await expect(firstValueFrom(createRoom.execute('ana', '5', tooLong))).rejects.toThrow(longRoomNameReason);
  });
});
