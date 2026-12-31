import { Routes } from '@angular/router';
import { admin, connecte, personnel } from './core/guards';
import { Accueil } from './pages/accueil';
import { Crud } from './pages/crud';
import { Login } from './pages/login';
import { Dashboard } from './pages/dashboard';
import { Stages } from './pages/stages';
import { Suivi } from './pages/suivi';

const nomPrenom = [
  { nom: 'nom', label: 'Nom', identite: true }, { nom: 'prenom', label: 'Prénom', identite: true },
  { nom: 'email', label: 'Email', type: 'email', identite: true }
];
const motDePasse = { nom: 'motDePasse', label: 'Mot de passe (vide = inchangé)', type: 'password', secret: true };

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'accueil', component: Accueil, canActivate: [personnel] },
  { path: 'stages', component: Stages, canActivate: [connecte] },
  { path: 'stages/:id', component: Suivi, canActivate: [connecte] },
  {
    path: 'etudiants', component: Crud, canActivate: [admin],
    data: { titre: 'Étudiants', url: '/etudiants', champs: [...nomPrenom, { nom: 'filiere', label: 'Filière', puce: true }, motDePasse] }
  },
  {
    path: 'enseignants', component: Crud, canActivate: [admin],
    data: { titre: 'Enseignants', url: '/enseignants', champs: [...nomPrenom, { nom: 'specialite', label: 'Spécialité', puce: true }, motDePasse] }
  },
  {
    path: 'entreprises', component: Crud, canActivate: [admin],
    data: {
      titre: 'Entreprises', url: '/entreprises', champs: [
        { nom: 'nom', label: 'Nom', identite: true }, { nom: 'adresse', label: 'Adresse' }, { nom: 'secteur', label: 'Secteur', puce: true },
        { nom: 'emailContact', label: 'Email de contact', type: 'email', facultatif: true, identite: true }
      ]
    }
  },
  { path: 'tableau-de-bord', component: Dashboard, canActivate: [admin] },
  { path: 'statistiques', redirectTo: 'tableau-de-bord' },
  { path: '**', redirectTo: 'accueil' }
];
