import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';
import { AccountService } from 'main/app/service/account.service';
import { AccountComponent } from './account.component';
import { MockAccountService } from 'main/app/test-utils/mocks.service';
import { createAccount, sleep } from 'main/app/test-utils/utils';
import { CommonModule } from '@angular/common';
import { CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';

describe('Account tests', () => {
  let comp: AccountComponent;
  let fixture: ComponentFixture<AccountComponent>;
  let element: HTMLElement;
  beforeEach(
    waitForAsync(() => {
      TestBed.configureTestingModule({
        declarations: [AccountComponent],
        imports: [CommonModule],
        providers: [
          {
            provide: AccountService,
            useClass: MockAccountService
          }
        ],
        schemas: [CUSTOM_ELEMENTS_SCHEMA]
      }).compileComponents();
    })
  );

  beforeEach(() => {
    fixture = TestBed.createComponent(AccountComponent);
    comp = fixture.componentInstance;
    element = fixture.debugElement.nativeElement;
    fixture.autoDetectChanges(true);
  });

  it('should render the table', async () => {
    comp.ngOnInit();
    await sleep(250);
    fixture.detectChanges();
    expect(element.querySelector('table')).toBeDefined();
    expect(element.querySelectorAll('tbody tr').length).toBeGreaterThan(0);
  });

  it('should fetch accounts list on init', async () => {
    spyOn((<any>comp).accountService, 'getAccounts').and.callThrough();
    expect((<any>comp).accountService.getAccounts).not.toHaveBeenCalled();
    comp.ngOnInit();
    await sleep(250);
    fixture.detectChanges();
    expect((<any>comp).accountService.getAccounts).toHaveBeenCalled();
  });

  it('should select the account from account list', async () => {
    spyOn(comp, 'onRowClick').and.callThrough();
    comp.ngOnInit();
    await sleep(250);
    fixture.detectChanges();
    expect(comp.selectedAccount).toBeUndefined();
    const rows = Array.from(element.querySelectorAll('tbody tr')) as HTMLElement[];
    if (rows.length > 0) {
      rows[0].click();
      await sleep(100);
      expect(comp.onRowClick).toHaveBeenCalled();
      expect(comp.selectedAccount).toBeDefined();
    }
  });

  it('should set account on update callback', () => {
    expect(comp.selectedAccount).toBeUndefined();
    const account = createAccount();
    comp.onUpdate(account);
    expect(comp.selectedAccount).toBe(account);
  });

  it('trackByAccountId should return account id', () => {
    const account = createAccount();
    expect(comp.trackByAccountId(0, account)).toEqual(account.id);
  });
});
