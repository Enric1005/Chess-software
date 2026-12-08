import { TestBed } from '@angular/core/testing';
import { PromotionPicker } from './promotion-picker';

describe('PromotionPicker', () => {
  it('offers the four pieces and tells what was chosen', async () => {
    const fixture = TestBed.createComponent(PromotionPicker);
    const answers: string[] = [];
    fixture.componentInstance.chosen.subscribe((piece) => answers.push(piece));
    fixture.componentInstance.cancelled.subscribe(() => answers.push('cancelled'));
    await fixture.whenStable();

    const buttons: HTMLButtonElement[] = Array.from(fixture.nativeElement.querySelectorAll('button'));
    buttons.forEach((button) => button.click());

    expect(buttons.map((button) => button.textContent)).toEqual(['Dama', 'Torre', 'Alfil', 'Caballo', 'Cancelar']);
    expect(answers).toEqual(['Q', 'R', 'B', 'N', 'cancelled']);
  });
});
