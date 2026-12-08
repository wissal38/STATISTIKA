// ============================================================
// user.model.ts — Modèles d'authentification STATISTIKA
// ============================================================

export type UserRole = 'ADMIN_DED' | 'AGENT_PORT' | 'SUPER_ADMIN';

export interface User {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: UserRole;
  portCode: string | null;   // null = accès tous les ports (DED)
  portNom: string;
  actif: boolean;
  derniereConnexion?: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  utilisateur: User;
  expiresIn: number; // secondes
}

export interface LoginRequest {
  compteId: number;
  motDePasse: string;
}

export interface CompteInfo {
  id: number;
  email: string;
  nom: string;
  prenom: string;
  portNom: string;
  role: string;
}

export interface RefreshRequest {
  refreshToken: string;
}

export interface PassagerVehiculeRequest {
  portCode: string;
  nbrePassagers: number;
  nbreVehicules: number;
  nbreMotos: number;
  typePassager: string;
}

export interface ApiResponse {
  message: string;
}

export const PORTS = [
  { code: 'LG', nom: 'Port de La Goulette' },
  { code: 'BZ', nom: 'Port de Bizerte'     },
  { code: 'SS', nom: 'Port de Sousse'      },
  { code: 'SF', nom: 'Port de Sfax'        },
  { code: 'GB', nom: 'Port de Gabès'       },
  { code: 'RD', nom: 'Port de Radès'       },
  { code: 'ZZ', nom: 'Port de Zarzis'      },
];

