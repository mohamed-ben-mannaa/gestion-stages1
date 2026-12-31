import { Injectable, signal } from '@angular/core';

/** Petite notification de confirmation, affichée quelques secondes. */
@Injectable({ providedIn: 'root' })
export class ToastService {
  message = signal('');
  private minuteur?: ReturnType<typeof setTimeout>;

  afficher(texte: string) {
    this.message.set(texte);
    clearTimeout(this.minuteur);
    this.minuteur = setTimeout(() => this.message.set(''), 2800);
  }
}
