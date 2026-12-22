import { Component, computed, inject, output, signal } from '@angular/core';
import { Meets } from '../core/meets';
import { capital, countdown, fullDate, placesText } from '../core/text';
import { DARE } from '../core/transport';
import { Seats } from './seats';

/** O painel de LED no miolo do circuito, com o encontro escolhido. */
@Component({
  selector: 'app-poster',
  imports: [Seats],
  templateUrl: './poster.html',
  styleUrl: './poster.css',
})
export class Poster {
  protected readonly meets = inject(Meets);
  protected readonly dare = inject(DARE);
  protected readonly text = { capital, countdown, fullDate, placesText };
  readonly join = output<void>();
  readonly edit = output<number | null>();

  /** Primeiro toque pergunta, segundo cancela. Trocar de encontro desfaz a pergunta. */
  private readonly askingFor = signal<number | null>(null);
  protected readonly asking = computed(() => this.askingFor() !== null && this.askingFor() === this.meets.selected()?.id);

  /** Suas inscrições que ainda valem, neste encontro. */
  protected readonly mine = computed(() => this.meets.passes().filter((pass) => pass.eventId === this.meets.selected()?.id && pass.status !== 'CANCELLED').length);

  /** Os pontos do LED só ficam nítidos em tamanhos de dez em dez. */
  protected size(name: string): number {
    return name.length <= 24 ? 50 : name.length <= 34 ? 40 : 30;
  }

  protected ask(id: number | null): void {
    this.askingFor.set(id);
  }

  protected remove(): void {
    const meet = this.meets.selected();
    this.askingFor.set(null);
    if (meet) this.meets.remove(meet);
  }
}
