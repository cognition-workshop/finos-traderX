import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FooterComponent } from './footer.component';

describe('FooterComponent', () => {
    let component: FooterComponent;
    let fixture: ComponentFixture<FooterComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            declarations: [FooterComponent]
        }).compileComponents();

        fixture = TestBed.createComponent(FooterComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should display current year', () => {
        const currentYear = new Date().getFullYear();
        expect(component.currentYear).toBe(currentYear);
    });

    it('should render disclaimer text', () => {
        const compiled = fixture.nativeElement;
        const disclaimerText = compiled.querySelector('.disclaimer-text');
        expect(disclaimerText).toBeTruthy();
        expect(disclaimerText.textContent).toContain('demonstration and educational purposes');
    });

    it('should render warning message', () => {
        const compiled = fixture.nativeElement;
        const warning = compiled.querySelector('.disclaimer-warning');
        expect(warning).toBeTruthy();
        expect(warning.textContent).toContain('DO NOT USE');
    });

    it('should render footer links', () => {
        const compiled = fixture.nativeElement;
        const links = compiled.querySelectorAll('.footer-links a');
        expect(links.length).toBeGreaterThan(0);
    });
});
