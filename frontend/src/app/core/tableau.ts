import { Component, input } from '@angular/core';

/** Recherche, filtre, tri et pagination d'une liste, partagés par tous les tableaux. */
export class Tableau {
  private _lignes: any[] = [];
  private _recherche = '';
  private _filtre: ((x: any) => boolean) | null = null;
  tri = '';
  sens = 1;
  page = 1;
  taille = 8;

  /** champs : propriétés dans lesquelles la recherche s'effectue. */
  constructor(private champs: () => string[]) {}

  get lignes() { return this._lignes; }
  set lignes(v: any[]) { this._lignes = v; }

  get recherche() { return this._recherche; }
  set recherche(v: string) { this._recherche = v; this.page = 1; }

  filtrer(f: ((x: any) => boolean) | null) { this._filtre = f; this.page = 1; }

  trier(champ: string) {
    this.sens = this.tri === champ ? -this.sens : 1;
    this.tri = champ;
  }

  get resultats(): any[] {
    const q = this._recherche.trim().toLowerCase();
    const r = this._lignes.filter(x => (!this._filtre || this._filtre(x))
      && (!q || this.champs().some(c => String(x[c] ?? '').toLowerCase().includes(q))));
    if (!this.tri) return r;
    return r.sort((a, b) => this.sens * String(a[this.tri] ?? '').localeCompare(String(b[this.tri] ?? ''), 'fr', { numeric: true }));
  }

  get pages() { return Math.max(1, Math.ceil(this.resultats.length / this.taille)); }
  /** Page réellement affichée (la dernière peut disparaître après une suppression). */
  get courante() { return Math.min(this.page, this.pages); }
  get visibles() { return this.resultats.slice((this.courante - 1) * this.taille, this.courante * this.taille); }
}

/** En-tête de colonne cliquable : <th [appTri]="'nom'" [tableau]="t">Nom</th> */
@Component({
  selector: 'th[appTri]',
  host: { '[attr.aria-sort]': "tableau().tri !== appTri() ? 'none' : tableau().sens > 0 ? 'ascending' : 'descending'" },
  template: `<button type="button" class="tri" [class.actif]="tableau().tri === appTri()" (click)="tableau().trier(appTri())">
    <ng-content /><span class="fleche" [class.inverse]="tableau().tri === appTri() && tableau().sens < 0">↑</span></button>`
})
export class EnteteTri {
  appTri = input.required<string>();
  tableau = input.required<Tableau>();
}

@Component({
  selector: 'app-pagination',
  template: `
    @let t = tableau();
    <div class="pagination-bas">
      <span>{{ t.resultats.length }} résultat(s)</span>
      @if (t.pages > 1) {
        <nav aria-label="Pagination">
          <button type="button" [disabled]="t.courante === 1" (click)="t.page = t.courante - 1" aria-label="Page précédente">‹</button>
          <span>Page {{ t.courante }} / {{ t.pages }}</span>
          <button type="button" [disabled]="t.courante === t.pages" (click)="t.page = t.courante + 1" aria-label="Page suivante">›</button>
        </nav>
      }
    </div>`
})
export class Pagination {
  tableau = input.required<Tableau>();
}

/** Couleur d'avatar stable pour un même texte. */
export function teinte(texte: string): string {
  let h = 0;
  for (const c of texte) h = (h * 31 + c.charCodeAt(0)) % 360;
  return `linear-gradient(135deg, hsl(${h} 70% 58%), hsl(${(h + 40) % 360} 70% 48%))`;
}

export function initiales(texte: string): string {
  return texte.split(/\s+/).filter(Boolean).slice(0, 2).map(m => m[0]).join('').toUpperCase();
}
