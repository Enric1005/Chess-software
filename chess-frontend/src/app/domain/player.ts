export interface Player {
  readonly id: string;
  readonly username: string;
  readonly guest: boolean;
}

export const unknownPlayerName = 'Jugador';

export function displayName(player: Player): string {
  return player.guest ? `${player.username} (invitado)` : player.username;
}
