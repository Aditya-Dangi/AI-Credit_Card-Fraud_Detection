import { Injectable, signal } from '@angular/core';

const SIDEBAR_COLLAPSED_KEY = 'sidebar-collapsed';

@Injectable({
  providedIn: 'root',
})
export class LayoutState {
  collapsed = signal<boolean>(localStorage.getItem(SIDEBAR_COLLAPSED_KEY) === 'true');

  mobileOpen = signal(false);

  toggleCollapsed(): void {
    this.collapsed.update((value) => {
      const next = !value;

      localStorage.setItem(SIDEBAR_COLLAPSED_KEY, String(next));

      return next;
    });
  }

  toggleMobile(): void {
    this.mobileOpen.update((value) => !value);
  }

  closeMobile(): void {
    this.mobileOpen.set(false);
  }
}
