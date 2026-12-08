import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ActivatedRoute } from '@angular/router';
import { FileImportComponent } from './shared/file-import.component';
import { TopbarComponent } from './layout/topbar/topbar.component';
import { SidebarComponent } from './layout/sidebar/sidebar.component';

@Component({
  selector: 'app-import-page-wrapper',
  standalone: true,
  imports: [CommonModule, RouterModule, FileImportComponent, TopbarComponent, SidebarComponent],
  template: `
    <div class="app-layout">
      <app-sidebar></app-sidebar>
      <div class="main-area">
        <app-topbar [titre]="titre"></app-topbar>
        <div class="page-content">
          <app-file-import [category]="'marchandises'" [endpoint]="'http://localhost:8080/api/import/file'"></app-file-import>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .app-layout { display: flex; height: 100vh; }
    .main-area { flex: 1; display: flex; flex-direction: column; }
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
