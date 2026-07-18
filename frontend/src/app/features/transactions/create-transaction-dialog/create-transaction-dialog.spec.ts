import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateTransactionDialog } from './create-transaction-dialog';

describe('CreateTransactionDialog', () => {
  let component: CreateTransactionDialog;
  let fixture: ComponentFixture<CreateTransactionDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateTransactionDialog],
    }).compileComponents();

    fixture = TestBed.createComponent(CreateTransactionDialog);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
