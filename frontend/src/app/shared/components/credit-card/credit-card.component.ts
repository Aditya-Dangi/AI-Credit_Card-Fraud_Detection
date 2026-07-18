import { Component, ElementRef, inject, input, output, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { NgClass } from '@angular/common';
import { Card } from '../../models/card.model';

@Component({
  selector: 'app-credit-card',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatButtonModule, MatChipsModule, NgClass],
  templateUrl: './credit-card.component.html',
  styleUrl: './credit-card.component.css',
})
export class CreditCardComponent {
  private el = inject(ElementRef<HTMLElement>);

  card = input.required<Card>();
  loading = input<boolean>(false);

  block = output<void>();
  details = output<void>();
  activate = output<void>();

  rx = signal(0);
  ry = signal(0);
  glowX = signal(50);
  glowY = signal(50);

  getCardClass(): string {
    switch (this.card().cardType) {
      case 'VISA':
        return 'visa';
      case 'MASTERCARD':
        return 'mastercard';
      case 'RUPAY':
        return 'rupay';
      default:
        return 'visa';
    }
  }

  onMouseMove(event: MouseEvent): void {
    const rect = (event.currentTarget as HTMLElement).getBoundingClientRect();
    const px = (event.clientX - rect.left) / rect.width;
    const py = (event.clientY - rect.top) / rect.height;

    this.ry.set((px - 0.5) * 14);
    this.rx.set((0.5 - py) * 10);
    this.glowX.set(px * 100);
    this.glowY.set(py * 100);
  }

  onMouseLeave(): void {
    this.rx.set(0);
    this.ry.set(0);
    this.glowX.set(50);
    this.glowY.set(50);
  }
}
