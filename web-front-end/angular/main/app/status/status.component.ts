import { Component, OnInit, OnDestroy } from '@angular/core';
import { StatusService, ServiceStatus } from './status.service';
import { interval, Subscription } from 'rxjs';
import { startWith, switchMap } from 'rxjs/operators';

@Component({
    selector: 'app-status',
    templateUrl: './status.component.html',
    styleUrls: ['./status.component.scss']
})
export class StatusComponent implements OnInit, OnDestroy {
    services: ServiceStatus[] = [];
    lastChecked?: Date;
    autoRefreshEnabled = true;
    private refreshSubscription?: Subscription;

    constructor(private statusService: StatusService) {}

    ngOnInit(): void {
        this.checkAllServices();
        this.startAutoRefresh();
    }

    ngOnDestroy(): void {
        this.stopAutoRefresh();
    }

    checkAllServices(): void {
        this.services = this.services.map(s => ({ ...s, status: 'checking' }));
        
        this.statusService.getAllServicesStatus().subscribe(statuses => {
            this.services = statuses;
            this.lastChecked = new Date();
        });
    }

    startAutoRefresh(): void {
        if (this.autoRefreshEnabled && !this.refreshSubscription) {
            this.refreshSubscription = interval(30000)
                .pipe(startWith(0), switchMap(() => this.statusService.getAllServicesStatus()))
                .subscribe(statuses => {
                    this.services = statuses;
                    this.lastChecked = new Date();
                });
        }
    }

    stopAutoRefresh(): void {
        if (this.refreshSubscription) {
            this.refreshSubscription.unsubscribe();
            this.refreshSubscription = undefined;
        }
    }

    toggleAutoRefresh(): void {
        this.autoRefreshEnabled = !this.autoRefreshEnabled;
        if (this.autoRefreshEnabled) {
            this.startAutoRefresh();
        } else {
            this.stopAutoRefresh();
        }
    }

    getStatusClass(status: string): string {
        switch(status) {
            case 'healthy': return 'status-healthy';
            case 'unhealthy': return 'status-unhealthy';
            case 'checking': return 'status-checking';
            default: return '';
        }
    }

    getOverallStatus(): { status: string; class: string } {
        if (this.services.length === 0) {
            return { status: 'Checking...', class: 'status-checking' };
        }
        
        const allHealthy = this.services.every(s => s.status === 'healthy');
        const anyChecking = this.services.some(s => s.status === 'checking');
        
        if (anyChecking) {
            return { status: 'Checking...', class: 'status-checking' };
        } else if (allHealthy) {
            return { status: 'All Services Operational', class: 'status-healthy' };
        } else {
            return { status: 'Service Issues Detected', class: 'status-unhealthy' };
        }
    }
}
