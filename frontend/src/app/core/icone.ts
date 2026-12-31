import { Component, input } from '@angular/core';

const TRACES: Record<string, string> = {
  accueil: 'M3 13h8V3H3v10Zm0 8h8v-6H3v6Zm10 0h8V11h-8v10Zm0-18v6h8V3h-8Z',
  stages: 'M9 6V4h6v2M3 7h18v13H3V7Zm0 6h18',
  etudiants: 'M22 9 12 4 2 9l10 5 10-5ZM6 11.5V16c0 1.7 2.7 3 6 3s6-1.3 6-3v-4.5M22 9v6',
  enseignants: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8Zm-8 9a8 8 0 0 1 16 0',
  entreprises: 'M4 21V4h11v17M15 9h5v12M2 21h20M8 8h3M8 12h3M8 16h3',
  voir: 'M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12Zm10 3a3 3 0 1 0 0-6 3 3 0 0 0 0 6Z',
  modifier: 'M4 20h4L19 9l-4-4L4 16v4Zm9-13 4 4',
  supprimer: 'M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v5M14 11v5',
  recherche: 'M11 18a7 7 0 1 0 0-14 7 7 0 0 0 0 14Zm5-2 5 5',
  valider: 'M4 12.5 9.5 18 20 6.5',
  reunions: 'M4 6h16v14H4V6Zm0 5h16M8 3v5M16 3v5',
  observations: 'M4 5h16v11H10l-5 4v-4H4V5Zm4 4h8M8 12h5',
  livrables: 'M6 3h8l5 5v13H6V3Zm8 0v5h5M9 13h7M9 17h5',
  sortie: 'M9 4H4v16h5M16 8l4 4-4 4M20 12H9'
};

/** Icônes SVG intégrées : aucune bibliothèque ni police externe. */
@Component({
  selector: 'app-icone',
  template: `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"
    stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path [attr.d]="trace[nom()]" /></svg>`,
  styles: ':host { display: inline-flex; }'
})
export class Icone {
  nom = input.required<string>();
  trace = TRACES;
}
