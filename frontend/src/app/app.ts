import { Component, CUSTOM_ELEMENTS_SCHEMA, inject, signal } from '@angular/core';
import { Circuit } from './circuit/circuit';
import { Meets } from './core/meets';
import { Editor } from './editor/editor';
import { PassDesk } from './pass/pass-desk';
import { Poster } from './poster/poster';

@Component({
  selector: 'app-root',
  imports: [Circuit, Editor, PassDesk, Poster],
  schemas: [CUSTOM_ELEMENTS_SCHEMA], // <owl-mail> vem da central
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly meets = inject(Meets);
  protected readonly category = signal<number | null>(null);

  constructor() {
    this.meets.open();
  }

  /** Destaca um tipo no circuito e leva o carro até o primeiro encontro dele. */
  protected highlight(category: number | null): void {
    this.category.set(category);
    const first = this.meets.season().find((meet) => category === null || meet.categories.some(({ id }) => id === category));
    if (first) this.meets.selectedId.set(first.id);
  }
}
