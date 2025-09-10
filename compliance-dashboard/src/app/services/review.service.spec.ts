import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ReviewService, Flag } from './review.service';

describe('ReviewService', () => {
  let service: ReviewService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ReviewService]
    });
    service = TestBed.inject(ReviewService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch all flags for tenant and network', () => {
    const mockFlags: Flag[] = [
      { flagId: 'f1', flagDescription: 'desc', ruleId: 'r1', messageId: 'm1', tenantId: 't1', network: 'slack', createdAt: 123456 }
    ];
    service.getAllFlags('t1', 'slack').subscribe(data => {
      expect(data).toEqual(mockFlags);
    });
    const req = httpMock.expectOne(r => r.url === 'http://localhost:8084/api/flags' && r.params.get('tenantId') === 't1' && r.params.get('network') === 'slack');
    expect(req.request.method).toBe('GET');
    req.flush(mockFlags);
  });

  it('should fetch flags by flag ID', () => {
    const mockFlags: Flag[] = [];
    service.getFlagsByFlagId('f1', 't1', 'slack').subscribe(data => {
      expect(data).toEqual(mockFlags);
    });
    const req = httpMock.expectOne(r => r.url === 'http://localhost:8084/api/flags/f1' && r.params.get('tenantId') === 't1' && r.params.get('network') === 'slack');
    expect(req.request.method).toBe('GET');
    req.flush(mockFlags);
  });

  it('should fetch flags by message', () => {
    const mockFlags: Flag[] = [];
    service.getFlagsByMessage('t1', 'slack').subscribe(data => {
      expect(data).toEqual(mockFlags);
    });
    const req = httpMock.expectOne(r => r.url === 'http://localhost:8084/api/flags/message' && r.params.get('tenantId') === 't1' && r.params.get('network') === 'slack');
    expect(req.request.method).toBe('GET');
    req.flush(mockFlags);
  });

  it('should handle error on getAllFlags', () => {
    service.getAllFlags('t1', 'slack').subscribe({
      next: () => fail('should have failed'),
      error: err => expect(err.status).toBe(404)
    });
    const req = httpMock.expectOne('http://localhost:8084/api/flags?tenantId=t1&network=slack');
    req.flush('error', { status: 404, statusText: 'Not Found' });
  });
});
