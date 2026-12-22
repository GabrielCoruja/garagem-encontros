import { Component, computed, input } from '@angular/core';
import { type Kind, looksOf } from '../cars/car-shapes';
import { CarSide } from '../cars/car-side';
import type { Meet, Pass } from '../core/models';
import { capital, describePass, firstName, fullDate, plate } from '../core/text';

/** Antes de confirmar, a credencial mostra o rascunho que a pessoa está escrevendo. */
export interface Draft { name: string; needsCar: boolean; kind: Kind | null }

@Component({
  selector: 'app-pass-card',
  imports: [CarSide],
  templateUrl: './pass-card.html',
  styleUrl: './pass-card.css',
})
export class PassCard {
  readonly meet = input.required<Meet>();
  readonly draft = input.required<Draft>();
  readonly pass = input<Pass>();
  protected readonly text = { capital, fullDate, plate };

  protected readonly name = computed(() => firstName(this.pass()?.attendeeName ?? this.draft().name) || 'seu nome');
  protected readonly nameSize = computed(() => (this.name().length <= 11 ? 40 : this.name().length <= 15 ? 30 : 20));

  protected readonly state = computed(() => {
    const pass = this.pass();
    if (pass) return describePass(pass);
    return { title: 'Rascunho', text: this.draft().needsCar ? 'Confirme para a Locadora escolher o carro.' : 'Confirme para garantir a vaga.', tone: 'draft' };
  });

  /** O carro reservado aparece pintado. O pedido, só em contorno. */
  protected readonly car = computed((): { kind: Kind; color: string; real: boolean } | null => {
    const pass = this.pass();
    if (pass?.car) return { ...looksOf(pass.car.name), real: true };
    const wants = pass ? pass.status === 'WAITING_CAR' : this.draft().needsCar;
    return wants ? { kind: (pass ? pass.preferredCategory : this.draft().kind) ?? 'coupe', color: 'gray', real: false } : null;
  });
}
