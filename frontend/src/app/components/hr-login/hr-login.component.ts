import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-hr-login',
  templateUrl: './hr-login.component.html',
  styleUrls: ['./hr-login.component.css']
})
export class HrLoginComponent {
  username = '';
  password = '';

  constructor(private authService: AuthService, private router: Router) {}

  login() {
    this.authService.adminLogin({ username: this.username, password: this.password }).subscribe({
      next: (res) => {
        console.log('Admin login success', res);
        localStorage.setItem('adminToken', 'true');
        this.router.navigate(['/admin']);
      },
      error: (err) => {
        console.error('Admin login failed', err);
        alert('Invalid credentials');
      }
    });
  }
}
