import { NEVER, Subject, map, timer } from 'rxjs';
import { poll } from './polling';

describe('poll', () => {
  beforeEach(() => vi.useFakeTimers());

  afterEach(() => vi.useRealTimers());

  it('waits for a slow answer instead of asking again', () => {
    const answers: string[] = [];
    const load = vi.fn(() => timer(2_500).pipe(map(() => 'answer')));
    const subscription = poll(load, 1_000, NEVER).subscribe((answer) => answers.push(answer));

    vi.advanceTimersByTime(2_600);
    subscription.unsubscribe();

    expect(answers).toEqual(['answer']);
    expect(load).toHaveBeenCalledTimes(1);
  });

  it('asks again at once when refreshed', () => {
    const refreshes = new Subject<void>();
    const load = vi.fn(() => NEVER);
    const subscription = poll(load, 1_000, refreshes).subscribe();
    vi.advanceTimersByTime(100);

    refreshes.next();
    vi.advanceTimersByTime(0);
    subscription.unsubscribe();

    expect(load).toHaveBeenCalledTimes(2);
  });
});
