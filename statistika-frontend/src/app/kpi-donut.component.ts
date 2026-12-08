import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

/**
 * Composant réutilisable de graphique en anneau (donut).
 * Affiche un pourcentage unique au centre, avec une couleur configurable.
 * Implémentation en SVG pur (sans dépendance externe).
 */
@Component({
  selector: 'app-kpi-donut',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './kpi-donut.component.html',
  styleUrl: './kpi-donut.component.scss'
})
export class KpiDonutComponent {
  @Input() percent = 0;
  @Input() label = '';
  @Input() color = '#4A90D9';

  /** Couleur de fond du donut (portion restante). */
  readonly trackColor = '#F4F6F8';

  /** Rayon du cercle SVG. */
  readonly radius = 60;

  /** Épaisseur du trait de l'anneau. */
  readonly strokeWidth = 16;

  /** Taille de la vue (largeur/hauteur du SVG). */
  readonly viewSize = 140;

  get circumference(): number {
    return 2 * Math.PI * this.radius;
  }

  /** Valeur bornée entre 0 et 100. */
  get clampedPercent(): number {
    return Math.max(0, Math.min(100, this.percent));
  }

  /** Décalage du trait pour représenter le pourcentage atteint. */
  get dashOffset(): number {
    const progress = this.clampedPercent / 100;
    return this.circumference * (1 - progress);
  }
}
