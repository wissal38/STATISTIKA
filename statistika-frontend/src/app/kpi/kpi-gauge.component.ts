import { Component, Input, computed } from '@angular/core';
import { CommonModule } from '@angular/common';

/**
 * Reusable semi-circular gauge component
 * Displays a value with red→yellow→green→blue gradient based on score
 */
@Component({
  selector: 'app-kpi-gauge',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './kpi-gauge.component.html',
  styleUrls: ['./kpi-gauge.component.scss']
})
export class KpiGaugeComponent {
  @Input() value: number = 0;
  @Input() min: number = 0;
  @Input() max: number = 100;
  @Input() label: string = '';

  // Calculate percentage for the gauge
  percentage = computed(() => {
    const range = this.max - this.min;
    if (range === 0) return 0;
    return ((this.value - this.min) / range) * 100;
  });

  // Determine color based on percentage
  color = computed(() => {
    const pct = this.percentage();
    if (pct < 25) return '#D0021B'; // Red
    if (pct < 50) return '#F5A623'; // Orange
    if (pct < 75) return '#7ED321'; // Green
    return '#4A90D9'; // Blue
  });
}
