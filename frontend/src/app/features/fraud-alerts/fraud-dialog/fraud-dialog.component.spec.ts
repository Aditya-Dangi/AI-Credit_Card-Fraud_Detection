import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FraudDialogComponent } from './fraud-dialog.component';

describe('FraudDialogComponent', () => {
  let component: FraudDialogComponent;
  let fixture: ComponentFixture<FraudDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FraudDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(FraudDialogComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
