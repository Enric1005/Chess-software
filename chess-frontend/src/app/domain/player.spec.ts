import { displayName } from './player';

describe('Player', () => {
  it('shows the username and marks the guests', () => {
    expect(displayName({ id: 'p-1', username: 'ana', guest: false })).toBe('ana');
    expect(displayName({ id: 'p-2', username: 'invitado_1a2b', guest: true })).toBe('invitado_1a2b (invitado)');
  });
});
