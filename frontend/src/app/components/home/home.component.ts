import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent {
  constructor(private router: Router) {}

  openFormForTesting() {
    if (localStorage.getItem('userEmail') === null) {
      localStorage.setItem('userEmail', 'guest');
    }
    this.router.navigate(['/employee-form']);
  }
}
