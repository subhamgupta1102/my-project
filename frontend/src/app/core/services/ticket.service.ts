import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class TicketService {

  private readonly API = 'http://localhost:8080/api/tickets';

  constructor(private http: HttpClient) {}

  /* ==========================
     CREATE TICKET
  ========================== */
  createTicket(data: any): Observable<number> {
    return this.http.post<any>(this.API, data).pipe(
      map(res => res?.data)   // return ticketId only
    );
  }

  /* ==========================
     GET ASSIGNED / USER TICKETS
  ========================== */
  getAssignedTickets(): Observable<any[]> {
    return this.http.get<any>(this.API).pipe(
      map(response => response?.data ?? [])
    );
  }

  /* ==========================
   GET SINGLE TICKET
========================== */
getTicketById(id: number) {
  return this.http.get<any>(`${this.API}/${id}`).pipe(
    map(res => res?.data)
  );
}

  /* ==========================
     UPDATE STATUS
  ========================== */
  updateStatus(id: number, status: string) {
  return this.http.put(
    `${this.API}/${id}/status?status=${status}`,
    {}
  );
}

 getComments(id: number) {
  return this.http.get<any>(`${this.API}/${id}/comments`)
    .pipe(map(res => res?.data ?? []));
}

addComment(id: number, message: string) {
  return this.http.post(
    `${this.API}/${id}/comments`,
    message,
    { headers: { 'Content-Type': 'text/plain' } }
  );
}

uploadAttachment(ticketId: number, file: File) {

  const formData = new FormData();
  formData.append('file', file);

  return this.http.post(
    `${this.API}/${ticketId}/attachments`,
    formData
  );
}

getAttachments(ticketId: number) {

  return this.http.get<any>(
    `${this.API}/${ticketId}/attachments`
  );

}

deleteAttachment(attachmentId: number) {

  return this.http.delete(
    `${this.API}/attachments/${attachmentId}`
  );

}

downloadAttachment(id: number) {
  return this.http.get(
    `${this.API}/attachments/${id}/download`,
    { responseType: 'blob' }
  );
}

/* ==========================
   GET INTERACTIONS (TIMELINE)
========================== */

getInteractions(ticketId: number) {

  return this.http.get<any>(
    `${this.API}/${ticketId}/interactions`
  ).pipe(
    map(res => res?.data ?? [])
  );

}



}