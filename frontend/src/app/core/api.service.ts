import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

/** Tous les appels à l'API REST passent par ce service. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  get<T>(url: string) { return firstValueFrom(this.http.get<T>('/api' + url)); }
  post<T>(url: string, corps: unknown) { return firstValueFrom(this.http.post<T>('/api' + url, corps)); }
  put<T>(url: string, corps: unknown) { return firstValueFrom(this.http.put<T>('/api' + url, corps)); }
  supprimer(url: string) { return firstValueFrom(this.http.delete<void>('/api' + url)); }
}

/** Transforme une erreur HTTP en message lisible. */
export function messageErreur(e: any): string {
  if (e?.status === 0) return 'Serveur injoignable : démarrez l\'application Spring Boot.';
  if (e?.status === 401) return 'Identifiant ou mot de passe incorrect.';
  if (e?.status === 403) return 'Accès refusé.';
  if (e?.error && typeof e.error === 'object') {
    return Object.entries(e.error).map(([champ, m]) => champ === 'erreur' ? m : `${champ} : ${m}`).join(' ; ');
  }
  return 'Erreur ' + (e?.status ?? '');
}
