import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StatusComponent } from './status.component';
import { StatusService } from './status.service';
import { of } from 'rxjs';

describe('StatusComponent', () => {
    let component: StatusComponent;
    let fixture: ComponentFixture<StatusComponent>;
    let statusService: jasmine.SpyObj<StatusService>;

    beforeEach(async () => {
        const statusServiceSpy = jasmine.createSpyObj('StatusService', ['getAllServicesStatus']);

        await TestBed.configureTestingModule({
            declarations: [StatusComponent],
            providers: [
                { provide: StatusService, useValue: statusServiceSpy }
            ]
        }).compileComponents();

        statusService = TestBed.inject(StatusService) as jasmine.SpyObj<StatusService>;
        fixture = TestBed.createComponent(StatusComponent);
        component = fixture.componentInstance;
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should check all services on init', () => {
        const mockStatuses = [
            { name: 'Service 1', url: 'http://test', status: 'healthy' as const, responseTime: 100 }
        ];
        statusService.getAllServicesStatus.and.returnValue(of(mockStatuses));

        fixture.detectChanges();

        expect(statusService.getAllServicesStatus).toHaveBeenCalled();
        expect(component.services.length).toBeGreaterThan(0);
    });

    it('should toggle auto refresh', () => {
        component.autoRefreshEnabled = true;
        component.toggleAutoRefresh();
        expect(component.autoRefreshEnabled).toBe(false);

        component.toggleAutoRefresh();
        expect(component.autoRefreshEnabled).toBe(true);
    });

    it('should return correct status class', () => {
        expect(component.getStatusClass('healthy')).toBe('status-healthy');
        expect(component.getStatusClass('unhealthy')).toBe('status-unhealthy');
        expect(component.getStatusClass('checking')).toBe('status-checking');
    });

    it('should calculate overall status correctly', () => {
        component.services = [
            { name: 'Service 1', url: 'http://test1', status: 'healthy', responseTime: 100 },
            { name: 'Service 2', url: 'http://test2', status: 'healthy', responseTime: 150 }
        ];

        const result = component.getOverallStatus();
        expect(result.status).toBe('All Services Operational');
        expect(result.class).toBe('status-healthy');
    });

    it('should detect service issues in overall status', () => {
        component.services = [
            { name: 'Service 1', url: 'http://test1', status: 'healthy', responseTime: 100 },
            { name: 'Service 2', url: 'http://test2', status: 'unhealthy', responseTime: 150 }
        ];

        const result = component.getOverallStatus();
        expect(result.status).toBe('Service Issues Detected');
        expect(result.class).toBe('status-unhealthy');
    });
});
