import { TestBed } from '@angular/core/testing';
import { PlayerIdentity } from './player-identity';

describe('PlayerIdentity', () => {
  beforeEach(() => sessionStorage.clear());

  it('starts empty and remembers the name in this tab', () => {
    TestBed.inject(PlayerIdentity).change('ana');

    TestBed.resetTestingModule();

    expect(TestBed.inject(PlayerIdentity).playerId()).toBe('ana');
  });

  it('has no name until the player writes one', () => {
    expect(TestBed.inject(PlayerIdentity).playerId()).toBe('');
  });
});
