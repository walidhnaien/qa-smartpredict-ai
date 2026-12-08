import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import { provideHttpClient } from '@angular/common/http';

import {
  provideHttpClientTesting,
  HttpTestingController
} from '@angular/common/http/testing';

import {
  describe,
  it,
  expect,
  beforeEach,
  afterEach,
  vi
} from 'vitest';

import { AiOrchestrator } from './ai-orchestrator';



import {
  Preflight
} from '../../../../core/models/ai-orchestrator.model';

describe('AI Orchestrator Resource Preflight UI', () => {

  let fixture: ComponentFixture<AiOrchestrator>;
  let component: AiOrchestrator;
  let http: HttpTestingController;

  const readyPreflight: Preflight = {
    status: 'READY',
    readyToRun: true,
    warnings: [],
    blockers: []
  };

  const warningPreflight: Preflight = {
    status: 'WARNING',
    readyToRun: true,
    warnings: ['SWAP_USAGE_ELEVATED'],
    blockers: []
  };

  const blockedPreflight: Preflight = {
    status: 'NOT_READY',
    readyToRun: false,
    warnings: [],
    blockers: ['OLLAMA_UNAVAILABLE']
  };

  function render(preflight: Preflight | null): void {
    component.preflight.set(preflight);
    component.ready.set(preflight !== null);
    fixture.detectChanges();
  }

  function preflightIndicator(): HTMLElement {
    return fixture.nativeElement.querySelector(
      '.kpi-card:last-child strong'
    );
  }

  function runButton(): HTMLButtonElement {
    const buttons = Array.from(
      fixture.nativeElement.querySelectorAll('.actions button')
    ) as HTMLButtonElement[];

    const button = buttons.find(
      b => b.textContent?.trim() === 'Run AI Quality Analysis'
    );

    if (!button) {
      throw new Error('Run AI Quality Analysis button not found');
    }

    return button;
  }

  beforeEach(async () => {

    await TestBed.configureTestingModule({
      imports: [AiOrchestrator],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);

    fixture = TestBed.createComponent(AiOrchestrator);
    component = fixture.componentInstance;

    // Simulate an authorized user for Preflight tests.
    vi.spyOn(component, 'canStartAnalysis', 'get')
      .mockReturnValue(true);

    // Synthetic state: no real workflow or polling.
    component.releaseId = 'synthetic-release';
    component.busy.set(false);
    component.otherActive.set(false);
    component.run.set(null);
    component.steps.set([]);
  });

  afterEach(() => {
    fixture.destroy();
    vi.restoreAllMocks();
    http.expectNone(() => true);
    http.verify();
  });

  it('PF-01 displays READY with success styling', () => {

    render(readyPreflight);

    expect(preflightIndicator().textContent?.trim())
      .toBe('READY');

    expect(preflightIndicator().classList.contains('success'))
      .toBe(true);

    expect(runButton().disabled).toBe(false);

    expect(
      fixture.nativeElement.querySelector('.resource-warning')
    ).toBeNull();

    expect(
      fixture.nativeElement.querySelector('.resource-error')
    ).toBeNull();
  });

  it('PF-02 displays WARNING and its warning panel', () => {

    render(warningPreflight);

    expect(preflightIndicator().textContent?.trim())
      .toBe('WARNING');

    expect(preflightIndicator().classList.contains('warning'))
      .toBe(true);

    const panel = fixture.nativeElement.querySelector(
      '.resource-warning'
    );

    expect(panel).not.toBeNull();

    expect(panel.textContent)
      .toContain('SWAP_USAGE_ELEVATED');
  });

  it('PF-03 explains elevated swap usage', () => {

    render(warningPreflight);

    const panel = fixture.nativeElement.querySelector(
      '.resource-warning'
    );

    expect(panel.textContent).toContain(
      'Elevated swap usage may affect AI inference performance.'
    );
  });

  it('PF-04 allows execution for non-blocking warnings', () => {

    render(warningPreflight);

    expect(runButton().disabled).toBe(false);

    expect(fixture.nativeElement.textContent)
      .toContain('Analysis remains available.');
  });

  it('PF-05 displays blockers and disables execution', () => {

    render(blockedPreflight);

    expect(preflightIndicator().textContent?.trim())
      .toBe('NOT_READY');

    expect(preflightIndicator().classList.contains('error'))
      .toBe(true);

    const panel = fixture.nativeElement.querySelector(
      '.resource-error'
    );

    expect(panel).not.toBeNull();

    expect(panel.textContent)
      .toContain('OLLAMA_UNAVAILABLE');

    expect(runButton().disabled).toBe(true);
  });

  it('PF-06 displays UNKNOWN without preflight and blocks execution', () => {

    render(null);

    expect(preflightIndicator().textContent?.trim())
      .toBe('UNKNOWN');

    expect(runButton().disabled).toBe(true);
  });

});
