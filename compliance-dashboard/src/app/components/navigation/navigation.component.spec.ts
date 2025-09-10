import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NavigationComponent } from './navigation.component';
import { Router } from '@angular/router';

class MockRouter {
  navigate = jasmine.createSpy('navigate');
  url = '/search';
}

describe('NavigationComponent', () => {
  let component: NavigationComponent;
  let fixture: ComponentFixture<NavigationComponent>;
  let router: MockRouter;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ NavigationComponent ],
      providers: [ { provide: Router, useClass: MockRouter } ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NavigationComponent);
    component = fixture.componentInstance;
    router = TestBed.inject(Router) as any;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should navigate to /search', () => {
    component.navigate('/search');
    expect(router.navigate).toHaveBeenCalledWith(['/search']);
  });

  it('should return true for active route', () => {
    router.url = '/search';
    expect(component.isActive('/search')).toBeTrue();
  });

  it('should return false for inactive route', () => {
    router.url = '/compliance';
    expect(component.isActive('/search')).toBeFalse();
  });
});
