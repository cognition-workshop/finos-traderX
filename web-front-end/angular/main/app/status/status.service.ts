import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map, timeout } from 'rxjs/operators';
import { environment } from '../../environments/environment';

export interface ServiceStatus {
    name: string;
    url: string;
    status: 'healthy' | 'unhealthy' | 'checking';
    responseTime?: number;
    details?: any;
}

@Injectable({
    providedIn: 'root'
})
export class StatusService {
    private services = [
        { name: 'Account Service', url: `${environment.accountUrl}/healthcheck` },
        { name: 'Position Service', url: `${environment.positionsUrl}/healthcheck` },
        { name: 'Trade Service', url: `${environment.tradesUrl}healthcheck` },
        { name: 'People Service', url: `${environment.peopleUrl}/healthcheck` },
        { name: 'Reference Data', url: `${environment.refrenceDataUrl}/healthcheck` }
    ];

    constructor(private http: HttpClient) {}

    checkServiceHealth(service: { name: string; url: string }): Observable<ServiceStatus> {
        const startTime = Date.now();
        
        return this.http.get(service.url, { observe: 'response' }).pipe(
            timeout(5000),
            map(response => ({
                name: service.name,
                url: service.url,
                status: response.status === 200 ? 'healthy' : 'unhealthy',
                responseTime: Date.now() - startTime,
                details: response.body
            } as ServiceStatus)),
            catchError(() => of({
                name: service.name,
                url: service.url,
                status: 'unhealthy',
                responseTime: Date.now() - startTime
            } as ServiceStatus))
        );
    }

    getAllServicesStatus(): Observable<ServiceStatus[]> {
        const statusChecks = this.services.map(service => this.checkServiceHealth(service));
        return new Observable(observer => {
            const results: ServiceStatus[] = [];
            let completed = 0;

            statusChecks.forEach(check => {
                check.subscribe(status => {
                    results.push(status);
                    completed++;
                    if (completed === statusChecks.length) {
                        observer.next(results);
                        observer.complete();
                    }
                });
            });
        });
    }
}
