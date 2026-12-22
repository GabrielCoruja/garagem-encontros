import { Component, computed, input } from '@angular/core';
import { type Kind, outline, SHAPES } from './car-shapes';

const PAINT: Record<string, [light: string, base: string, shade: string]> = {
  red: ['#ff9d89', '#e23a24', '#7d1408'],
  gray: ['#ffffff', '#c3cbdc', '#69739a'],
  blue: ['#a9cbff', '#3f7ff5', '#10307f'],
  green: ['#a2d6ca', '#3d8a7e', '#123d39'],
};

/** Um carro visto de lado, dentro de um SVG com viewBox 0 0 640 236. Vários podem ficar na mesma página. */
@Component({
  selector: '[appCarSide]',
  template: `
    <svg:defs>
      <svg:linearGradient [attr.id]="'car-paint-' + color()" x1="0" y1="0" x2="0" y2="1">
        <svg:stop offset="0" [attr.stop-color]="paint()[0]" /><svg:stop offset=".34" [attr.stop-color]="paint()[1]" />
        <svg:stop offset=".6" [attr.stop-color]="paint()[1]" /><svg:stop offset="1" [attr.stop-color]="paint()[2]" />
      </svg:linearGradient>
      <svg:linearGradient id="car-glass" x1="0" y1="0" x2="0" y2="1"><svg:stop offset="0" stop-color="#4a5fa8" /><svg:stop offset=".5" stop-color="#131b3d" /><svg:stop offset="1" stop-color="#05070f" /></svg:linearGradient>
      <svg:linearGradient id="car-steel" x1="0" y1="0" x2="0" y2="1"><svg:stop offset="0" stop-color="#ffffff" /><svg:stop offset="1" stop-color="#7b86ab" /></svg:linearGradient>
      <svg:clipPath [attr.id]="'car-body-' + kind()"><svg:path [attr.d]="body()" /></svg:clipPath>
    </svg:defs>
    @for (x of [shape().rear, shape().front]; track x) {
      <svg:path [attr.d]="'M' + (x - 49) + ' 188A49 49 0 0 1 ' + (x + 49) + ' 188Z'" fill="#05070f" />
    }
    <svg:path [attr.d]="body()" [attr.fill]="'url(#car-paint-' + color() + ')'" />
    <svg:g [attr.clip-path]="'url(#car-body-' + kind() + ')'">
      @if (kind() === 'van') {
        <svg:path d="M0 0H640V112H0Z" fill="#f1f3f9" fill-opacity=".92" />
        <svg:path d="M0 112H640" stroke="#aab4cf" stroke-width="5" />
      }
      <!-- Reflexo na linha da cintura e sombra embaixo -->
      <svg:path d="M0 126C200 116 440 118 640 136V142C440 126 200 124 0 134Z" fill="#fff" fill-opacity=".4" />
      <svg:path d="M0 166H640V200H0Z" fill="#05070f" fill-opacity=".34" />
    </svg:g>
    @for (window of shape().glass; track window) {
      <svg:path [attr.d]="window" fill="url(#car-glass)" stroke="#eceff6" stroke-opacity=".55" stroke-width="2.4" stroke-linejoin="round" />
    }
    <svg:path [attr.d]="shape().seams" fill="none" stroke="#05070f" stroke-opacity=".4" stroke-width="2" stroke-linejoin="round" />
    <svg:rect [attr.x]="shape().front - 206" y="128" width="26" height="5" rx="2.5" fill="url(#car-steel)" />
    <svg:rect [attr.x]="shape().tail[0]" [attr.y]="shape().tail[1]" width="9" height="24" rx="4" fill="#ff4326" />
    <svg:ellipse [attr.cx]="shape().lamp[0]" [attr.cy]="shape().lamp[1]" rx="9" ry="14" fill="url(#car-steel)" />
    <svg:ellipse [attr.cx]="shape().lamp[0] + 1.6" [attr.cy]="shape().lamp[1]" rx="6" ry="10.5" fill="#f6f9ff" />
    <!-- Tomada de recarga -->
    <svg:circle [attr.cx]="shape().rear + 4" cy="124" r="6.4" fill="#05070f" /><svg:circle [attr.cx]="shape().rear + 4" cy="124" r="3" fill="#7db6ff" />
    @for (x of [shape().rear, shape().front]; track x) {
      <svg:g class="wheel" [attr.transform]="'translate(' + x + ' 190)'">
        <svg:g class="wheel__drop">
          <svg:circle r="40" fill="#05070f" /><svg:circle r="39" fill="none" stroke="#39457a" stroke-width="1.6" />
          <svg:g class="wheel__spin">
            <svg:circle r="27" fill="url(#car-steel)" /><svg:circle r="23" fill="#0b1024" />
            @for (angle of [0, 72, 144, 216, 288]; track angle) {
              <svg:path d="M-4.5 -5L-6.5 -24H6.5L4.5 -5Z" fill="url(#car-steel)" [attr.transform]="'rotate(' + angle + ')'" />
            }
            <svg:circle r="7.5" fill="#ffa51f" /><svg:circle r="3" fill="#05070f" />
          </svg:g>
        </svg:g>
      </svg:g>
    }
  `,
})
export class CarSide {
  readonly kind = input.required<Kind>();
  readonly color = input('gray');
  protected readonly shape = computed(() => SHAPES[this.kind()]);
  protected readonly body = computed(() => outline(this.shape()));
  protected readonly paint = computed(() => PAINT[this.color()]);
}
