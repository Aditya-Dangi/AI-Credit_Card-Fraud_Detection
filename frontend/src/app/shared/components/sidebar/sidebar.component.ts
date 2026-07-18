import { Component, inject } from '@angular/core';
import { Router, RouterModule } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';

import { SessionService } from '../../../core/session/session.service';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [
    RouterModule,
    MatListModule,
    MatIconModule,
    MatButtonModule
  ],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.css'
})
export class SidebarComponent {

  session = inject(SessionService);
  user = this.session.getCurrentUser();
  private router = inject(Router);

  logout(): void {

    this.session.logout();

    this.router.navigateByUrl('/', { replaceUrl: true });

  }

}
