import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../core/api.service';
import { Icone } from '../core/icone';
import { LIBELLES_STATUT, Stage, Statistiques } from '../core/models';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, Icone],
  template: `
    <div class="entete">
      <div><h2>Tableau de bord</h2><p class="sous-titre">Vue d'ensemble des stages</p></div>
      <a class="btn btn-primary" routerLink="/stages">Gérer les stages</a>
    </div>
    @if (erreur()) { <div class="alert alert-danger">{{ erreur() }}</div> }

    <div class="indicateurs">
      @for (c of cartes; track c.lien; let i = $index) {
        <a class="carte indicateur" [routerLink]="c.lien" [style.--teinte]="c.teinte" [style.animation-delay.ms]="i * 90">
          <span class="picto"><app-icone [nom]="c.icone" /></span>
          <strong>{{ compteurs()[i] }}</strong>
          <span class="sous-titre">{{ c.label }}</span>
        </a>
      }
    </div>

    <div class="grille">
      <section class="carte bloc">
        <h3>Répartition par statut</h3>
        <div class="anneau" [style.background]="degrade()">
          <div class="anneau-centre">{{ total() }}<small>stages</small></div>
        </div>
        @for (s of statuts(); track s.label) {
          <div class="legende"><span><i [style.background]="s.couleur"></i>{{ s.label }}</span><b>{{ s.valeur }}</b></div>
        }
        <div class="legende sous-titre"><span>Sans encadrant</span><b>{{ sansEncadrant() }}</b></div>
      </section>

      <section class="carte bloc">
        <h3>Stages par entreprise</h3>
        @for (e of parEntreprise(); track e.nom) {
          <div class="barre">
            <div class="etiquette"><span>{{ e.nom }}</span><span>{{ e.valeur }}</span></div>
            <div class="piste"><span [style.width.%]="e.part"></span></div>
          </div>
        } @empty { <p class="sous-titre">Aucune donnée pour le moment.</p> }

        <h3>Derniers stages</h3>
        @for (s of recents(); track s.id) {
          <div class="legende">
            <a [routerLink]="['/stages', s.id]">{{ s.sujet }}</a>
            <span class="badge-statut {{ s.statut }}">{{ libelles[s.statut] }}</span>
          </div>
        }
      </section>
    </div>`
})
export class Dashboard implements OnInit {
  private api = inject(ApiService);

  cartes = [
    { label: 'Stages', icone: 'stages', lien: '/stages', teinte: '#6366f1' },
    { label: 'Étudiants', icone: 'etudiants', lien: '/etudiants', teinte: '#10b981' },
    { label: 'Enseignants', icone: 'enseignants', lien: '/enseignants', teinte: '#f59e0b' },
    { label: 'Entreprises', icone: 'entreprises', lien: '/entreprises', teinte: '#ec4899' }
  ];
  libelles = LIBELLES_STATUT;
  compteurs = signal([0, 0, 0, 0]);
  stats = signal<Statistiques | null>(null);
  recents = signal<Stage[]>([]);
  erreur = signal('');

  total = computed(() => this.stats()?.globales['Total des stages'] ?? 0);
  sansEncadrant = computed(() => this.stats()?.globales['Stages sans encadrant'] ?? 0);
  statuts = computed(() => [
    { label: 'En cours', cle: 'Stages EN_COURS', couleur: '#6366f1' },
    { label: 'Terminés', cle: 'Stages TERMINE', couleur: '#10b981' },
    { label: 'Annulés', cle: 'Stages ANNULE', couleur: '#ef4444' }
  ].map(s => ({ ...s, valeur: this.stats()?.globales[s.cle] ?? 0 })));

  /** Anneau dessiné en CSS : une portion par statut. */
  degrade = computed(() => {
    const total = this.total();
    if (!total) return '#eef0f8';
    let debut = 0;
    const parts = this.statuts().map(s => {
      const fin = debut + s.valeur / total * 100;
      const part = `${s.couleur} ${debut}% ${fin}%`;
      debut = fin;
      return part;
    });
    return `conic-gradient(${parts.join(', ')})`;
  });

  parEntreprise = computed(() => {
    const lignes = Object.entries(this.stats()?.parEntreprise ?? {});
    const max = Math.max(1, ...lignes.map(([, v]) => v));
    return lignes.map(([nom, valeur]) => ({ nom, valeur, part: valeur / max * 100 }));
  });

  async ngOnInit() {
    try {
      const [stats, stages, etudiants, enseignants, entreprises] = await Promise.all([
        this.api.get<Statistiques>('/statistiques'),
        this.api.get<Stage[]>('/stages'),
        this.api.get<unknown[]>('/etudiants'),
        this.api.get<unknown[]>('/enseignants'),
        this.api.get<unknown[]>('/entreprises')
      ]);
      this.stats.set(stats);
      this.recents.set([...stages].sort((a, b) => b.id - a.id).slice(0, 4));
      this.animer([stages.length, etudiants.length, enseignants.length, entreprises.length]);
    } catch (e) { this.erreur.set(messageErreur(e)); }
  }

  /** Fait défiler les chiffres de 0 jusqu'à leur valeur. */
  private animer(cibles: number[]) {
    if (matchMedia('(prefers-reduced-motion: reduce)').matches) {
      this.compteurs.set(cibles);
      return;
    }
    const depart = performance.now();
    const pas = (maintenant: number) => {
      const t = Math.min(1, (maintenant - depart) / 900);
      this.compteurs.set(cibles.map(c => Math.round(c * (1 - Math.pow(1 - t, 3)))));
      if (t < 1) requestAnimationFrame(pas);
    };
    requestAnimationFrame(pas);
    // secours : les navigateurs suspendent l'animation dans un onglet caché
    setTimeout(() => this.compteurs.set(cibles), 1200);
  }
}
