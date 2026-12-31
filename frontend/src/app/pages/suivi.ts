import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, input } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Icone } from '../core/icone';
import { Etape, LIBELLES_STATUT, Livrable, Observation, Reunion, Stage, aujourdhui, progression } from '../core/models';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-suivi',
  imports: [FormsModule, RouterLink, DatePipe, Icone],
  host: { '(document:keydown.escape)': 'saisie = false' },
  templateUrl: './suivi.html'
})
export class Suivi implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);
  auth = inject(AuthService);
  id = input.required<string>();
  /** Onglet demandé dans l'URL : /stages/1?onglet=reunions */
  onglet = input<string>();

  /** cle : ressource de l'API ; role : seul rôle autorisé à ajouter. */
  onglets = [
    { cle: 'etapes', label: 'Progression', role: 'ETUDIANT', action: "Déclarer l'avancement", succes: 'Avancement déclaré' },
    { cle: 'livrables', label: 'Livrables', role: 'ETUDIANT', action: 'Déposer un livrable', succes: 'Livrable déposé' },
    { cle: 'observations', label: 'Observations', role: 'ENSEIGNANT', action: 'Ajouter une observation', succes: 'Observation ajoutée' },
    { cle: 'reunions', label: 'Réunions', role: 'ENSEIGNANT', action: 'Planifier une réunion', succes: 'Réunion planifiée' }
  ];
  actif = 'etapes';
  saisie = false;
  curseur = 0;

  libelles = LIBELLES_STATUT;
  jour = aujourdhui();
  stage: Stage | null = null;
  etapes: Etape[] = [];
  observations: Observation[] = [];
  reunions: Reunion[] = [];
  livrables: Livrable[] = [];
  erreur = '';

  get courant() { return this.onglets.find(o => o.cle === this.actif)!; }
  get avancement() { return progression(this.etapes); }

  nombre(cle: string): number {
    return ({ etapes: this.etapes, livrables: this.livrables, observations: this.observations, reunions: this.reunions } as Record<string, unknown[]>)[cle].length;
  }

  ngOnInit() {
    if (this.onglets.some(o => o.cle === this.onglet())) this.actif = this.onglet()!;
    this.charger();
  }

  async charger() {
    const base = `/stages/${this.id()}`;
    try {
      this.stage = await this.api.get<Stage>(base);
      [this.etapes, this.observations, this.reunions, this.livrables] = await Promise.all([
        this.api.get<Etape[]>(base + '/etapes'),
        this.api.get<Observation[]>(base + '/observations'),
        this.api.get<Reunion[]>(base + '/reunions'),
        this.api.get<Livrable[]>(base + '/livrables')
      ]);
      this.observations.sort((a, b) => b.id - a.id);
      this.reunions.sort((a, b) => b.date.localeCompare(a.date));
    } catch (e) { this.erreur = messageErreur(e); }
  }

  ouvrir() {
    this.erreur = '';
    this.curseur = this.avancement;
    this.saisie = true;
  }

  ajouter(f: NgForm) {
    const { cle, succes } = this.courant;
    return this.executer(async () => {
      await this.api.post(`/stages/${this.id()}/${cle}`, f.value);
      this.saisie = false;
    }, succes);
  }

  valider(etape: Etape) {
    return this.executer(() => this.api.put(`/etapes/${etape.id}/valider`, {}), 'Étape validée');
  }

  annuler(reunion: Reunion) {
    if (!confirm(`Supprimer la réunion « ${reunion.objet} » ?`)) return;
    return this.executer(() => this.api.supprimer(`/reunions/${reunion.id}`), 'Réunion supprimée');
  }

  private async executer(action: () => Promise<unknown>, succes: string) {
    try {
      this.erreur = '';
      await action();
      this.toast.afficher(succes);
      await this.charger();
    } catch (e) { this.erreur = messageErreur(e); }
  }
}
