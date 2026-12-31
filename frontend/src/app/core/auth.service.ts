import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { ApiService } from './api.service';
import { Utilisateur } from './models';

/** Les identifiants restent en mémoire : un rechargement de la page redemande la connexion. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private api = inject(ApiService);
  private router = inject(Router);

  entete: string | null = null;
  utilisateur = signal<Utilisateur | null>(null);

  async connecter(username: string, password: string) {
    const octets = new TextEncoder().encode(`${username}:${password}`);
    this.entete = 'Basic ' + btoa(String.fromCharCode(...octets));
    try {
      this.utilisateur.set(await this.api.get<Utilisateur>('/me'));
    } catch (e) {
      this.entete = null;
      throw e;
    }
    await this.router.navigate([this.a('ADMIN') ? '/tableau-de-bord' : '/accueil']);
  }

  deconnecter() {
    this.entete = null;
    this.utilisateur.set(null);
    this.router.navigate(['/login']);
  }

  a(role: string) { return this.utilisateur()?.role === role; }
}
