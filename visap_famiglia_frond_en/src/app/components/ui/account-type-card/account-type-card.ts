import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-account-type-card',
  imports: [CommonModule],
  templateUrl: './account-type-card.html',
  styleUrl: './account-type-card.css'
})
export class AccountTypeCard {
  @Input() title: string = '';
  @Input() purpose: string = '';
  @Input() features: string[] = [];
  @Input() iconClass: string = '';
  @Input() isSelected: boolean = false;
  @Output() selected = new EventEmitter<void>();

  onSelect() {
    this.selected.emit();
  }
}
