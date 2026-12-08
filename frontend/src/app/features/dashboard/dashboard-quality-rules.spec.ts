import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';

import {
  provideHttpClientTesting,
  HttpTestingController
} from '@angular/common/http/testing';

import {
  describe, it, expect,
  beforeEach, afterEach, vi
} from 'vitest';

import { Subject } from 'rxjs';

import { Dashboard } from './dashboard';

import {
  QualityRule
} from '../../core/models/quality-rule';

import {
  QualityIntelligence
} from '../../core/models/quality-intelligence';

import {
  QisSonar
} from '../../core/models/qis-sonar.model';

describe('Dashboard quality rules integration', () => {

  let component: Dashboard;
  let http: HttpTestingController;

  let original: QualityRule[];
  let updated: QualityRule[];

  const api =
    'http://localhost:8081/api/quality-rules';

  const score = (value: number) => ({
    qualityIntelligenceScore: value
  } as QualityIntelligence);

  const sonar = (value: number) => ({
    finalQis: value
  } as QisSonar);

  function saveRequest() {

    return http.expectOne(req =>
      req.method === 'PUT' &&
      req.url === `${api}/weights`
    );
  }

  function mockRecalculation() {

    const business =
      new Subject<QualityIntelligence>();

    const final =
      new Subject<QisSonar>();

    vi.spyOn(
      component['service'],
      'getScoreByRelease'
    ).mockReturnValue(business.asObservable());

    vi.spyOn(
      component['sonarService'],
      'getQisWithSonarByRelease'
    ).mockReturnValue(final.asObservable());

    return { business, final };
  }

  beforeEach(async () => {

    await TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    component =
      TestBed.createComponent(Dashboard)
        .componentInstance;

    http = TestBed.inject(HttpTestingController);

    vi.spyOn(
      component,
      'canManageRules',
      'get'
    ).mockReturnValue(true);

    vi.spyOn(
      component['cdr'],
      'detectChanges'
    ).mockImplementation(() => {});

    vi.spyOn(console, 'error')
      .mockImplementation(() => {});

    original = [
      { id: '1', ruleName: 'FEEDBACK',
        weight: 60, enabled: true },
      { id: '2', ruleName: 'COVERAGE',
        weight: 90, enabled: true },
      { id: '3', ruleName: 'RCA',
        weight: 45, enabled: true },
      { id: '4', ruleName: 'DEFECT',
        weight: 73, enabled: true },
      { id: '5', ruleName: 'INCIDENT',
        weight: 97, enabled: true }
    ];

    updated = original.map(rule => ({
      ...rule,
      weight: rule.ruleName === 'INCIDENT'
        ? 97 : 100
    }));

    component.rules = original.map(rule => ({
      ...rule
    }));

    component.selectedReleaseId = null;
  });

  afterEach(() => {

    http.expectNone(req => req.method === 'POST');

    http.verify();

    vi.restoreAllMocks();
  });

  it('DB01 - authorized user sends complete payload', () => {

    component.saveRules(updated);

    const req = saveRequest();

    expect(req.request.body).toEqual(
      updated.map(rule => ({
        id: rule.id,
        weight: rule.weight
      }))
    );

    req.flush(updated);
  });

  it('DB02 - unauthorized user cannot save', () => {

    vi.spyOn(
      component,
      'canManageRules',
      'get'
    ).mockReturnValue(false);

    component.saveRules(updated);

    http.expectNone(() => true);

    expect(component.rules).toEqual(original);
  });

  it('DB03 - updates official rules after success', () => {

    component.saveRules(updated);

    expect(component.rules).toEqual(original);

    saveRequest().flush(updated);

    expect(component.rules).toEqual(updated);
    expect(component.getTotalWeight()).toBe(497);

    expect(component.ruleMessage)
      .toBe('Weights saved successfully.');
  });

  it('DB04 - recalculates business and final QIS', () => {

    const recalc = mockRecalculation();

    component.selectedReleaseId = 'A';

    component.score = score(67.30);
    component.qisSonar = sonar(68.89);

    component.saveRules(updated);
    saveRequest().flush(updated);

    expect(component.loadingRelease).toBe(true);
    expect(component.qisSonar).toBeNull();

    recalc.business.next(score(70.63));
    recalc.final.next(sonar(71.55));

    expect(component.getFinalScore()).toBe(71.55);
    expect(component.loadingRelease).toBe(false);

    expect(component['loadedReleaseId']).toBe('A');
  });

  it('DB05 - exposes saving state', () => {

    component.saveRules(updated);

    expect(component.ruleSaving).toBe(true);

    saveRequest().flush(updated);

    expect(component.ruleSaving).toBe(false);
  });

  it('DB06 - prevents duplicate PUT requests', () => {

    component.saveRules(updated);
    component.saveRules(updated);

    const req = saveRequest();

    http.expectNone(() => true);

    req.flush(updated);
  });

  it('DB07 - preserves official rules on HTTP error', () => {

    component.saveRules(updated);

    saveRequest().flush(
      { message: 'Save failed' },
      { status: 500, statusText: 'Server Error' }
    );

    expect(component.rules).toEqual(original);
    expect(component.getTotalWeight()).toBe(365);
  });

  it('DB08 - exposes error and allows retry', () => {

    component.saveRules(updated);

    saveRequest().flush(
      {},
      { status: 400, statusText: 'Bad Request' }
    );

    expect(component.ruleError)
      .toBe('Unable to save coefficients. Please retry.');

    expect(component.ruleSaving).toBe(false);
    expect(component.ruleMessage).toBe('');

    component.saveRules(updated);

    saveRequest().flush(updated);

    expect(component.ruleError).toBe('');
    expect(component.rules).toEqual(updated);
  });

  it('DB09 - blocks saving during release loading', () => {

    component.loadingRelease = true;

    component.saveRules(updated);

    http.expectNone(() => true);
  });

  it('DB10 - blocks saving during release analysis', () => {

    component.analyzingRelease = true;

    component.saveRules(updated);

    http.expectNone(() => true);
  });

  it('DB11 - ignores response after destruction', () => {

    component.saveRules(updated);

    const req = saveRequest();

    component.ngOnDestroy();

    req.flush(updated);

    expect(component.rules).toEqual(original);
    expect(component.ruleMessage).toBe('');
  });

  it('DB12 - does not recalculate without release', () => {

    const recalculate = vi.spyOn(
      component,
      'loadSelectedRelease'
    );

    component.saveRules(updated);
    saveRequest().flush(updated);

    expect(recalculate).not.toHaveBeenCalled();
  });

  it('DB13 - ignores GET started before saving', () => {

    component.loadRules();

    const oldGet = http.expectOne(api);

    component.saveRules(updated);
    saveRequest().flush(updated);

    oldGet.flush(original);

    expect(component.rules).toEqual(updated);
    expect(component.getTotalWeight()).toBe(497);
  });

  it('DB14 - blocks new GET during saving', () => {

    component.saveRules(updated);

    const req = saveRequest();

    component.loadRules();

    http.expectNone(api);

    req.flush(updated);
  });

  it('DB15 - accepts only the latest GET response', () => {

    component.loadRules();

    const first = http.expectOne(api);

    component.loadRules();

    const second = http.expectOne(api);

    second.flush(updated);
    first.flush(original);

    expect(component.rules).toEqual(updated);
  });

  it('DB16 - ignores GET after destruction', () => {

    component.loadRules();

    const req = http.expectOne(api);

    component.ngOnDestroy();

    req.flush(updated);

    expect(component.rules).toEqual(original);
  });

  it('DB17 - invalidates old QIS on recalculation error', () => {

    const recalc = mockRecalculation();

    component.selectedReleaseId = 'A';

    component.score = score(67.30);
    component.qisSonar = sonar(68.89);

    component.saveRules(updated);
    saveRequest().flush(updated);

    recalc.business.error(
      new Error('Recalculation failed')
    );

    expect(component.rules).toEqual(updated);
    expect(component.score).toBeNull();
    expect(component.qisSonar).toBeNull();
    expect(component.loadingRelease).toBe(false);

    expect(component.captureDashboardSnapshot())
      .toBeNull();
  });

  it('DB18 - rejects complete snapshot on Sonar error', () => {

    const recalc = mockRecalculation();

    component.selectedReleaseId = 'A';

    component.saveRules(updated);
    saveRequest().flush(updated);

    recalc.business.next(score(70.63));

    recalc.final.error(
      new Error('Sonar unavailable')
    );

    expect(component.rules).toEqual(updated);
    expect(component.qisSonar).toBeNull();

    expect(component['loadedReleaseId']).toBeNull();

    expect(component.captureDashboardSnapshot())
      .toBeNull();
  });
});
