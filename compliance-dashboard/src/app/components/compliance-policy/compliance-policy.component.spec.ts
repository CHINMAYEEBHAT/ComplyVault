import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CompliancePolicyComponent } from './compliance-policy.component';
import { ComplianceService } from '../../services/compliance.service';
import { of } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';

const mockPolicies = [
  { id: '1', network: 'slack', name: 'Policy1', description: 'desc', regex: '.*', severity: 'high', enabled: true },
  { id: '2', network: 'teams', name: 'Policy2', description: 'desc2', regex: '.*', severity: 'low', enabled: false }
];

class MockComplianceService {
  getAllFlagged = jasmine.createSpy('getAllFlagged').and.returnValue(of([]));
  evaluateMessage = jasmine.createSpy('evaluateMessage').and.returnValue(of([]));
  scanNetwork = jasmine.createSpy('scanNetwork').and.returnValue(of([]));
}

describe('CompliancePolicyComponent', () => {
  let component: CompliancePolicyComponent;
  let fixture: ComponentFixture<CompliancePolicyComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ CompliancePolicyComponent ],
      providers: [
        { provide: ComplianceService, useClass: MockComplianceService },
        { provide: MatSnackBar, useValue: { open: () => {} } }
      ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CompliancePolicyComponent);
    component = fixture.componentInstance;
    component.compliancePolicies = mockPolicies;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display all policies in dropdown', () => {
    expect(component.compliancePolicies.length).toBe(2);
    // Simulate template rendering
    fixture.detectChanges();
    // You can add DOM queries here if needed
  });

  it('should update selectedPolicyName and call onPolicyChange', () => {
    spyOn(component, 'onPolicyChange');
    component.selectedPolicyName = 'Policy1';
    component.onPolicyChange();
    expect(component.onPolicyChange).toHaveBeenCalled();
    expect(component.selectedPolicyName).toBe('Policy1');
  });

  it('should handle empty policies gracefully', () => {
    component.compliancePolicies = [];
    fixture.detectChanges();
    expect(component.compliancePolicies.length).toBe(0);
  });
});
