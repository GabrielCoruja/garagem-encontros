import { Component } from '@angular/core';

/** O carro da coruja visto de cima, com a frente para o alto, em uma área de 100 por 200. Mesmas medidas do cupê da Locadora. */
@Component({
  selector: '[appCarTop]',
  template: `
    <svg:defs>
      <svg:linearGradient id="top-paint"><svg:stop offset="0" stop-color="#7f8bb0" /><svg:stop offset=".12" stop-color="#dfe4ef" /><svg:stop offset=".28" stop-color="#ffffff" /><svg:stop offset=".42" stop-color="#e6eaf4" /><svg:stop offset=".86" stop-color="#d3d9e8" /><svg:stop offset="1" stop-color="#7f8bb0" /></svg:linearGradient>
      <svg:linearGradient id="top-glass" x1="0" y1="0" x2="0" y2="1"><svg:stop offset="0" stop-color="#40549c" /><svg:stop offset=".2" stop-color="#101838" /><svg:stop offset="1" stop-color="#04060d" /></svg:linearGradient>
      <svg:linearGradient id="top-beam" x1="0" y1="1" x2="0" y2="0"><svg:stop offset="0" stop-color="#ffe2b4" stop-opacity=".8" /><svg:stop offset="1" stop-color="#ffb547" stop-opacity="0" /></svg:linearGradient>
    </svg:defs>
    <svg:path d="M20 16L-22 -190H122L80 16Z" fill="url(#top-beam)" />
    <svg:ellipse cx="50" cy="104" rx="50" ry="102" fill="#01020a" fill-opacity=".55" />
    @for (wheel of [[16.4, 44], [83.6, 44], [16.4, 155], [83.6, 155]]; track $index) {
      <svg:rect [attr.x]="wheel[0] - 5" [attr.y]="wheel[1] - 12" width="10" height="24" rx="4" fill="#05070f" stroke="#39457a" />
    }
    <svg:path d="M50 6.6C69.2 6.6 80.4 13.2 81 28.6C81.6 64.3 79.5 71.4 79.5 100S83.1 144 82.5 173.4C81.9 187.4 71.5 193.4 50 193.4C28.6 193.4 18.2 187.4 17.5 173.4C16.9 144 20.5 129.4 20.5 100S18.4 64.3 19 28.6C19.6 13.2 30.8 6.6 50 6.6Z" fill="#8e99bb" />
    <svg:path d="M50 9C71.1 9 83.3 15.6 84 31C84.6 65.5 87.5 72.4 87.5 100S86.1 142.6 85.5 171C84.8 185 73.4 191 50 191C26.6 191 15.2 185 14.5 171C13.9 142.6 12.5 128.4 12.5 100S15.4 65.5 16 31C16.7 15.6 28.9 9 50 9Z" fill="url(#top-paint)" />
    <svg:path d="M44.6 10V190M55.4 10V190" stroke="#ffa51f" stroke-width="5" />
    <svg:path d="M50 77C68.7 77 79.6 80.3 80.2 88C80.8 104 82.1 107.2 82.1 120S78.8 138 78.2 150C77.7 159.1 68.6 163 50 163C31.4 163 22.3 159.1 21.8 150C21.2 138 17.9 132 17.9 120S19.2 104 19.8 88C20.4 80.3 31.3 77 50 77Z" fill="url(#top-glass)" />
    <svg:path d="M50 101C66.5 101 76 103.1 76.5 108C77.1 112.5 77 113.4 77 117S75.7 122.4 75.1 126C74.6 130.9 66.5 133 50 133C33.5 133 25.4 130.9 24.9 126C24.3 122.4 23.1 120.6 23.1 117S22.9 112.5 23.5 108C24 103.1 33.5 101 50 101Z" fill="url(#top-paint)" />
    <!-- Os olhos da coruja no teto -->
    <svg:circle cx="42" cy="117" r="6.4" fill="#ffa51f" /><svg:circle cx="58" cy="117" r="6.4" fill="#ffa51f" /><svg:circle cx="42" cy="117" r="2.6" fill="#05070f" /><svg:circle cx="58" cy="117" r="2.6" fill="#05070f" />
    <svg:circle cx="25.5" cy="17.6" r="5" fill="#0a1026" /><svg:circle cx="25.5" cy="17.6" r="3.6" fill="#fff6e4" /><svg:circle cx="74.5" cy="17.6" r="5" fill="#0a1026" /><svg:circle cx="74.5" cy="17.6" r="3.6" fill="#fff6e4" />
    <svg:path d="M22 184Q26 187 35 187.4M78 184Q74 187 65 187.4" stroke="#ff4326" stroke-width="3.4" stroke-linecap="round" fill="none" />
  `,
})
export class CarTop {}
