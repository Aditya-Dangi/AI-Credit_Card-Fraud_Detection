import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NavigationEnd, Router, RouterLink } from '@angular/router';
import { filter, startWith } from 'rxjs';

interface Crumb {
  label: string;
  url: string;
}

const LABELS: Record<string, string> = {
  dashboard: 'Dashboard',
  cards: 'My Cards',
  transactions: 'Transactions',
  payments: 'Payments',
  notifications: 'Notifications',
  'fraud-alerts': 'Fraud Alerts',
  'admin-access': 'Admin Access',
  admin: 'Admin',
  requests: 'Admin Requests',
};

@Component({
  selector: 'app-breadcrumb',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './breadcrumb.component.html',
  styleUrl: './breadcrumb.component.css',
})
export class BreadcrumbComponent {
  private router = inject(Router);

  crumbs = signal<Crumb[]>(this.buildCrumbs(this.router.url));

  constructor() {
    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        startWith(null),
      )
      .subscribe(() => this.crumbs.set(this.buildCrumbs(this.router.url)));
  }

  private buildCrumbs(url: string): Crumb[] {
    const segments = url.split('?')[0].split('/').filter(Boolean);

    let path = '';

    const crumbs = segments.map((segment) => {
      path += `/${segment}`;

      return {
        label: LABELS[segment] ?? segment.charAt(0).toUpperCase() + segment.slice(1),
        url: path,
      };
    });

    if (crumbs.length && crumbs[0].label === 'Dashboard') {
      return crumbs.slice(1);
    }

    return crumbs;
  }
}
