import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-thank-you',
  templateUrl: './thank-you.component.html',
  styleUrls: ['./thank-you.component.css']
})
export class ThankYouComponent {

  constructor(private router: Router) {}

  editResponse() {
    // Navigate back to employee form for editing
    // In a real app, you might want to pass a flag or ID to enable 'edit mode'
    // For now, we just redirect as per requirement (functionality to be added later)
    this.router.navigate(['/employee-form']);
  }
}
