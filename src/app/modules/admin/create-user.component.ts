import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  ReactiveFormsModule,
  FormBuilder,
  Validators,
  FormGroup
} from '@angular/forms';
import { UserService } from '../../core/services/user.service';

@Component({
  selector: 'app-create-user',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],

  template: `
  <div class="card">
    <h2>Create User</h2>

    <form [formGroup]="userForm" (ngSubmit)="onSubmit()">

      <!-- Name -->
      <div class="form-group">
        <label>Full Name</label>
        <input type="text" formControlName="name" />
        <small class="error" *ngIf="submitted && f['name'].errors">
          Name is required
        </small>
      </div>

      <!-- Email -->
      <div class="form-group">
        <label>Email</label>
        <input type="email" formControlName="email" />
        <small class="error" *ngIf="submitted && f['email'].errors">
          Valid email is required
        </small>
      </div>

      <!-- Password -->
      <div class="form-group">
        <label>Password</label>
        <input type="password" formControlName="password" />
        <small class="error" *ngIf="submitted && f['password'].errors">
          Password is required
        </small>
      </div>

      <!-- Mobile -->
      <div class="form-group">
        <label>Mobile Number</label>
        <input type="text" formControlName="mobileNumber" maxlength="10" />
        <small class="error" *ngIf="submitted && f['mobileNumber'].errors">
          Enter valid 10 digit mobile number
        </small>
      </div>

      <!-- Aadhaar -->
      <div class="form-group">
        <label>Aadhaar Number</label>
        <input type="text" formControlName="aadhaarNumber" maxlength="12" />
        <small class="error" *ngIf="submitted && f['aadhaarNumber'].errors">
          Enter valid 12 digit Aadhaar
        </small>
      </div>

      <!-- Role -->
      <div class="form-group">
        <label>Role</label>
        <select formControlName="role">
          <option value="ADMIN">ADMIN</option>
          <option value="AGENT">AGENT</option>
        </select>
      </div>

      <button type="submit" [disabled]="loading">
        {{ loading ? 'Creating...' : 'Create User' }}
      </button>

    </form>

    <p class="success" *ngIf="successMessage">
      {{ successMessage }}
    </p>

    <p class="error" *ngIf="errorMessage">
      {{ errorMessage }}
    </p>
  </div>
  `,

  styles: [`
    .card {
      max-width: 450px;
      background: white;
      padding: 25px;
      border-radius: 8px;
      box-shadow: 0 4px 12px rgba(0,0,0,0.08);
    }

    .form-group {
      display: flex;
      flex-direction: column;
      margin-bottom: 15px;
    }

    input, select {
      padding: 8px;
      border: 1px solid #ccc;
      border-radius: 4px;
      font-size: 14px;
    }

    button {
      padding: 10px;
      border: none;
      background: #2563eb;
      color: white;
      border-radius: 4px;
      cursor: pointer;
      font-weight: 600;
    }

    button:disabled {
      background: #94a3b8;
      cursor: not-allowed;
    }

    .error {
      color: #dc2626;
      font-size: 12px;
      margin-top: 4px;
    }

    .success {
      color: #16a34a;
      margin-top: 15px;
    }
  `]
})
export class CreateUserComponent {

  userForm: FormGroup;
  successMessage = '';
  errorMessage = '';
  loading = false;
  submitted = false;

  constructor(
    private fb: FormBuilder,
    private userService: UserService
  ) {
    this.userForm = this.fb.group({
      name: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required],
      mobileNumber: ['', [
        Validators.required,
        Validators.pattern(/^[0-9]{10}$/)
      ]],
      aadhaarNumber: ['', [
        Validators.required,
        Validators.pattern(/^[0-9]{12}$/)
      ]],
      role: ['AGENT', Validators.required]
    });
  }

  get f() {
    return this.userForm.controls;
  }

  onSubmit(): void {

    this.submitted = true;
    this.successMessage = '';
    this.errorMessage = '';

    if (this.userForm.invalid) return;

    this.loading = true;

    this.userService.createUser(this.userForm.value).subscribe({
      next: () => {
  this.loading = false;
  alert('User created successfully!'); // 🔥 SUCCESS POPUP
  this.userForm.reset({ role: 'AGENT' });
  this.submitted = false;
},
      error: (err) => {
  this.loading = false;

  const message =
    err?.error?.message ||
    err?.error ||
    'Something went wrong. Please try again.';

  alert(message);  // 🔥 POPUP
}
    });
  }
}