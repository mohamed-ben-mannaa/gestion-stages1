import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { messageErreur } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Icone } from '../core/icone';

@Component({
  selector: 'app-login',
  imports: [FormsModule, Icone],
  template: `
    <div class="moderne">
      <div class="connexion">
        <span class="bulle un"></span><span class="bulle deux"></span><span class="bulle trois"></span>
        <div class="boite">
          <span class="logo"><app-icone nom="etudiants" /></span>
          <h2>Bon retour 👋</h2>
          <p class="sous-titre">Connectez-vous à la gestion des stages</p><br>
          @if (erreur) { <div class="alert alert-danger">{{ erreur }}</div> }
          <form (ngSubmit)="connecter()">
            <div class="form-group"><label>Utilisateur (email)</label>
              <input class="form-control" name="username" autocomplete="username" [(ngModel)]="username" required></div>
            <div class="form-group"><label>Mot de passe</label>
              <input class="form-control" type="password" name="password" autocomplete="current-password" [(ngModel)]="password" required></div>
            <button class="btn btn-primary" [disabled]="enCours">{{ enCours ? 'Connexion…' : 'Se connecter' }}</button>
          </form>
        </div>
      </div>
    </div>`
})
export class Login {
  private auth = inject(AuthService);
  username = '';
  password = '';
  erreur = '';
  enCours = false;

  async connecter() {
    this.enCours = true;
    this.erreur = '';
    try {
      await this.auth.connecter(this.username, this.password);
    } catch (e) {
      this.erreur = messageErreur(e);
    } finally {
      this.enCours = false;
    }
  }
}
