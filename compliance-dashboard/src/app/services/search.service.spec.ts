import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { SearchService, Message, PageResponse, SearchRequest } from './search.service';

describe('SearchService', () => {
  let service: SearchService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [SearchService]
    });
    service = TestBed.inject(SearchService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch tenants', () => {
    const mockTenants = ['tenant1', 'tenant2'];
    service.getTenants().subscribe(data => {
      expect(data).toEqual(mockTenants);
    });
    const req = httpMock.expectOne('http://localhost:8083/api/messages/tenants');
    expect(req.request.method).toBe('GET');
    req.flush(mockTenants);
  });

  it('should search messages', () => {
    const request: SearchRequest = { tenantId: 't1', keyword: 'test' };
    const mockResponse: PageResponse<Message> = { content: [], totalElements: 0, totalPages: 0, size: 20, number: 0 };
    service.searchMessages(request).subscribe(data => {
      expect(data).toEqual(mockResponse);
    });
    const req = httpMock.expectOne('http://localhost:8083/api/messages/search');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush(mockResponse);
  });

  it('should perform keyword search', () => {
    const tenantId = 't1';
    const keyword = 'test';
    const mockResponse: PageResponse<Message> = { content: [], totalElements: 0, totalPages: 0, size: 20, number: 0 };
    service.keywordSearch(tenantId, keyword).subscribe(data => {
      expect(data).toEqual(mockResponse);
    });
    const req = httpMock.expectOne(r => r.url.includes(`/keyword/${tenantId}`) && r.url.includes(`keyword=${encodeURIComponent(keyword)}`));
    expect(req.request.method).toBe('GET');
    req.flush(mockResponse);
  });

  it('should search by network', () => {
    const tenantId = 't1';
    const network = 'slack';
    const mockResponse: PageResponse<Message> = { content: [], totalElements: 0, totalPages: 0, size: 20, number: 0 };
    service.searchByNetwork(tenantId, network).subscribe(data => {
      expect(data).toEqual(mockResponse);
    });
    const req = httpMock.expectOne(r => r.url.includes(`/network/${tenantId}/${network}`));
    expect(req.request.method).toBe('GET');
    req.flush(mockResponse);
  });

  it('should handle error on getTenants', () => {
    service.getTenants().subscribe({
      next: () => fail('should have failed'),
      error: err => expect(err.status).toBe(500)
    });
    const req = httpMock.expectOne('http://localhost:8083/api/messages/tenants');
    req.flush('error', { status: 500, statusText: 'Server Error' });
  });
});
