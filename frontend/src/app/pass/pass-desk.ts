import { Component, computed, type ElementRef, inject, signal, viewChild } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import type { Kind } from '../cars/car-shapes';
import { CarSide } from '../cars/car-side';
import { Meets } from '../core/meets';
import type { FieldErrors, Pass } from '../core/models';
import { CAR_CATEGORIES, firstName, ledDay } from '../core/text';
import { isDemo } from '../core/transport';
import { PassCard, type Draft } from './pass-card';

/** Balcão de credenciais: o formulário de um lado e a credencial se formando do outro. */
@Component({
  selector: 'app-pass-desk',
  imports: [CarSide, PassCard, ReactiveFormsModule],
  templateUrl: './pass-desk.html',
  styleUrl: './pass-desk.css',
})
export class PassDesk {
  protected readonly meets = inject(Meets);
  protected readonly text = { firstName, ledDay };
  protected readonly isDemo = isDemo;
  protected readonly kinds = Object.entries(CAR_CATEGORIES) as Array<[Kind, string]>;

  protected readonly form = inject(NonNullableFormBuilder).group({
    attendeeName: '',
    email: '',
    needsCar: true,
    preferredCategory: null as Kind | null,
  });
  protected readonly errors = signal<FieldErrors>({});
  protected readonly busy = signal(false);

  private readonly typed = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });
  protected readonly draft = computed((): Draft => {
    const { attendeeName = '', needsCar = true, preferredCategory = null } = this.typed();
    return { name: attendeeName, needsCar, kind: preferredCategory };
  });

  /** Credencial aberta mostra o encontro dela. Rascunho mostra o que está escolhido no circuito. */
  protected readonly meet = computed(() => this.meets.pass()?.event ?? this.meets.selected());

  private readonly nameField = viewChild<ElementRef<HTMLInputElement>>('nameField');

  /** Chamado pelo "Quero ir" do cartaz. */
  begin(): void {
    this.meets.passId.set(null);
    // Espera o formulário voltar para a tela, se uma credencial estava aberta.
    setTimeout(() => {
      this.nameField()?.nativeElement.focus({ preventScroll: true });
      this.nameField()?.nativeElement.closest('section')?.scrollIntoView({ block: 'start', behavior: 'smooth' });
    });
  }

  protected fillExample(): void {
    const names = ['Marina Duarte', 'Tomás Rocha', 'Joana Prado', 'Leonardo Alves', 'Beatriz Nunes', 'Caio Moraes'];
    const name = names[Math.floor(Math.random() * names.length)];
    const code = Math.random().toString(36).slice(2, 6);
    this.form.patchValue({ attendeeName: name, email: `${firstName(name).normalize('NFD').replace(/\p{M}/gu, '').toLowerCase()}.${code}@exemplo.com` });
    this.errors.set({});
  }

  protected async submit(): Promise<void> {
    const meet = this.meets.selected();
    const request = this.form.getRawValue();
    const found: FieldErrors = {};
    if (request.attendeeName.trim().length < 3) found['attendeeName'] = 'Escreva pelo menos três letras.';
    if (!/^\S+@\S+\.\S+$/.test(request.email.trim())) found['email'] = 'Confira o e-mail.';
    this.errors.set(found);
    if (!meet || Object.keys(found).length > 0) return;

    this.busy.set(true);
    const answer = await this.meets.join(meet, { ...request, preferredCategory: request.needsCar ? request.preferredCategory : null });
    this.busy.set(false);
    if (answer.ok) this.form.patchValue({ attendeeName: '', email: '' });
    else this.errors.set(answer.errors);
  }

  protected open(pass: Pass): void {
    this.meets.passId.set(pass.id);
    this.meets.selectedId.set(pass.eventId);
  }
}
