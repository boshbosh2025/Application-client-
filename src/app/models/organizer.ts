import { Component, inject } from '@angular/core';
import { OrganizerService } from '../services/organizer-service';

export class Organizer {
  id: number;
  name: string;
  email: string;
  picture: string;
  university: string;

  constructor(
    id: number,
    name: string,
    email: string,
    picture: string,
    university: string,
  ) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.picture = picture;
    this.university = university;
  }
}

@Component({
  selector: 'app-organizers',
  templateUrl: './organizer.html',
  styleUrls: ['./organizer.css'],
})
export class Organizers {
  private readonly organizerService = inject(OrganizerService);
  searchTerm = '';

  get listOrganizers() {
    return this.organizerService.list();
  }

  get filteredOrganizers() {
    const term = this.searchTerm.trim().toLowerCase();

    if (!term) {
      return this.listOrganizers;
    }

    return this.listOrganizers.filter(
      (organizer) =>
        organizer.name.toLowerCase().includes(term) ||
        organizer.university.toLowerCase().includes(term) ||
        organizer.email.toLowerCase().includes(term),
    );
  }

  updateSearch(event: Event): void {
    this.searchTerm = (event.target as HTMLInputElement).value;
  }

  getInitials(name: string): string {
    return name
      .split(' ')
      .filter(Boolean)
      .map((part) => part[0])
      .join('')
      .slice(0, 2)
      .toUpperCase();
  }

  deleteOrganizer(id: number | undefined, name: string): void {
    if (id !== undefined && window.confirm(`Supprimer ${name} ?`)) {
      this.organizerService.delete(id).subscribe(() => {
        this.organizerService.loadAll();
      });
    }
  }
}