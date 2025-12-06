import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { LoginRequest, RegisterRequest } from '../../models/student.model';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  credentials: LoginRequest = {
    email: '',
    password: ''
  };

  registerData: RegisterRequest = {
    username: '',
    password: '',
    email: ''
  };

  registerMode = false;
  loading = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {
    // Redirect if already authenticated
    if (this.authService.isAuthenticated()) {
      this.router.navigate(['/students']);
    }
  }

  onSubmit(): void {
    if (this.registerMode) {
      this.register();
    } else {
      this.login();
    }
  }

  login(): void {
    this.loading = true;
    this.errorMessage = '';

    this.authService.login(this.credentials).subscribe({
      next: (response) => {
        this.loading = false;
        this.router.navigate(['/students']);
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error.error?.message || 'Login failed. Please check your credentials.';
      }
    });
  }

  register(): void {
    this.loading = true;
    this.errorMessage = '';
    this.successMessage = '';

    console.log('Register data:', this.registerData);
    this.authService.register(this.registerData).subscribe({
      next: () => {
        this.loading = false;
        this.successMessage = 'Registration successful! Please login.';
        this.registerMode = false;
        this.registerData = { username: '', password: '', email: '' };
        this.credentials = { email: '', password: '' };
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error.error?.message || 'Registration failed. Please try again.';
      }
    });
  }

  toggleMode(): void {
    this.registerMode = !this.registerMode;
    this.errorMessage = '';
    this.successMessage = '';
    this.credentials = { email: '', password: '' };
  }
}
