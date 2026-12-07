import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Conference } from '../models/conferences';

@Injectable({
  providedIn: 'root',
})
export class ConferenceService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8081/api/conferences';

  readonly list = signal<Conference[]>([]);

  constructor() {
    this.loadAll();
  }

  loadAll(title?: string): void {
    this.http
      .get<Conference[]>(this.apiUrl, title ? { params: { title } } : {})
      .subscribe({
        next: (conferences) => this.list.set(conferences),
        error: () => this.list.set([]),
      });
  }

  getById(id: number) {
    return this.http.get<Conference>(`${this.apiUrl}/${id}`);
  }

  create(conference: Partial<Conference>): ReturnType<HttpClient['post']> {
    return this.http.post<Conference>(this.apiUrl, conference);
  }

  update(id: number, conference: Partial<Conference>) {
    return this.http.put<Conference>(`${this.apiUrl}/${id}`, conference);
  }

  delete(id: number) {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  addOrganizer(conferenceId: number, organizerId: number) {
    return this.http.put<Conference>(
      `${this.apiUrl}/${conferenceId}/organizers/${organizerId}`,
      {},
    );
  }

  removeOrganizer(conferenceId: number, organizerId: number) {
    return this.http.delete<Conference>(
      `${this.apiUrl}/${conferenceId}/organizers/${organizerId}`,
    );
  }

  reserve(id: number): void {
    this.http.post<Conference>(`${this.apiUrl}/${id}/reservations`, {}).subscribe((conference) => {
      this.replaceInList(conference);
    });
  }

  cancelReservation(id: number): void {
    this.http.delete<Conference>(`${this.apiUrl}/${id}/reservations`).subscribe((conference) => {
      this.replaceInList(conference);
    });
  }

  private replaceInList(updated: Conference): void {
    this.list.update((conferences) =>
      conferences.map((conference) =>
        conference.id === updated.id ? updated : conference,
      ),
    );
  }
}
