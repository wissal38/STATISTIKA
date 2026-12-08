import { Component, Input, computed } from '@angular/core';
import { CommonModule } from '@angular/common';

/**
 * Reusable donut chart component
 * Displays a percentage with a ring chart
 */
@Component({
  selector: 'app-kpi-donut',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './kpi-donut.component.html',
  styleUrls: ['./kpi-donut.component.scss']
})
export class KpiDonutComponent {
  @Input() percent: number = 0;
  @Input() label: string = '';

  // Calculate stroke dash offset for the donut chart
  strokeDashOffset = computed(() => {
    const circumference = 2 * Math.PI * 45; // radius = 45
    return circumference - (this.percent / 100) * circumference;
  });

  // Determine color based on percentage
  color = computed(() => {
    if (this.percent < 25) return '#D0021B'; // Red
    if (this.percent < 50) return '#F5A623'; // Orange
    if (this.percent < 75) return '#7ED321'; // Green
    return '#4A90D9'; // Blue
  });
}
