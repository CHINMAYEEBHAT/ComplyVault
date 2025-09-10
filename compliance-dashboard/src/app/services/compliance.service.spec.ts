import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ComplianceService, FlaggedMessage } from './compliance.service';

describe('ComplianceService', () => {
  let service: ComplianceService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ComplianceService]
    });
    service = TestBed.inject(ComplianceService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch all flagged messages', () => {
    const mockResponse: FlaggedMessage[] = [
      { id: 1, messageId: 'msg1', network: 'slack', content: 'test', violatedPolicy: 'policy1', severity: 'high', timestamp: '2025-09-10', policyId: 'p1' }
    ];
    service.getAllFlagged().subscribe(data => {
      expect(data).toEqual(mockResponse);
    });
    const req = httpMock.expectOne('http://localhost:8082/api/compliance/flagged');
    expect(req.request.method).toBe('GET');
    req.flush(mockResponse);
  });

  it('should evaluate a message', () => {
    const request = { text: 'test' };
    const mockResponse: FlaggedMessage[] = [];
    service.evaluateMessage(request).subscribe(data => {
      expect(data).toEqual(mockResponse);
    });
    const req = httpMock.expectOne('http://localhost:8082/api/compliance/evaluate');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush(mockResponse);
  });

  it('should scan network messages', () => {
    const network = 'slack';
    const mockResponse: FlaggedMessage[] = [];
    service.scanNetwork(network).subscribe(data => {
      expect(data).toEqual(mockResponse);
    });
    const req = httpMock.expectOne(r => r.url.includes('/scan') && r.params.get('network') === network);
    expect(req.request.method).toBe('POST');
    req.flush(mockResponse);
  });

  it('should handle error on getAllFlagged', () => {
    service.getAllFlagged().subscribe({
      next: () => fail('should have failed'),
      error: err => expect(err.status).toBe(500)
    });
    const req = httpMock.expectOne('http://localhost:8082/api/compliance/flagged');
    req.flush('error', { status: 500, statusText: 'Server Error' });
  });
});
