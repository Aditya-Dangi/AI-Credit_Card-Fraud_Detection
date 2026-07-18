import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';

@Component({
  selector: 'app-create-card-dialog',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatDialogModule,
    MatButtonModule,
    MatInputModule,
    MatFormFieldModule,
    MatSelectModule,
  ],
  templateUrl: './create-card-dialog.component.html',
  styleUrl: './create-card-dialog.component.css',
})
export class CreateCardDialogComponent {
  private dialogRef = inject(MatDialogRef<CreateCardDialogComponent>);

  creditLimit = 100000;

  cardType = 'VISA';

  createCard(): void {
    this.dialogRef.close({
      creditLimit: this.creditLimit,

      cardType: this.cardType,
    });
  }
}
