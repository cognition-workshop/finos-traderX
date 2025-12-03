import { Component, OnInit } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { AccountService } from '../service/account.service';
import { Account } from '../model/account.model';
import { debounceTime, map, switchMap } from 'rxjs/operators';
import { AccountUser } from '../model/user.model';

@Component({
    selector: 'app-account',
    templateUrl: 'account.component.html',
    styleUrls: ['account.component.scss']
})
export class AccountComponent implements OnInit {
    accounts$: Observable<Account[]>;
    users$: Observable<AccountUser[]>;
    accountBehaviorSubject = new BehaviorSubject(0);
    accountAddAction$ = this.accountBehaviorSubject.asObservable();
    selectedAccount?: Account = undefined;
    accountToBeUpdate?: Account = undefined;

    constructor(private accountService: AccountService) { }

    ngOnInit() {
        this.accounts$ = this.accountAddAction$.pipe(
            debounceTime(200),
            switchMap(() => this.accountService.getAccounts())
        );

        this.users$ = this.accountAddAction$.pipe(
            debounceTime(200),
            switchMap((accountId) => this.accountService.getAccountUsers().pipe(
                map((users) => users.filter((user) => user.accountId === accountId))
            ))
        );
    }

    onUpdate(account: Account) {
        this.accountBehaviorSubject.next(account?.id);
        this.selectedAccount = account;
    }

    onRowClick(account: Account) {
        this.selectedAccount = account;
        this.accountBehaviorSubject.next(account.id);
    }

    onUpdateClick(account: Account, event: Event) {
        event.stopPropagation();
        this.accountToBeUpdate = account;
    }

    trackByAccountId(index: number, account: Account): number {
        return account.id;
    }

    trackByUserId(index: number, user: AccountUser): string {
        return `${user.accountId}-${user.username}`;
    }
}
