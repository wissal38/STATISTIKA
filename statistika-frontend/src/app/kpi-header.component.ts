import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

/** Représente une catégorie affichée dans le header (icône cliquable). */
export interface KpiCategory {
  key: string;
  label: string;
  icon: string;
}

/**
 * Header du dashboard KPI : affiche des icônes de catégories cliquables
 * (Complétude, Cohérence, Unicité, Validité, Qualité globale, Volume).
 * Émet un événement lorsqu'une catégorie est sélectionnée par l'utilisateur.
 */
@Component({
  selector: 'app-kpi-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './kpi-header.component.html',
  styleUrl: './kpi-header.component.scss'
})
export class KpiHeaderComponent {
  @Input() activeCategory = 'qualite';
  @Output() categorySelected = new EventEmitter<string>();

  /** Liste fixe des catégories imposées par la spécification. */
  categories: KpiCategory[] = [
    { key: 'completude', label: 'Complétude', icon: '📊' },
    { key: 'coherence', label: 'Cohérence', icon: '🧩' },
    { key: 'unicite', label: 'Unicité', icon: '🔗' },
    { key: 'validite', label: 'Validité', icon: '✅' },
    { key: 'qualite', label: 'Qualité globale', icon: '🏆' },
    { key: 'volume', label: 'Volume', icon: '📦' }
  ];

  /** Sélectionne une catégorie et notifie le composant parent. */
  selectCategory(key: string): void {
    this.activeCategory = key;
    this.categorySelected.emit(key);
  }
}
