import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ActivatedRoute } from '@angular/router';
import { TopbarComponent } from '../../layout/topbar/topbar.component';
import { ImportFileComponent } from '../import-file/import-file.component';

@Component({
  selector: 'app-import-page-wrapper',
  standalone: true,
  imports: [CommonModule, RouterModule, TopbarComponent, ImportFileComponent],
  template: `
    <div class="page-wrap">
      <app-topbar [titre]="titre"></app-topbar>

      <div class="page-content">
        <app-import-file></app-import-file>
      </div>
    </div>
  `,
  styles: [`
    .page-wrap { display: flex; flex-direction: column; height: 100%; }
    .page-content { flex: 1; padding: 24px; overflow-y: auto; background: #f5f7fa; }
  `]
})
export class ImportPageWrapperComponent implements OnInit {
  titre = 'Import de données';

  constructor(private route: ActivatedRoute) {}

  ngOnInit() {
    const data = this.route.snapshot.data;
    this.titre = data['titre'] ?? this.titre;
  }
}
