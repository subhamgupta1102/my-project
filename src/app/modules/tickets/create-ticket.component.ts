import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { TicketService } from '../../core/services/ticket.service';
import { AuthService } from '../../core/auth/auth.service';
import { UserService } from '../../core/services/user.service';


@Component({
  standalone: true,
  selector: 'app-create-ticket',
  imports: [CommonModule, ReactiveFormsModule],
  template: `
  <div class="card">

    <h2>Create Ticket</h2>

    <form [formGroup]="ticketForm" (ngSubmit)="submit()">

      <!-- SUBJECT -->
      <div class="form-group">
        <label>Subject *</label>

        <input
          formControlName="subject"
          maxlength="200"
          (blur)="ticketForm.get('subject')?.markAsTouched()"
        />

        <div class="error-text"
             *ngIf="ticketForm.get('subject')?.touched && ticketForm.get('subject')?.errors">

          <div *ngIf="ticketForm.get('subject')?.errors?.['required']">
            Subject is required
          </div>

          <div *ngIf="ticketForm.get('subject')?.errors?.['minlength']">
            Minimum 5 characters required
          </div>

          <div *ngIf="ticketForm.get('subject')?.errors?.['maxlength']">
            Maximum 200 characters allowed
          </div>

        </div>
      </div>

      <!-- DESCRIPTION -->
      <div class="form-group">
        <label>Description *</label>

        <textarea
          formControlName="description"
          rows="4"
          maxlength="2000"
          (blur)="ticketForm.get('description')?.markAsTouched()"
        ></textarea>
      </div>

      <!-- PRIORITY -->
      <div class="form-group">
        <label>Priority</label>
        <select formControlName="priority">
          <option value="LOW">LOW</option>
          <option value="MEDIUM">MEDIUM</option>
          <option value="HIGH">HIGH</option>
          <option value="CRITICAL">CRITICAL</option>
        </select>
      </div>

      <!-- SOURCE -->
      <div class="form-group">
        <label>Source</label>
        <select formControlName="source">
          <option value="WEB">WEB</option>
          <option value="EMAIL">EMAIL</option>
          <option value="PHONE">PHONE</option>
        </select>
      </div>

      <!-- ADMIN ONLY -->
      <div class="form-group" *ngIf="isAdmin()">
        <label>Assign Agent *</label>

        <select
          formControlName="assignedAgentEmail"
          (blur)="ticketForm.get('assignedAgentEmail')?.markAsTouched()"
        >
          <option value="">-- Select Agent --</option>
          <option *ngFor="let agent of agents" [value]="agent">
            {{ agent }}
          </option>
        </select>
      </div>

     <!-- ATTACHMENTS -->
<div class="form-group">

<label>Attachments</label>

<div class="upload-box"
     (dragover)="onDragOver($event)"
     (drop)="onDrop($event)"
     (click)="fileInput.click()">

<input type="file"
       #fileInput
       hidden
       multiple
       (change)="onFileSelected($event)" />

<div class="upload-content">

<p class="upload-icon">📎</p>
<p class="upload-text">Drag & Drop files here</p>
<p class="upload-or">or</p>

<button type="button" class="btn-primary">
Choose Files
</button>

</div>

</div>

<div *ngIf="selectedFiles.length > 0" class="attachment-preview">

<div *ngFor="let file of selectedFiles" class="file-item">
📄 {{ file.name }}
</div>

</div>

</div>
      

      <button class="btn-primary"
              [disabled]="loading || ticketForm.invalid">

        {{ loading ? 'Creating...' : 'Create Ticket' }}

      </button>

      <div class="success-text" *ngIf="successMessage">
        {{ successMessage }}
      </div>

      <div class="error-text" *ngIf="errorMessage">
        {{ errorMessage }}
      </div>

    </form>
  </div>
  `,
  styles: [`

.upload-box{
border:2px dashed #64748b;
padding:25px;
border-radius:10px;
text-align:center;
cursor:pointer;
transition:0.2s;
}

.upload-box:hover{
border-color:#2563eb;
background:#1e293b;
}

.upload-content{
display:flex;
flex-direction:column;
align-items:center;
gap:8px;
}

.upload-icon{
font-size:28px;
}

.upload-text{
font-size:14px;
color:#cbd5f5;
}

.upload-or{
font-size:12px;
color:#94a3b8;
}

.attachment-preview{
margin-top:12px;
}

.file-item{
background:#1e293b;
padding:6px 10px;
border-radius:6px;
margin-bottom:5px;
font-size:13px;
}

`]
})
export class CreateTicketComponent implements OnInit {

  loading = false;
  successMessage = '';
  errorMessage = '';

  agents: string[] = [];
  selectedFiles: File[] = [];

  ticketForm: any;

  constructor(
    private fb: FormBuilder,
    private ticketService: TicketService,
    private auth: AuthService,
    private userService: UserService
  ) {

    this.ticketForm = this.fb.group({
      subject: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(200)]],
      description: ['', [Validators.required, Validators.minLength(10), Validators.maxLength(2000)]],
      priority: ['MEDIUM', Validators.required],
      source: ['WEB', Validators.required],
      assignedAgentEmail: ['']
    });

  }

  ngOnInit(): void {
    if (this.isAdmin()) {
      this.loadAgents();
    }
  }

  loadAgents() {
    this.userService.getAgents().subscribe({
      next: (res) => this.agents = res,
      error: () => this.errorMessage = 'Failed to load agents'
    });
  }

  isAdmin(): boolean {
    return this.auth.getRoles()?.includes('ADMIN') ?? false;
  }

  onFileSelected(event: any) {

  const files = event.target.files;

  if (!files) return;

  for (let i = 0; i < files.length; i++) {
    this.selectedFiles.push(files[i]);
  }

}

  submit(): void {

    if (this.ticketForm.invalid) {
      this.ticketForm.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.successMessage = '';
    this.errorMessage = '';

    this.ticketService.createTicket(this.ticketForm.value).subscribe({

      next: (ticketId: number) => {

        if (this.selectedFiles.length === 0) {
          this.finish(ticketId);
          return;
        }

        let uploadCount = 0;

        this.selectedFiles.forEach(file => {

          this.ticketService
            .uploadAttachment(ticketId, file)
            .subscribe({

              next: () => {
                uploadCount++;

                if (uploadCount === this.selectedFiles.length) {
                  this.finish(ticketId);
                }
              },

              error: () => {
                this.errorMessage = 'Attachment upload failed';
                this.loading = false;
              }

            });

        });

      },

      error: (err) => {
        this.loading = false;
        this.errorMessage =
          err?.error?.message ||
          'Something went wrong';
      }

    });

  }

  finish(ticketId: number) {

    this.loading = false;

    this.successMessage =
      `Ticket created successfully (ID: ${ticketId})`;

    this.ticketForm.reset({
      priority: 'MEDIUM',
      source: 'WEB'
    });

    this.selectedFiles = [];

  }

  onDragOver(event: DragEvent) {
  event.preventDefault();
}

onDrop(event: DragEvent) {

  event.preventDefault();

  const files = event.dataTransfer?.files;

  if (!files) return;

  for (let i = 0; i < files.length; i++) {
    this.selectedFiles.push(files[i]);
  }

}

}