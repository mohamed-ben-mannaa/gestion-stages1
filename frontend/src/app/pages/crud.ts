import { Component, OnInit, inject, input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, messageErreur } from '../core/api.service';
import { Icone } from '../core/icone';
import { EnteteTri, Pagination, Tableau, initiales, teinte } from '../core/tableau';
import { ToastService } from '../core/toast.service';

export interface Champ { nom: string; label: string; type?: string; secret?: boolean; facultatif?: boolean; identite?: boolean; puce?: boolean; }

/** Liste + formulaire génériques, réutilisés pour les étudiants, enseignants et entreprises. */
@Component({
  selector: 'app-crud',
  imports: [FormsModule, Icone, EnteteTri, Pagination],
  host: { '(document:keydown.escape)': 'element = null' },
  template: `
    <div class="entete">
      <div><h2>{{ titre() }}</h2><p class="sous-titre">{{ t.lignes.length }} enregistrement(s)</p></div>
      <div class="outils">
        <label class="recherche"><app-icone nom="recherche" /><input class="form-control" [(ngModel)]="t.recherche" placeholder="Rechercher…" aria-label="Rechercher"></label>
        <button class="btn btn-primary" (click)="editer({})">+ Ajouter</button>
      </div>
    </div>
    @if (erreur && !element) { <div class="alert alert-danger">{{ erreur }}</div> }

    <div class="carte tableau">
      <table class="tab">
        <thead><tr>
          <th [appTri]="'nom'" [tableau]="t">Nom</th>
          @for (c of colonnes; track c.nom) { <th [appTri]="c.nom" [tableau]="t">{{ c.label }}</th> }
          <th class="droite">Actions</th>
        </tr></thead>
        <tbody>
          @for (x of t.visibles; track x['id']; let i = $index) {
            <tr class="ligne" [style.animation-delay.ms]="i * 40">
              <td>
                <span class="personne">
                  <span class="avatar" [style.background]="teinte(nomComplet(x))">{{ initiales(nomComplet(x)) }}</span>
                  <span><b>{{ nomComplet(x) }}</b><small>{{ x['email'] ?? x['emailContact'] }}</small></span>
                </span>
              </td>
              @for (c of colonnes; track c.nom) {
                <td [attr.data-label]="c.label">
                  @if (c.puce) { <span class="puce">{{ x[c.nom] }}</span> } @else { {{ x[c.nom] }} }
                </td>
              }
              <td class="droite">
                <button class="icone-btn" (click)="editer(x)" title="Modifier" [attr.aria-label]="'Modifier ' + nomComplet(x)"><app-icone nom="modifier" /></button>
                <button class="icone-btn danger" (click)="supprimer(x['id'])" title="Supprimer" [attr.aria-label]="'Supprimer ' + nomComplet(x)"><app-icone nom="supprimer" /></button>
              </td>
            </tr>
          } @empty {
            <tr><td class="vide" [attr.colspan]="colonnes.length + 2">Aucun résultat.</td></tr>
          }
        </tbody>
      </table>
      <app-pagination [tableau]="t" />
    </div>

    @if (element) {
      <div class="voile" (click)="element = null"></div>
      <div class="tiroir" role="dialog" [attr.aria-label]="titre()">
        <h3>{{ element['id'] ? 'Modifier' : 'Ajouter' }} · {{ titre() }}</h3>
        @if (erreur) { <div class="alert alert-danger">{{ erreur }}</div> }
        <form #f="ngForm" (ngSubmit)="enregistrer()">
          @for (c of champs(); track c.nom) {
            <div class="form-group"><label>{{ c.label }}</label>
              <input class="form-control" [type]="c.type ?? 'text'" [name]="c.nom" [(ngModel)]="element[c.nom]"
                [required]="!c.facultatif && !(c.secret && element['id'])"></div>
          }
          <div class="pied">
            <button class="btn btn-primary" [disabled]="f.invalid">Enregistrer</button>
            <button type="button" class="btn btn-default" (click)="element = null">Annuler</button>
          </div>
        </form>
      </div>
    }`
})
export class Crud implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);
  titre = input.required<string>();
  url = input.required<string>();
  champs = input.required<Champ[]>();

  t = new Tableau(() => this.champs().filter(c => !c.secret).map(c => c.nom));
  teinte = teinte;
  initiales = initiales;
  element: any = null;
  erreur = '';

  /** Le nom et l'email sont regroupés dans la première colonne. */
  get colonnes() { return this.champs().filter(c => !c.secret && !c.identite); }

  nomComplet(x: any): string { return [x.prenom, x.nom].filter(Boolean).join(' '); }

  ngOnInit() { this.charger(); }

  editer(x: any) { this.element = { ...x }; this.erreur = ''; }

  async charger() {
    try {
      this.t.lignes = await this.api.get<any[]>(this.url());
    } catch (e) { this.erreur = messageErreur(e); }
  }

  async enregistrer() {
    try {
      const id = this.element.id;
      await (id ? this.api.put(`${this.url()}/${id}`, this.element) : this.api.post(this.url(), this.element));
      this.element = null;
      this.erreur = '';
      this.toast.afficher('Enregistrement réussi');
      await this.charger();
    } catch (e) { this.erreur = messageErreur(e); }
  }

  async supprimer(id: number) {
    if (!confirm('Confirmer la suppression ?')) return;
    try {
      await this.api.supprimer(`${this.url()}/${id}`);
      this.erreur = '';
      this.toast.afficher('Suppression réussie');
      await this.charger();
    } catch (e) { this.erreur = messageErreur(e); }
  }
}
