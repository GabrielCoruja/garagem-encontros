import { Component, computed, input } from '@angular/core';

const MOST_DOTS = 300;

/** Cada ponto é uma vaga: aceso, alguém já pegou. Em azul, a sua. */
@Component({
  selector: 'app-seats',
  template: `
    <svg [attr.viewBox]="'0 0 ' + grid().columns * 10 + ' ' + grid().rows * 10" [style.max-width.px]="grid().columns * 15" aria-hidden="true">
      @for (dot of grid().dots; track $index) {
        <circle [attr.cx]="dot.x" [attr.cy]="dot.y" r="3.5" [class.taken]="dot.taken" [class.mine]="dot.mine" />
      }
    </svg>
  `,
  styles: `
    :host { display: block; }
    svg { display: block; width: 100%; }
    circle { fill: rgb(160 185 255 / .2); }
    .taken { fill: var(--led-ambar); }
    .mine { fill: var(--led-azul); }
  `,
})
export class Seats {
  readonly capacity = input.required<number>();
  readonly taken = input.required<number>();
  readonly mine = input(0);

  protected readonly grid = computed(() => {
    // Em encontro muito grande cada ponto vale mais de uma pessoa.
    const each = Math.ceil(this.capacity() / MOST_DOTS);
    const total = Math.ceil(this.capacity() / each);
    const taken = Math.ceil(this.taken() / each);
    const rows = total <= 30 ? 1 : total <= 80 ? 2 : total <= 160 ? 3 : 5;
    const dots = Array.from({ length: total }, (_, i) => ({
      x: Math.floor(i / rows) * 10 + 5, y: (i % rows) * 10 + 5, taken: i < taken, mine: i < taken && i >= taken - this.mine(),
    }));
    return { rows, columns: Math.ceil(total / rows), dots };
  });
}
