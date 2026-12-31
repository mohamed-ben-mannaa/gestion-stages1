import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { Icone } from './core/icone';
import { ToastService } from './core/toast.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Icone],
  templateUrl: './app.html'
})
export class App {
  auth = inject(AuthService);
  toast = inject(ToastService);

  menu = [
    { lien: '/accueil', label: 'Accueil', icone: 'accueil', roles: ['ENSEIGNANT', 'ETUDIANT'] },
    { lien: '/tableau-de-bord', label: 'Tableau de bord', icone: 'accueil', roles: ['ADMIN'] },
    { lien: '/stages', label: 'Stages', icone: 'stages', roles: ['ADMIN', 'ENSEIGNANT', 'ETUDIANT'] },
    { lien: '/etudiants', label: 'Étudiants', icone: 'etudiants', roles: ['ADMIN'] },
    { lien: '/enseignants', label: 'Enseignants', icone: 'enseignants', roles: ['ADMIN'] },
    { lien: '/entreprises', label: 'Entreprises', icone: 'entreprises', roles: ['ADMIN'] }
  ];
}
