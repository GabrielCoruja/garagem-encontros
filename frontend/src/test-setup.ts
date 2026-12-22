// O jsdom não tem matchMedia. Nos testes as animações ficam desligadas e a tela é larga.
window.matchMedia = ((query: string) => ({ matches: query.includes('reduced-motion') || query.includes('min-width'), addEventListener: () => undefined, removeEventListener: () => undefined })) as unknown as typeof window.matchMedia;
Element.prototype.scrollIntoView = () => undefined;
HTMLDialogElement.prototype.showModal ??= function showModal(this: HTMLDialogElement) { this.open = true; };
HTMLDialogElement.prototype.close ??= function close(this: HTMLDialogElement) { this.open = false; };
