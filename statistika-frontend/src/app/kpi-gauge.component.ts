import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

/**
 * Composant réutilisable de jauge semi-circulaire.
 * Affiche une valeur entre `min` et `max`, avec un dégradé de couleur
 * rouge → jaune → vert → bleu en fonction du pourcentage atteint.
 */
@Component({
  selector: 'app-kpi-gauge',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './kpi-gauge.component.html',
  styleUrl: './kpi-gauge.component.scss'
})
export class KpiGaugeComponent {
  @Input() value = 0;
  @Input() min = 0;
  @Input() max = 100;
  @Input() label = '';

  /** Calcule le pourcentage (0-100) de la valeur dans l'intervalle [min, max]. */
  get percent(): number {
    const range = this.max - this.min;
    if (range <= 0) {
      return 0;
    }
    const ratio = (this.value - this.min) / range;
    return Math.round(Math.min(100, Math.max(0, ratio * 100)));
  }

  /** Angle de rotation de l'aiguille/arc de la jauge semi-circulaire (0 à 180°). */
  get needleRotation(): number {
    return (this.percent / 100) * 180;
  }

  /**
   * Couleur dynamique de la jauge selon le score :
   * rouge (faible) → jaune → vert → bleu (excellent).
   */
  get gaugeColor(): string {
    const p = this.percent;
    if (p < 40) {
      return '#D0021B'; // rouge
    } else if (p < 60) {
      return '#F5A623'; // orange/jaune
    } else if (p < 85) {
      return '#7ED321'; // vert
    }
    return '#4A90D9'; // bleu
  }

  /** Style CSS conic-gradient représentant la progression de la jauge. */
  get arcStyle(): Record<string, string> {
    const percent = this.percent;
    const color = this.gaugeColor;
    return {
      background: `conic-gradient(from -90deg at 50% 100%,
        #D0021B 0deg,
        #F5A623 45deg,
        #7ED321 90deg,
        #4A90D9 135deg,
        #e5e9f0 ${percent * 1.8}deg 180deg)`,
      '--needle-color': color
    } as Record<string, string>;
  }
}
