import { Component, output } from '@angular/core';
import { PromotionPiece, promotionPieces } from '../../domain/game';
import { promotionNames } from './game-texts';

@Component({
  selector: 'app-promotion-picker',
  templateUrl: './promotion-picker.html',
  styleUrl: './promotion-picker.css',
})
export class PromotionPicker {
  readonly chosen = output<PromotionPiece>();
  readonly cancelled = output<void>();

  protected readonly pieces = promotionPieces;
  protected readonly names = promotionNames;
}
