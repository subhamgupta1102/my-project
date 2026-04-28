import { Routes } from '@angular/router';
import { AuthGuard } from './core/auth/auth.guard';
import { RoleGuard } from './core/auth/role.guard';

export const routes: Routes = [

  {
    path: 'login',
    loadComponent: () =>
      import('./modules/auth/login/login.component')
        .then(m => m.LoginComponent)
  },

  {
    path: 'admin',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN'] },
    loadComponent: () =>
      import('./modules/admin/admin.component')
        .then(m => m.AdminComponent)
  },

  {
    path: 'agent',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['AGENT'] },
    loadComponent: () =>
      import('./modules/agent/agent.component')
        .then(m => m.AgentComponent)
  },

  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },   // 🔴 COMMA ADDED HERE

  {
    path: 'dashboard',
    canActivate: [AuthGuard],
    loadComponent: () =>
      import('./layout/dashboard-layout.component')
        .then(m => m.DashboardLayoutComponent),
    children: [
      {
        path: 'create-ticket',
        loadComponent: () =>
          import('./modules/tickets/create-ticket.component')
            .then(m => m.CreateTicketComponent)
      },
     /* {
        path: 'update-ticket',
        loadComponent: () =>
          import('./modules/tickets/update-ticket.component')
            .then(m => m.UpdateTicketComponent)
      },*/
      {
        path: 'assigned-ticket',
        loadComponent: () =>
          import('./modules/tickets/assigned-ticket.component')
            .then(m => m.AssignedTicketComponent)
      },
      {
  path: 'create-user',
  canActivate: [AuthGuard, RoleGuard],
  data: { roles: ['ADMIN'] },
  loadComponent: () =>
    import('./modules/admin/create-user.component')
      .then(m => m.CreateUserComponent)
},

{
  path: 'update-ticket/:id',
  loadComponent: () =>
    import('./modules/tickets/update-ticket.component')
      .then(m => m.UpdateTicketComponent)
}


      
    ]
  }

];
