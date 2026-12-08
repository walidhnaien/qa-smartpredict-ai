import { TestBed } from '@angular/core/testing';

import {
  provideHttpClient
} from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { QualityRuleService } from './quality-rule';
import { QualityRule } from '../models/quality-rule';

describe('QualityRuleService', () => {

  let service: QualityRuleService;
  let httpMock: HttpTestingController;
  let rules: QualityRule[];

  const apiUrl =
    'http://localhost:8081/api/quality-rules';

  beforeEach(() => {

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(QualityRuleService);
    httpMock = TestBed.inject(HttpTestingController);

    rules = [
      {
        id: '1',
        ruleName: 'FEEDBACK',
        weight: 60,
        enabled: true
      },
      {
        id: '2',
        ruleName: 'COVERAGE',
        weight: 90,
        enabled: true
      },
      {
        id: '3',
        ruleName: 'RCA',
        weight: 45,
        enabled: true
      },
      {
        id: '4',
        ruleName: 'DEFECT',
        weight: 73,
        enabled: true
      },
      {
        id: '5',
        ruleName: 'INCIDENT',
        weight: 97,
        enabled: true
      }
    ];
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('API01 - should create service', () => {
    expect(service).toBeTruthy();
  });

  it('API02 - retrieves quality rules', () => {

    let result: QualityRule[] = [];

    service.getRules().subscribe(
      value => result = value
    );

    const req = httpMock.expectOne(apiUrl);

    expect(req.request.method).toBe('GET');

    req.flush(rules);

    expect(result).toEqual(rules);
  });

  it('API03 - uses transactional PUT endpoint', () => {

    service.updateWeights(rules).subscribe();

    const req = httpMock.expectOne(
      `${apiUrl}/weights`
    );

    expect(req.request.method).toBe('PUT');

    req.flush(rules);
  });

  it('API04 - sends only IDs and weights', () => {

    service.updateWeights(rules).subscribe();

    const req = httpMock.expectOne(
      `${apiUrl}/weights`
    );

    expect(req.request.body).toEqual([
      { id: '1', weight: 60 },
      { id: '2', weight: 90 },
      { id: '3', weight: 45 },
      { id: '4', weight: 73 },
      { id: '5', weight: 97 }
    ]);

    req.flush(rules);
  });

  it('API05 - returns persisted coefficients', () => {

    const saved = rules.map(rule => ({
      ...rule,
      weight: 100
    }));

    let result: QualityRule[] = [];

    service.updateWeights(saved).subscribe(
      value => result = value
    );

    const req = httpMock.expectOne(
      `${apiUrl}/weights`
    );

    req.flush(saved);

    expect(result).toEqual(saved);
  });

  it('API06 - propagates HTTP 400', () => {

    let status = -1;

    service.updateWeights(rules).subscribe({
      next: () => {
        throw new Error('Expected HTTP 400');
      },
      error: err => status = err.status
    });

    const req = httpMock.expectOne(
      `${apiUrl}/weights`
    );

    req.flush(
      { message: 'Invalid weights' },
      {
        status: 400,
        statusText: 'Bad Request'
      }
    );

    expect(status).toBe(400);
  });

  it('API07 - propagates HTTP 500', () => {

    let status = -1;

    service.updateWeights(rules).subscribe({
      next: () => {
        throw new Error('Expected HTTP 500');
      },
      error: err => status = err.status
    });

    const req = httpMock.expectOne(
      `${apiUrl}/weights`
    );

    req.flush(
      { message: 'Persistence failure' },
      {
        status: 500,
        statusText: 'Internal Server Error'
      }
    );

    expect(status).toBe(500);
  });

  it('API08 - preserves legacy update endpoint', () => {

    let result: QualityRule | undefined;

    service.updateWeight('1', 80).subscribe(
      value => result = value
    );

    const req = httpMock.expectOne(
      `${apiUrl}/1/weight?weight=80`
    );

    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({});

    const saved = {
      ...rules[0],
      weight: 80
    };

    req.flush(saved);

    expect(result).toEqual(saved);
  });

  it('API09 - does not mutate source rules', () => {

    const original = rules.map(rule => ({
      ...rule
    }));

    service.updateWeights(rules).subscribe();

    const req = httpMock.expectOne(
      `${apiUrl}/weights`
    );

    req.request.body[0].weight = 100;

    expect(rules).toEqual(original);

    req.flush(rules);
  });

  it('API10 - propagates network errors', () => {

    let status = -1;

    service.updateWeights(rules).subscribe({
      next: () => {
        throw new Error('Expected network error');
      },
      error: err => status = err.status
    });

    const req = httpMock.expectOne(
      `${apiUrl}/weights`
    );

    req.error(new ProgressEvent('error'));

    expect(status).toBe(0);
  });
});
