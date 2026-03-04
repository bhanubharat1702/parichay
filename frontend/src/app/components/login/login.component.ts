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

  constructor(private authService: AuthService, private router: Router) {}

  login() {
    const value = (this.email || '').trim();
    
    if (!value.endsWith('@intellectdesign.com')) {
      alert('Only emails ending with @intellectdesign.com are allowed.');
      return;
    }

    const userId = value;
    localStorage.setItem('userEmail', userId);
    this.router.navigate(['/employee-form']);

    this.authService.userLogin(userId).subscribe({ error: () => {} });
  }
}
