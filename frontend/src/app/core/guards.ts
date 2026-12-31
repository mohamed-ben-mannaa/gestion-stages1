import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const connecte: CanActivateFn = () =>
  inject(AuthService).utilisateur() ? true : inject(Router).createUrlTree(['/login']);

/** Accueil enseignant / étudiant ; l'administrateur a son propre tableau de bord. */
export const personnel: CanActivateFn = () => {
  const auth = inject(AuthService);
  if (!auth.utilisateur()) return inject(Router).createUrlTree(['/login']);
  return auth.a('ADMIN') ? inject(Router).createUrlTree(['/tableau-de-bord']) : true;
};

export const admin: CanActivateFn = () =>
  inject(AuthService).a('ADMIN') ? true : inject(Router).createUrlTree(['/login']);
