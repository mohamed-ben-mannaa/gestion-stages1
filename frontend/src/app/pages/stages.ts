import { DatePipe } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Icone } from '../core/icone';
import { LIBELLES_STATUT, Stage } from '../core/models';
import { EnteteTri, Pagination, Tableau, initiales, teinte } from '../core/tableau';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-stages',
  imports: [FormsModule, RouterLink, DatePipe, Icone, EnteteTri, Pagination],
  host: { '(document:keydown.escape)': 'form = null' },
  templateUrl: './stages.html'
})
export class Stages implements OnInit {
  private api = inject(ApiService);
  auth = inject(AuthService);

  private toast = inject(ToastService);

  t = new Tableau(() => ['sujet', 'etudiant', 'entreprise', 'enseignant']);
  statut = '';
  libelles = LIBELLES_STATUT;
  teinte = teinte;
  initiales = initiales;
  etudiants: any[] = [];
  enseignants: any[] = [];
  entreprises: any[] = [];
  statuts = ['EN_COURS', 'TERMINE', 'ANNULE'];
  form: any = null;
  erreur = '';

  ngOnInit() { this.charger(); }

  async charger() {
    try {
      this.t.lignes = await this.api.get<Stage[]>('/stages');
      if (this.auth.a('ADMIN')) {
        [this.etudiants, this.enseignants, this.entreprises] = await Promise.all(
          ['/etudiants', '/enseignants', '/entreprises'].map(u => this.api.get<any[]>(u)));
      }
    } catch (e) { this.erreur = messageErreur(e); }
  }

  choisir(statut: string) {
    this.statut = statut;
    this.t.filtrer(statut ? s => s.statut === statut : null);
  }

  nombre(statut: string) { return this.t.lignes.filter(s => s.statut === statut).length; }

  editer(s?: Stage) {
    this.erreur = '';
    this.form = s ? { ...s } : { statut: 'EN_COURS', enseignantId: null };
  }

  async enregistrer() {
    try {
      await (this.form.id ? this.api.put(`/stages/${this.form.id}`, this.form) : this.api.post('/stages', this.form));
      this.form = null;
      this.toast.afficher('Stage enregistré');
      this.erreur = '';
      await this.charger();
    } catch (e) { this.erreur = messageErreur(e); }
  }

  async supprimer(id: number) {
    if (!confirm('Supprimer ce stage et son suivi ?')) return;
    try {
      await this.api.supprimer(`/stages/${id}`);
      this.toast.afficher('Stage supprimé');
      await this.charger();
    } catch (e) { this.erreur = messageErreur(e); }
  }
}
