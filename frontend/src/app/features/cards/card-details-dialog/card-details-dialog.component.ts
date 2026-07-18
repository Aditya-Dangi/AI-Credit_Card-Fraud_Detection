import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';

import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';

import { Card } from '../../../shared/models/card.model';

@Component({
  selector: 'app-card-details-dialog',
  standalone: true,
  imports: [
    CommonModule,
    MatDialogModule,
    MatButtonModule,
    MatDividerModule,
    MatIconModule
  ],
  templateUrl: './card-details-dialog.component.html',
  styleUrl: './card-details-dialog.component.css'
})
export class CardDetailsDialogComponent {

  constructor(

    @Inject(MAT_DIALOG_DATA)

    public card: Card

  ) {}

}
