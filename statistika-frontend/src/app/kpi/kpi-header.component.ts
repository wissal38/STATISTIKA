import { Component, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';

/**
 * Header component with clickable category icons
 * Emits events when categories are selected
 */
@Component({
  selector: 'app-kpi-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './kpi-header.component.html',
  styleUrls: ['./kpi-header.component.scss']
})
export class KpiHeaderComponent {
  @Output() categorySelected = new EventEmitter<string>();

  categories = [
    { name: 'Completeness', icon: '✓' },
    { name: 'Consistency', icon: '≡' },
    { name: 'Uniqueness', icon: '★' },
    { name: 'Validity', icon: '✓' },
    { name: 'Overall Quality', icon: '★' },
    { name: 'Volume', icon: '📊' }
  ];

  selectCategory(category: string) {
    this.categorySelected.emit(category);
  }
}
