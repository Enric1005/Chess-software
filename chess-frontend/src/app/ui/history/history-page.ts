import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Observable, of } from 'rxjs';
import { MatchSummary, Outcome, colorIn, outcomeFor } from '../../domain/match';
import { CurrentSession } from '../../session/current-session';
import { PlayerName } from '../player-name/player-name';
import { ListMatches, MatchList, noMatches } from '../../use-cases/list-matches';
import { dateText, moveCountText, resultText, sideText } from './match-texts';

@Component({
  selector: 'app-history-page',
  imports: [RouterLink, PlayerName],
  templateUrl: './history-page.html',
  styleUrl: './history-page.css',
})
export class HistoryPage {
  private readonly listMatches = inject(ListMatches);
  private readonly playerId = inject(CurrentSession).playerId;

  protected readonly canPlay = computed(() => this.playerId() !== '');
  protected readonly list = toSignal(this.matchesOf(this.playerId()), { initialValue: null });

  protected result(match: MatchSummary): string {
    return resultText(match, colorIn(match, this.playerId()));
  }

  protected outcome(match: MatchSummary): Outcome {
    return outcomeFor(match, colorIn(match, this.playerId()) ?? 'white');
  }

  protected side(match: MatchSummary): string {
    return sideText(colorIn(match, this.playerId()) ?? 'white');
  }

  protected rivalOf(match: MatchSummary): string {
    return colorIn(match, this.playerId()) === 'white' ? match.blackPlayerId : match.whitePlayerId;
  }

  protected lengthAndDate(match: MatchSummary): string {
    return `${moveCountText(match.moveCount)} · ${dateText(match.endedAt)}`;
  }

  private matchesOf(playerId: string): Observable<MatchList> {
    if (playerId === '') return of(noMatches);
    return this.listMatches.of(playerId);
  }
}
