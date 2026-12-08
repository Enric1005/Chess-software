import { clockText, timeLimitText } from './time-texts';

describe('time texts', () => {
  it('writes the time each player has', () => {
    expect(timeLimitText(300)).toBe('5 min');
    expect(timeLimitText(null)).toBe('Sin límite');
  });

  it('writes the clock as minutes and seconds', () => {
    expect(clockText(300_000, true)).toBe('5:00');
    expect(clockText(61_500, true)).toBe('1:02');
    expect(clockText(0, true)).toBe('0:00');
    expect(clockText(0, false)).toBe('Sin límite');
  });
});
