import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email: string = '';
  errorMessage: string = '';

  constructor(private authService: AuthService, private router: Router) {}

  login() {
    this.errorMessage = '';
    const value = (this.email || '').trim();
    
    if (!value || !value.endsWith('@intellectdesign.com')) {
      this.errorMessage = 'unauthorized email please verify';
      return;
    }

    const userId = value;
    localStorage.setItem('userEmail', userId);
    this.router.navigate(['/employee-form']);

    this.authService.userLogin(userId).subscribe({ error: () => {} });
  }
}
