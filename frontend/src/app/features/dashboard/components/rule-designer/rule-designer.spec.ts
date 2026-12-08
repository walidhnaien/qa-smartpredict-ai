import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RuleDesigner } from './rule-designer';
import { QualityRule } from '../../../../core/models/quality-rule';

describe('RuleDesigner', () => {

  let component: RuleDesigner;
  let fixture: ComponentFixture<RuleDesigner>;
  let rules: QualityRule[];

  beforeEach(async () => {

    await TestBed.configureTestingModule({
      imports: [RuleDesigner]
    }).compileComponents();

    fixture = TestBed.createComponent(RuleDesigner);
    component = fixture.componentInstance;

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

    fixture.componentRef.setInput('rules', rules);
    fixture.detectChanges();

    await fixture.whenStable();
  });

  it('FE01 - should create', () => {
    expect(component).toBeTruthy();
  });

  it('FE02 - creates an independent draft', () => {

    expect(component.draftRules).toEqual(rules);
    expect(component.draftRules).not.toBe(rules);
    expect(component.draftRules[0]).not.toBe(rules[0]);
    expect(component.hasChanges).toBe(false);
  });

  it('FE03 - does not mutate official weights', () => {

    component.draftRules[0].weight = 100;

    expect(rules[0].weight).toBe(60);
    expect(component.hasChanges).toBe(true);
  });

  it('FE04 - detects multiple changes', () => {

    component.draftRules[0].weight = 100;
    component.draftRules[1].weight = 100;

    expect(component.hasChanges).toBe(true);
    expect(component.getTotalWeight()).toBe(415);
  });

  it('FE05 - normalizes active weights', () => {

    expect(component.getTotalWeight()).toBe(365);

    const normalized = component.draftRules.reduce(
      (sum, rule) =>
        sum + component.getNormalizedWeight(rule),
      0
    );

    expect(normalized).toBeCloseTo(100, 8);
  });

  it('FE06 - excludes disabled rules', () => {

    component.draftRules[0].enabled = false;

    expect(component.getTotalWeight()).toBe(305);

    expect(
      component.getNormalizedWeight(component.draftRules[0])
    ).toBe(0);
  });

  it('FE07 - cancel restores official values', () => {

    component.draftRules[0].weight = 100;
    component.draftRules[1].weight = 100;

    component.cancel();

    expect(component.draftRules).toEqual(rules);
    expect(component.hasChanges).toBe(false);
    expect(component.getTotalWeight()).toBe(365);
  });

  it('FE08 - emits the complete weight configuration', () => {

    let emitted: QualityRule[] = [];

    component.save.subscribe(value => emitted = value);

    component.draftRules[0].weight = 100;
    component.draftRules[1].weight = 100;

    component.saveAll();

    expect(emitted.length).toBe(5);
    expect(emitted[0].weight).toBe(100);
    expect(emitted[1].weight).toBe(100);
    expect(rules[0].weight).toBe(60);
    expect(rules[1].weight).toBe(90);
  });

  it('FE09 - emitted payload is independent', () => {

    component.save.subscribe(value => {
      value[0].weight = 0;
    });

    component.draftRules[0].weight = 100;
    component.saveAll();

    expect(component.draftRules[0].weight).toBe(100);
    expect(rules[0].weight).toBe(60);
  });

  it('FE10 - does not save unchanged weights', () => {

    let calls = 0;

    component.save.subscribe(() => calls++);
    component.saveAll();

    expect(calls).toBe(0);
  });

  it('FE11 - rejects zero active total', () => {

    let calls = 0;

    component.save.subscribe(() => calls++);

    component.draftRules.forEach(rule => {
      rule.weight = 0;
    });

    expect(component.isValid).toBe(false);

    component.saveAll();

    expect(calls).toBe(0);
  });

  it('FE12 - rejects negative weights', () => {

    let calls = 0;

    component.save.subscribe(() => calls++);
    component.draftRules[0].weight = -1;

    expect(component.isValid).toBe(false);

    component.saveAll();

    expect(calls).toBe(0);
  });

  it('FE13 - rejects weights above 100', () => {

    let calls = 0;

    component.save.subscribe(() => calls++);
    component.draftRules[0].weight = 101;

    expect(component.isValid).toBe(false);

    component.saveAll();

    expect(calls).toBe(0);
  });

  it('FE14 - blocks saving while busy', () => {

    let calls = 0;

    component.save.subscribe(() => calls++);
    component.draftRules[0].weight = 100;
    component.saving = true;

    component.saveAll();

    expect(calls).toBe(0);
  });

  it('FE15 - blocks cancel while busy', () => {

    component.draftRules[0].weight = 100;
    component.saving = true;

    component.cancel();

    expect(component.draftRules[0].weight).toBe(100);
    expect(component.hasChanges).toBe(true);
  });

  it('FE16 - synchronizes newly saved rules', () => {

    component.draftRules[0].weight = 100;

    const savedRules = rules.map(rule => ({
      ...rule,
      weight: rule.id === '1' ? 100 : rule.weight
    }));

    fixture.componentRef.setInput('rules', savedRules);
    fixture.detectChanges();

    expect(component.draftRules).toEqual(savedRules);
    expect(component.hasChanges).toBe(false);
    expect(component.getTotalWeight()).toBe(405);
  });
});
