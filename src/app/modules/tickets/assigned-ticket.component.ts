import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { TicketService } from '../../core/services/ticket.service';

@Component({
  selector: 'app-assigned-ticket',
  standalone: true,
  imports: [CommonModule],
  template: `
  <div class="page-header">
    <h2>Assigned Tickets</h2>
    <p class="total">Total: {{ tickets?.length }}</p>
  </div>

<div *ngIf="!tickets" class="card">
  Loading ticket...
</div>

<div *ngIf="!loading && tickets.length > 0; else noData">
      <div *ngFor="let ticket of tickets" class="ticket-card">

      <div class="ticket-left">
        <div class="ticket-id">#{{ ticket.id }}</div>
        <div class="ticket-subject">{{ ticket.subject }}</div>
      </div>

      <div class="ticket-right">

        <span class="status-badge"
              [ngClass]="getStatusClass(ticket.status)">
          {{ ticket.status }}
        </span>

        <button class="btn-view"
                (click)="viewTicket(ticket.id)">
          View
        </button>

      </div>

    </div>

  </div>

  <ng-template #noData>
    <div *ngIf="!loading && tickets.length === 0">
  No assigned tickets found.
</div>
  </ng-template>
  `,
  styles: [`

    .page-header {
      margin-bottom: 20px;
    }

    .total {
      color: #6b7280;
      font-size: 14px;
    }

    .ticket-card {
      background: var(--card-bg);
      color: var(--text-color);
      border-radius: 10px;
      padding: 16px;
      margin-bottom: 15px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      box-shadow: 0 4px 10px rgba(0,0,0,0.05);
      transition: 0.2s ease;
    }

    .ticket-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 6px 14px rgba(0,0,0,0.08);
    }

    .ticket-id {
      font-weight: 600;
      font-size: 14px;
      color: #2563eb;
    }

    .ticket-subject {
      font-size: 15px;
  color: var(--text-light);
      margin-top: 4px;
    }

    .ticket-right {
      display: flex;
      align-items: center;
      gap: 15px;
    }

    .status-badge {
      padding: 5px 12px;
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;
      color: white;
    }

    .status-open {
      background: #3b82f6;
    }

    .status-progress {
      background: #f59e0b;
    }

    .status-resolved {
      background: #16a34a;
    }

    .status-closed {
      background: #6b7280;
    }

    .btn-view {
      background: #111827;
      color: white;
      border: none;
      padding: 6px 14px;
      border-radius: 6px;
      cursor: pointer;
      font-weight: 500;
      transition: 0.2s;
    }

    .btn-view:hover {
      background: #2563eb;
    }

    .empty-state {
      background: white;
      padding: 40px;
      text-align: center;
      border-radius: 10px;
      color: #6b7280;
    }


   .section {
  margin-top: 20px;
}

.comment-box {
  padding: 10px;
  border: 1px solid var(--border-color);
  border-radius: 6px;
  margin-bottom: 10px;
  background: var(--card-bg);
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

.update-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.btn-close {
  background: #ef4444;
  color: white;
  border: none;
  padding: 6px 14px;
  border-radius: 6px;
  cursor: pointer;
}




  `]
})
export class AssignedTicketComponent implements OnInit {

  tickets: any[] = [];
  loading = true;

  constructor(
    private ticketService: TicketService,
    private router: Router
  ) {}

  ngOnInit(): void {
  this.ticketService.getAssignedTickets().subscribe({
    next: (data) => {
      this.tickets = data;
      this.loading = false;
    },
    error: () => {
      this.tickets = [];
      this.loading = false;
    }
  });
}

  viewTicket(id: number) {
    this.router.navigate(['/dashboard/update-ticket', id]);
  }

  getStatusClass(status: string) {
    if (status === 'OPEN') return 'status-open';
    if (status === 'IN_PROGRESS') return 'status-progress';
    if (status === 'RESOLVED') return 'status-resolved';
    if (status === 'CLOSED') return 'status-closed';
    return '';
  }
}