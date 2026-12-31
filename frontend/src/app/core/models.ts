export type Role = 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT';

export interface Utilisateur { username: string; role: Role; }

export interface Stage {
  id: number; sujet: string; dateDebut: string; dateFin: string; statut: string;
  etudiant: string; entreprise: string; enseignant: string | null;
  etudiantId: number; entrepriseId: number; enseignantId: number | null;
}

export const LIBELLES_STATUT: Record<string, string> = { EN_COURS: 'En cours', TERMINE: 'Terminé', ANNULE: 'Annulé' };

export interface Etape { id: number; date: string; titre: string; description: string; avancement: number; validee: boolean; }
export interface Observation { id: number; date: string; contenu: string; type: 'OBSERVATION' | 'RECOMMANDATION'; }
export interface Reunion { id: number; date: string; objet: string; compteRendu: string; }
export interface Livrable { id: number; dateDepot: string; titre: string; lien: string; }
/** Avancement du stage : celui de la dernière étape déclarée. */
export function progression(etapes: Etape[]): number {
  return etapes.length ? etapes.reduce((a, b) => (b.id > a.id ? b : a)).avancement : 0;
}

/** Date locale au format AAAA-MM-JJ, comparable aux dates de l'API. */
export function aujourdhui(): string { return new Date().toLocaleDateString('sv'); }

export interface Statistiques { globales: Record<string, number>; parEntreprise: Record<string, number>; }
