import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute,Router } from '@angular/router';
import { TicketService } from '../../core/services/ticket.service';
import { ReactiveFormsModule, FormBuilder,FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth/auth.service';
@Component({
  standalone: true,
  selector: 'app-update-ticket',
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  template: `
  <div *ngIf="ticket" class="card ticket-container">

  <div class="update-header">

    <div>
      <h2>Ticket #{{ ticket.id }}</h2>
      <p class="ticket-subject">{{ ticket.subject }}</p>
    </div>

    <button class="btn-close" (click)="goBack()">Close</button>

  </div>
<div class="ticket-grid">

  <!-- LEFT SIDE -->
  <div class="ticket-left">

    <!-- DESCRIPTION -->
    <div class="section">
      <h3>Description</h3>
      <p class="desc">{{ ticket.description }}</p>
    </div>


    <!-- ATTACHMENTS -->
    <div class="section">

      <h3>Attachments</h3>

      <!-- Upload Box -->
      <div class="upload-box"
           (dragover)="onDragOver($event)"
           (drop)="onDrop($event)"
           (click)="fileInput.click()">

        <input type="file"
               #fileInput
               hidden
               (change)="onFileSelected($event)">

        <p class="upload-text">
               <span class="upload-icon">⌕</span>
                Drag & Drop files here
        </p>

        <p class="upload-or">or</p>

        <button
             type="button"
             class="btn-primary"
             (click)="$event.stopPropagation(); fileInput.click()">
              Choose File
        </button>

      </div>


      <!-- Attachment List -->
      <div class="attachment-list">

        <div *ngFor="let a of attachments"
             class="attachment-item">

          <div class="file-info">
            📄 {{ a.fileName }}
          </div>

          <div class="attachment-actions">

            <button class="btn-action"
                    (click)="previewAttachment(a)">
              Preview
            </button>

            <button class="btn-action"
                    (click)="downloadAttachment(a.id)">
              Download
            </button>

            <button class="btn-danger"
                    (click)="deleteAttachment(a.id)">
              Delete
            </button>

          </div>

        </div>

      </div>

    </div>

  </div>


  <!-- RIGHT SIDE -->
  <div class="ticket-right">

    <div class="section">

      <h3>Status</h3>

      <div class="workflow">

        <button *ngIf="ticket.status === 'OPEN'"
                class="btn-work"
                (click)="updateStatus('IN_PROGRESS')">
          ▶ Start Progress
        </button>

        <button *ngIf="ticket.status === 'IN_PROGRESS'"
                class="btn-work hold"
                (click)="updateStatus('ON_HOLD')">
          ⏸ Put On Hold
        </button>

        <button *ngIf="ticket.status === 'ON_HOLD'"
                class="btn-work"
                (click)="updateStatus('IN_PROGRESS')">
          ▶ Resume Work
        </button>

        <button *ngIf="ticket.status === 'IN_PROGRESS'"
                class="btn-work resolve"
                (click)="updateStatus('RESOLVED')">
          ✔ Resolve
        </button>

        <button *ngIf="ticket.status === 'RESOLVED'"
                class="btn-work close"
                (click)="updateStatus('CLOSED')">
          🔒 Close Ticket
        </button>

      </div>

    </div>

  </div>

</div>

<div class="section conversation-section">

<h3>Activity Timeline</h3>

<div class="timeline">

<div *ngFor="let t of timeline" class="timeline-item">

<div class="timeline-header">

<span class="user">
{{ t.createdBy }}
</span>

<span class="time">
{{ formatDate(t.createdAt) }}
</span>

</div>

<div class="timeline-message">
  <strong>{{ t.channel }}</strong> - {{ t.message }}
</div>

</div>

</div>

</div>


  <form [formGroup]="commentForm" (ngSubmit)="addComment()">

    <textarea
      formControlName="message"
      placeholder="Write a reply..."
      rows="3">
    </textarea>

    <button class="btn-primary">
      Add Comment
    </button>

  </form>

</div>

`,
  styles: [`
    .ticket-container {
  max-width: 900px;
}

.upload-icon {
  color: var(--text-color);
  margin-right: 4px;
}

.update-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.ticket-subject {
  color: var(--text-light);
  font-size: 14px;
}

.ticket-meta {
  margin-bottom: 20px;
}

.desc {
  margin-top: 5px;
}

.section {
  margin-top: 25px;
}



.comment-header {
display:flex;
justify-content:space-between;
font-size:12px;
color:#94a3b8;
margin-bottom:4px;
}

.comment-msg {
  font-size: 14px;
  color: var(--text-color);
}


textarea {
  width: 100%;
  margin-bottom: 10px;
  background: var(--card-bg);
  color: var(--text-color);
  border: 1px solid var(--border-color);
}

select {
  background: var(--card-bg);
  color: var(--text-color);
}

.btn-close {
  background: #ef4444;
  color: white;
  border: none;
  padding: 6px 14px;
  border-radius: 6px;
  cursor: pointer;
}

.workflow {
  display:flex;
  gap:10px;
  margin-top:10px;
}

.btn-work{
  background:#2563eb;
  color:white;
  border:none;
  padding:6px 12px;
  border-radius:6px;
  cursor:pointer;
}

.btn-work.hold{
  background:#f59e0b;
}

.btn-work.resolve{
  background:#16a34a;
}

.btn-work.close{
  background:#6b7280;
}

.attachment-list{
margin-top:10px;
}

.attachment-item{
display:flex;
justify-content:space-between;
align-items:center;
padding:8px;
border:1px solid var(--border-color);
border-radius:6px;
margin-bottom:6px;
}

.attachment-actions{
display:flex;
gap:8px;
}

.preview-modal{
position:fixed;
top:0;
left:0;
width:100%;
height:100%;
background:rgba(0,0,0,0.7);
display:flex;
align-items:center;
justify-content:center;
z-index:1000;
}

.preview-content{
background:white;
padding:20px;
border-radius:8px;
max-width:80%;
max-height:80%;
}

.preview-content img{
max-width:100%;
max-height:70vh;
}

.close-btn{
position:absolute;
top:20px;
right:20px;
background:red;
color:white;
border:none;
padding:5px 10px;
cursor:pointer;
}


.upload-box{
border:2px dashed #64748b;
padding:25px;
border-radius:10px;
text-align:center;
cursor:pointer;
transition:0.2s;
}

.upload-box:hover {
  border-color: #2563eb;
  background: var(--card-bg);
}

.upload-text{
font-size:14px;
margin-bottom:6px;
}

.upload-or{
font-size:12px;
color:#94a3b8;
margin-bottom:10px;
}

.file-info{
font-size:14px;
}

.btn-action{
background:#334155;
color:white;
border:none;
padding:4px 10px;
border-radius:5px;
cursor:pointer;
}

.conversation-section{
margin-top:30px;
}

.timeline{
border-left:2px solid #334155;
padding-left:15px;
margin-top:10px;
}

.timeline-item{
margin-bottom:12px;
padding-left:10px;
}

.timeline-header{
display:flex;
justify-content:space-between;
font-size:12px;
color:#94a3b8;
margin-bottom:3px;
}

.timeline-message {
  font-size: 14px;
  color: var(--text-color);
}

.comment-box{
background:var(--card-bg);
border:1px solid var(--border-color);
border-radius:8px;
padding:10px;
margin-bottom:10px;
}


  `]
})
export class UpdateTicketComponent implements OnInit {

  ticket: any;
  comments: any[] = [];
  allowedStatuses: string[] = [];
  commentForm: any;
  attachments: any[] = [];
selectedFile!: File;
showImagePreview = false;
imagePreviewUrl = '';
timeline: any[] = [];

  

  constructor(
    private route: ActivatedRoute,
    private ticketService: TicketService,
    private fb: FormBuilder,
    private auth: AuthService,
    private router: Router
  ) {
     this.commentForm = this.fb.group({
    message: ['']
  });

  }

 
  ngOnInit(): void {

  const idParam = this.route.snapshot.paramMap.get('id');

  if (!idParam) {
    console.error('Ticket ID missing in route');
    return;
  }

  const id = Number(idParam);

  if (isNaN(id)) {
    console.error('Invalid ticket ID');
    return;
  }

  this.loadTicket(id);
  this.loadComments(id);
  this.loadAttachments(id);
  this.loadTimeline(id);
}

onFileSelected(event: any) {

  const file = event.target.files[0];

  if(!file) return;

  this.selectedFile = file;

  this.uploadFile();

}

 loadTicket(id: number) {
  this.ticketService.getTicketById(id).subscribe(ticket => {
    this.ticket = ticket;
    this.setAllowedStatuses();
  });
}

  goBack() {
  this.router.navigate(['/dashboard/assigned-ticket']);
}

  loadComments(id: number) {
  this.ticketService.getComments(id).subscribe(comments => {
    this.comments = comments;
  });
}

 /*updateTicket() {

  const newStatus = this.ticket.status;
  const message = this.commentForm.value.message?.trim();

  this.ticketService.updateStatus(this.ticket.id, newStatus)
    .subscribe(() => {

      const finalMessage =
        message || `Status changed to ${newStatus}`;

      this.ticketService.addComment(this.ticket.id, finalMessage)
        .subscribe(() => {

          this.loadComments(this.ticket.id);
          this.loadTicket(this.ticket.id);
          this.commentForm.reset();

        });

    });

}*/

updateStatus(status: string) {

  this.ticketService
    .updateStatus(this.ticket.id, status)
    .subscribe(() => {

      this.loadTicket(this.ticket.id);
      this.loadTimeline(this.ticket.id);

      this.commentForm.reset();

    });

}

  addComment() {
  const msg = this.commentForm.value.message?.trim();

  if (!msg) return;

  this.ticketService.addComment(this.ticket.id, msg)
    .subscribe(() => {

      this.loadComments(this.ticket.id);
      this.loadTimeline(this.ticket.id);

      this.commentForm.reset();
    });
}

  setAllowedStatuses() {
    const role = this.auth.getRoles()[0];

    if (role === 'ADMIN') {
      this.allowedStatuses =
        ['OPEN', 'IN_PROGRESS', 'ON_HOLD', 'RESOLVED', 'CLOSED'];
    } else {
      switch (this.ticket.status) {
        case 'OPEN':
          this.allowedStatuses = ['OPEN', 'IN_PROGRESS'];
          break;
        case 'IN_PROGRESS':
          this.allowedStatuses = ['IN_PROGRESS', 'RESOLVED'];
          break;
        default:
          this.allowedStatuses = [this.ticket.status];
      }
    }
  }

  formatDate(dateArray: any) {

  if (!dateArray) return '';

  const date = new Date(
    dateArray[0],
    dateArray[1] - 1,
    dateArray[2],
    dateArray[3],
    dateArray[4],
    dateArray[5]
  );

  return date.toLocaleString();
}

loadAttachments(id: number) {

  this.ticketService.getAttachments(id)
    .subscribe(res => {

      this.attachments = res.data || [];

    });

}

uploadFile() {

  if (!this.selectedFile) return;

  this.ticketService
    .uploadAttachment(this.ticket.id, this.selectedFile)
    .subscribe(() => {

      this.loadAttachments(this.ticket.id);
      this.loadTimeline(this.ticket.id);

      this.selectedFile = null as any;

    });

}

deleteAttachment(id: number) {

  this.ticketService
    .deleteAttachment(id)
    .subscribe(() => {

      this.loadAttachments(this.ticket.id);
      this.loadTimeline(this.ticket.id);

    });

}

downloadAttachment(id: number) {

  this.ticketService.downloadAttachment(id)
    .subscribe(blob => {

      const url = window.URL.createObjectURL(blob);

      const a = document.createElement('a');
      a.href = url;
      a.download = 'file';
      a.click();

      window.URL.revokeObjectURL(url);

    });

}

previewAttachment(file: any) {

  this.ticketService.downloadAttachment(file.id)
    .subscribe(blob => {

      const url = window.URL.createObjectURL(blob);

      if (file.fileType.startsWith('image')) {

        this.imagePreviewUrl = url;
        this.showImagePreview = true;

      } else if (file.fileType === 'application/pdf') {

        window.open(url);

      } else {

        window.open(url);

      }

    });

}

onDragOver(event: DragEvent) {
  event.preventDefault();
}

onDragLeave(event: DragEvent) {
  event.preventDefault();
}

onDrop(event: DragEvent) {

  event.preventDefault();

  const file = event.dataTransfer?.files[0];

  if(!file) return;

  this.selectedFile = file;

  this.uploadFile();

}

loadTimeline(id: number) {

  this.ticketService
    .getInteractions(id)
    .subscribe(data => {

      this.timeline = data;

    });

}

}