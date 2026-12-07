import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Observable } from 'rxjs';

export interface Organizer {
  id?: number;
  name: string;
  email: string;
  picture: string;
  university: string;
}

@Injectable({
  providedIn: 'root',
})
export class OrganizerService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8081/api/organizers';

  readonly list = signal<Organizer[]>([]);

  constructor() {
    this.loadAll();
  }

  loadAll(): void {
    this.http.get<Organizer[]>(this.apiUrl).subscribe({
      next: (organizers) => this.list.set(organizers),
      error: () => this.list.set([]),
    });
  }

  getById(id: number): Observable<Organizer> {
    return this.http.get<Organizer>(`${this.apiUrl}/${id}`);
  }

  getConferences(id: number): Observable<unknown[]> {
    return this.http.get<unknown[]>(`${this.apiUrl}/${id}/conferences`);
  }

  create(organizer: Organizer): Observable<Organizer> {
    return this.http.post<Organizer>(this.apiUrl, organizer);
  }

  update(id: number, organizer: Organizer): Observable<Organizer> {
    return this.http.put<Organizer>(`${this.apiUrl}/${id}`, organizer);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
