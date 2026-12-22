import { Component, computed, type ElementRef, inject, signal, viewChild } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Meets } from '../core/meets';
import type { FieldErrors } from '../core/models';

/** Marca um encontro novo ou muda um que já existe. */
@Component({
  selector: 'app-editor',
  imports: [ReactiveFormsModule],
  templateUrl: './editor.html',
  styleUrl: './editor.css',
})
export class Editor {
  protected readonly meets = inject(Meets);
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  private readonly id = signal<number | null>(null);
  protected readonly editing = computed(() => this.meets.season().find((meet) => meet.id === this.id()));
  protected readonly errors = signal<FieldErrors>({});
  protected readonly busy = signal(false);
  protected readonly chosen = signal<ReadonlySet<number>>(new Set());

  protected readonly form = inject(NonNullableFormBuilder).group({ name: '', description: '', eventDate: '', location: '', capacity: 40 });

  open(id: number | null): void {
    this.id.set(id);
    this.errors.set({});
    this.meets.notice.set(null);
    const meet = this.editing();
    this.chosen.set(new Set(meet?.categories.map((category) => category.id)));
    this.form.reset(meet && { ...meet, eventDate: meet.eventDate.slice(0, 16) });
    this.dialog().nativeElement.showModal();
  }

  protected close(): void {
    this.dialog().nativeElement.close();
  }

  protected toggle(category: number): void {
    this.chosen.update((now) => {
      const next = new Set(now);
      if (!next.delete(category)) next.add(category);
      return next;
    });
  }

  protected async submit(): Promise<void> {
    const { eventDate, capacity, ...rest } = this.form.getRawValue();
    this.busy.set(true);
    const answer = await this.meets.save({
      ...rest,
      eventDate: eventDate && `${eventDate}:00`,
      capacity: Number(capacity),
      categoryIds: [...this.chosen()],
    }, this.editing()?.id);
    this.busy.set(false);
    if (answer.ok) this.close();
    else this.errors.set(answer.errors);
  }
}
