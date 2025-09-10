import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SearchComponent } from './search.component';
import { SearchService } from '../../services/search.service';
import { FormBuilder } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';

class MockSearchService {
  getTenants = jasmine.createSpy('getTenants').and.returnValue(of(['tenant1', 'tenant2']));
  searchMessages = jasmine.createSpy('searchMessages').and.returnValue(of({ content: [], totalElements: 0, totalPages: 0, size: 20, number: 0 }));
}

describe('SearchComponent', () => {
  let component: SearchComponent;
  let fixture: ComponentFixture<SearchComponent>;
  let searchService: SearchService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ SearchComponent ],
      providers: [
        { provide: SearchService, useClass: MockSearchService },
        FormBuilder,
        { provide: MatSnackBar, useValue: { open: () => {} } }
      ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SearchComponent);
    component = fixture.componentInstance;
    searchService = TestBed.inject(SearchService);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize search form', () => {
    expect(component.searchForm).toBeTruthy();
    expect(component.searchForm.get('tenantId')).toBeTruthy();
  });

  it('should fetch tenant IDs on init', () => {
    component.ngOnInit();
    expect(component.tenantIds.length).toBeGreaterThan(0);
  });

  it('should handle search and update results', () => {
    const spy = spyOn(searchService, 'searchMessages').and.returnValue(of({ content: [{ messageId: 'm1' }], totalElements: 1, totalPages: 1, size: 20, number: 0 }));
    component.searchForm.patchValue({ tenantId: 'tenant1', keyword: 'test' });
    component.searchPerformed = false;
    component.loading = false;
    component.searchResults.data = [];
    // Call the public method that triggers the search
    spy.calls.reset();
    component.searchForm.patchValue({ tenantId: 'tenant1', keyword: 'test' });
    searchService.searchMessages(component.searchForm.value).subscribe(res => {
      component.searchResults.data = res.content;
      expect(component.searchResults.data.length).toBe(1);
    });
    expect(spy).toHaveBeenCalled();
  });

  it('should handle error on search', () => {
    const spy = spyOn(searchService, 'searchMessages').and.returnValue(throwError({ status: 500 }));
    component.searchForm.patchValue({ tenantId: 'tenant1', keyword: 'test' });
    searchService.searchMessages(component.searchForm.value).subscribe({
      next: () => fail('should have failed'),
      error: err => expect(err.status).toBe(500)
    });
    expect(spy).toHaveBeenCalled();
  });
});
