import { DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Icone } from '../core/icone';
import { Etape, LIBELLES_STATUT, Livrable, Observation, Reunion, Stage, aujourdhui, progression } from '../core/models';
import { initiales, teinte } from '../core/tableau';
import { ToastService } from '../core/toast.service';

/** Un stage accompagné des éléments de suivi affichés sur l'accueil. */
interface Suivi { stage: Stage; etapes: Etape[]; reunions: Reunion[]; observations: Observation[]; livrables: Livrable[]; avancement: number; }

/** Accueil de l'enseignant (ses étudiants) et de l'étudiant (son stage). */
@Component({
  selector: 'app-accueil',
  imports: [RouterLink, DatePipe, Icone],
  templateUrl: './accueil.html'
})
export class Accueil implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);
  auth = inject(AuthService);

  libelles = LIBELLES_STATUT;
  initiales = initiales;
  teinte = teinte;
  suivis: Suivi[] = [];
  charge = false;
  erreur = '';

  ngOnInit() { this.charger(); }

  async charger() {
    try {
      const stages = await this.api.get<Stage[]>('/stages');
      this.suivis = await Promise.all(stages.map(s => this.completer(s)));
    } catch (e) { this.erreur = messageErreur(e); }
    this.charge = true;
  }

  private async completer(stage: Stage): Promise<Suivi> {
    const base = `/stages/${stage.id}`;
    const [etapes, reunions, observations, livrables] = await Promise.all([
      this.api.get<Etape[]>(base + '/etapes'),
      this.api.get<Reunion[]>(base + '/reunions'),
      this.api.get<Observation[]>(base + '/observations'),
      this.api.get<Livrable[]>(base + '/livrables')
    ]);
    return { stage, etapes, reunions, observations, livrables, avancement: progression(etapes) };
  }

  get nom(): string {
    const s = this.suivis[0]?.stage;
    return (this.auth.a('ENSEIGNANT') ? s?.enseignant : s?.etudiant) ?? this.auth.utilisateur()!.username;
  }

  get aValider() {
    return this.suivis.flatMap(s => s.etapes.filter(e => !e.validee).map(etape => ({ etape, stage: s.stage })));
  }

  get prochaines() {
    return this.suivis.flatMap(s => s.reunions.filter(r => r.date >= aujourdhui()).map(reunion => ({ reunion, stage: s.stage })))
      .sort((a, b) => a.reunion.date.localeCompare(b.reunion.date)).slice(0, 4);
  }

  get cartes() {
    return [
      { label: 'Étudiants encadrés', icone: 'etudiants', teinte: '#6366f1', valeur: new Set(this.suivis.map(s => s.stage.etudiantId)).size },
      { label: 'Stages en cours', icone: 'stages', teinte: '#10b981', valeur: this.suivis.filter(s => s.stage.statut === 'EN_COURS').length },
      { label: 'Étapes à valider', icone: 'valider', teinte: '#f59e0b', valeur: this.aValider.length },
      { label: 'Réunions à venir', icone: 'reunions', teinte: '#ec4899', valeur: this.suivis.flatMap(s => s.reunions).filter(r => r.date >= aujourdhui()).length }
    ];
  }

  /** Raccourcis de l'étudiant vers les onglets de son suivi. */
  raccourcis(s: Suivi) {
    return [
      { label: 'Étapes déclarées', icone: 'valider', teinte: '#6366f1', valeur: s.etapes.length, onglet: 'etapes' },
      { label: 'Livrables déposés', icone: 'livrables', teinte: '#10b981', valeur: s.livrables.length, onglet: 'livrables' },
      { label: 'Observations reçues', icone: 'observations', teinte: '#f59e0b', valeur: s.observations.length, onglet: 'observations' },
      { label: 'Réunions', icone: 'reunions', teinte: '#ec4899', valeur: s.reunions.length, onglet: 'reunions' }
    ];
  }

  derniere(s: Suivi): Observation | undefined {
    return [...s.observations].sort((a, b) => b.id - a.id)[0];
  }

  prochaine(s: Suivi): Reunion | undefined {
    return s.reunions.filter(r => r.date >= aujourdhui()).sort((a, b) => a.date.localeCompare(b.date))[0];
  }

  /** Part de la période du stage déjà écoulée, de 0 à 100. */
  temps(s: Stage): number {
    const debut = Date.parse(s.dateDebut), fin = Date.parse(s.dateFin), jour = Date.parse(aujourdhui());
    if (fin <= debut) return jour >= fin ? 100 : 0;
    return Math.round(Math.min(1, Math.max(0, (jour - debut) / (fin - debut))) * 100);
  }

  async valider(e: Etape) {
    try {
      this.erreur = '';
      await this.api.put(`/etapes/${e.id}/valider`, {});
      this.toast.afficher('Étape validée');
      await this.charger();
    } catch (err) { this.erreur = messageErreur(err); }
  }
}
