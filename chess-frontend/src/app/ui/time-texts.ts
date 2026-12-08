const millisPerSecond = 1000;
const secondsPerMinute = 60;
const unlimitedText = 'Sin límite';

export function timeLimitText(limitSeconds: number | null): string {
  if (limitSeconds === null) return unlimitedText;
  return `${limitSeconds / secondsPerMinute} min`;
}

export function clockText(millis: number, limited: boolean): string {
  if (!limited) return unlimitedText;
  const totalSeconds = Math.ceil(millis / millisPerSecond);
  const minutes = Math.floor(totalSeconds / secondsPerMinute);
  const seconds = totalSeconds % secondsPerMinute;
  return `${minutes}:${String(seconds).padStart(2, '0')}`;
}
