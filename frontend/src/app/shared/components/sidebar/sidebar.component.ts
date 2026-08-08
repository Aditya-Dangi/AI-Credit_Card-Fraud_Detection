import { Component, computed, inject } from '@angular/core';
import { Router, RouterModule } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';

import { SessionService } from '../../../core/session/session.service';
import { LayoutState } from '../../../core/state/layout-state.service';

interface NavItem {
  label: string;
  icon: string;
  route: string;
}

interface NavGroup {
  label: string | null;
  items: NavItem[];
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterModule, MatIconModule, MatButtonModule, MatTooltipModule],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.css',
})
export class SidebarComponent {
  session = inject(SessionService);
  layout = inject(LayoutState);

  private router = inject(Router);

  /** Reads the session signal so the nav updates when a role changes. */
  user = this.session.user;

  isAdmin = computed(() => {
    const role = this.user()?.role;

    return role === 'ADMIN' || role === 'SUPER_ADMIN';
  });

  isCustomer = computed(() => this.user()?.role === 'CUSTOMER');

  groups = computed<NavGroup[]>(() => {
    const dashboardItem: NavItem = this.isAdmin()
      ? { label: 'Dashboard', icon: 'dashboard', route: '/admin/dashboard' }
      : { label: 'Dashboard', icon: 'dashboard', route: '/dashboard' };

    const groups: NavGroup[] = [
      { label: null, items: [dashboardItem] },
      {
        label: 'Banking',
        items: [
          { label: 'My Cards', icon: 'credit_card', route: '/cards' },
          { label: 'Transactions', icon: 'receipt_long', route: '/transactions' },
          { label: 'Payments', icon: 'payments', route: '/payments' },
        ],
      },
      {
        label: 'Security',
        items: [
          { label: 'Notifications', icon: 'notifications', route: '/notifications' },
          {
            label: this.isAdmin() ? 'Fraud Reviews' : 'Fraud Alerts',
            icon: this.isAdmin() ? 'admin_panel_settings' : 'warning',
            route: '/fraud-alerts',
          },
        ],
      },
    ];

    if (this.isAdmin()) {
      groups.push({
        label: 'Administration',
        items: [{ label: 'Admin Requests', icon: 'manage_accounts', route: '/admin/requests' }],
      });
    } else {
      groups.push({
        label: 'Administration',
        items: [{ label: 'Admin Access', icon: 'shield_person', route: '/admin-access' }],
      });
    }

    return groups;
  });

  toggleCollapse(): void {
    this.layout.toggleCollapsed();
  }

  closeMobile(): void {
    this.layout.closeMobile();
  }

  logout(): void {
    this.session.logout();

    this.router.navigateByUrl('/login', { replaceUrl: true });
  }
}
