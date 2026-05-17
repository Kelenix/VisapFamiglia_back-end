import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface ChildData {
  email: string;
  phone: string;
}

@Component({
  selector: 'app-child-info-card',
  imports: [CommonModule, FormsModule],
  templateUrl: './child-info-card.html',
  styleUrl: './child-info-card.css'
})
export class ChildInfoCard {
  @Input() childData: ChildData = { email: '', phone: '' };
  @Input() childIndex: number = 0;
  @Output() updateChild = new EventEmitter<ChildData>();
  @Output() removeChild = new EventEmitter<void>();

  onDataChange() {
    this.updateChild.emit(this.childData);
  }

  onRemoveChild() {
    this.removeChild.emit();
  }
}