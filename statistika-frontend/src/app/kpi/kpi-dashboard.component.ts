import { Component, Input, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { KpiHeaderComponent } from './kpi-header.component';
import { KpiGaugeComponent } from './kpi-gauge.component';
import { KpiDonutComponent } from './kpi-donut.component';

/**
 * Main KPI Dashboard component
 * Displays KPI report with gauges, donuts, and bar charts
 */
export interface KpiReport {
  global: {
    totalRows: number;
    rowsAfterCleaning: number;
    duplicatesRemoved: number;
    totalMissingValues: number;
    completenessRate: number;
    qualityScore: number;
  };
  columns: {
    [key: string]: {
      type: string;
      min?: number;
      max?: number;
      mean?: number;
      median?: number;
      missingPercent: number;
      outliersPercent: number;
    };
  };
}

@Component({
  selector: 'app-kpi-dashboard',
  standalone: true,
  imports: [CommonModule, KpiHeaderComponent, KpiGaugeComponent, KpiDonutComponent],
  templateUrl: './kpi-dashboard.component.html',
  styleUrls: ['./kpi-dashboard.component.scss']
})
export class KpiDashboardComponent {
  @Input() report: KpiReport | null = null;

  // Get numeric columns for donut charts
  numericColumns = computed(() => {
    if (!this.report) return [];
    return Object.entries(this.report.columns)
      .filter(([_, metrics]) => metrics.type === 'numeric')
      .map(([name, metrics]) => ({ name, metrics }));
  });

  // Get all columns for bar charts
  allColumns = computed(() => {
    if (!this.report) return [];
    return Object.entries(this.report.columns).map(([name, metrics]) => ({ name, metrics }));
  });

  onCategorySelected(category: string) {
    console.log('Category selected:', category);
    // Handle category selection if needed
  }
}
