import {
  Component,
  EventEmitter,
  Input,
  Output,
  OnChanges,
  SimpleChanges
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { QualityRule } from '../../../../core/models/quality-rule';

@Component({
  selector: 'app-rule-designer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rule-designer.html',
  styleUrl: './rule-designer.css'
})
export class RuleDesigner implements OnChanges {

  @Input() rules: QualityRule[] = [];
  @Input() saving = false;
  @Input() message = '';
  @Input() error = '';

  @Output() save = new EventEmitter<QualityRule[]>();

  draftRules: QualityRule[] = [];

  ngOnChanges(changes: SimpleChanges): void {

    if (changes['rules']) {
      this.resetDraft();
    }
  }

  resetDraft(): void {
    this.draftRules = this.rules.map(rule => ({
      ...rule,
      weight: Number(rule.weight)
    }));
  }

  getTotalWeight(): number {

    return this.draftRules
      .filter(rule => rule.enabled)
      .reduce(
        (sum, rule) => sum + Number(rule.weight),
        0
      );
  }

  getNormalizedWeight(rule: QualityRule): number {

    const total = this.getTotalWeight();

    if (!rule.enabled || total <= 0) {
      return 0;
    }

    return Number(rule.weight) / total * 100;
  }

  get hasChanges(): boolean {

    return this.draftRules.some(draft => {

      const original = this.rules.find(
        rule => rule.id === draft.id
      );

      return !original ||
        Number(original.weight) !== Number(draft.weight);
    });
  }

  get isValid(): boolean {

    return this.draftRules.length > 0 &&
      this.draftRules.every(rule => {

        const weight = Number(rule.weight);

        return Number.isFinite(weight) &&
          weight >= 0 &&
          weight <= 100;

      }) &&
      this.getTotalWeight() > 0;
  }

  saveAll(): void {

    if (this.saving || !this.hasChanges || !this.isValid) {
      return;
    }

    this.save.emit(
      this.draftRules.map(rule => ({ ...rule }))
    );
  }

  cancel(): void {

    if (this.saving) {
      return;
    }

    this.resetDraft();
  }
}
