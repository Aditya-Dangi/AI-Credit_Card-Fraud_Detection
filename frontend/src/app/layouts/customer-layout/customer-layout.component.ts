import { Component, HostBinding, OnInit, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';

import { HeaderComponent } from '../../shared/components/header/header.component';
import { SidebarComponent } from '../../shared/components/sidebar/sidebar.component';
import { CommonModule } from '@angular/common';
import { SessionService } from '../../core/session/session.service';
import { LayoutState } from '../../core/state/layout-state.service';

@Component({
  selector: 'app-customer-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    MatSidenavModule,
    HeaderComponent,
    SidebarComponent,
    CommonModule
  ],
  templateUrl: './customer-layout.component.html',
  styleUrl: './customer-layout.component.css'
})
export class CustomerLayoutComponent implements OnInit {

  private session = inject(SessionService);
  layout = inject(LayoutState);

  @HostBinding('style.--sidebar-w')
  get sidebarWidth(): string {
    return this.layout.collapsed() ? '84px' : '270px';
  }

  ngOnInit(): void {

    // The role can change server-side after the token was issued (admin approval or
    // revocation), so re-read it rather than trusting what login cached.
    this.session.refresh().subscribe({ error: () => {} });
  }
}
