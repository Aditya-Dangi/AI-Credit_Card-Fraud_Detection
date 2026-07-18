import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';

import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';

import { FraudAlert } from '../../../shared/models/fraud-alert.model';

@Component({
  selector: 'app-fraud-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatButtonModule, MatIconModule, MatProgressBarModule],
  templateUrl: './fraud-dialog.component.html',
  styleUrl: './fraud-dialog.component.css',
})
export class FraudDialogComponent {
  alert = inject<FraudAlert>(MAT_DIALOG_DATA);

  riskColor(): string {
    if (this.alert.riskScore >= 80) {
      return '#DC2626';
    }

    if (this.alert.riskScore >= 50) {
      return '#F59E0B';
    }

    return '#16A34A';
  }
}
