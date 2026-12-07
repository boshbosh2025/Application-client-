import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Conference } from '../models/conferences';
import { ConferenceService } from '../services/conference-service';

@Component({
  selector: 'app-list-conf',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './list-conf.html',
  styleUrl: './list-conf.css',
})
export class ListConf {
  private conferenceService = inject(ConferenceService);

  searchTerm = '';

  get conferences(): Conference[] {
    return this.conferenceService.list();
  }

  get filteredConferences(): Conference[] {
    const term = this.searchTerm.trim().toLowerCase();

    if (!term) {
      return this.conferences;
    }

    return this.conferences.filter((conference) =>
      conference.title.toLowerCase().includes(term) ||
      conference.description.toLowerCase().includes(term) ||
      conference.date.toLowerCase().includes(term),
    );
  }

  getAvailablePlaces(conference: Conference): number {
    return conference.nbrMax - conference.nbrReservation;
  }

  participate(conference: Conference): void {
    if (conference.nbrReservation < conference.nbrMax) {
      this.conferenceService.reserve(conference.id);
    }
  }

  getConferenceImage(conference: Conference): string {
    const imageById: Record<number, string> = {
      1: '/images/conferences/c1.svg',
      2: '/images/conferences/c2.svg',
      3: '/images/conferences/c3.svg',
      4: '/images/conferences/c4.svg',
    };

    return imageById[conference.id] ?? '/angular.svg';
  }

  handleImageError(event: Event): void {
    const image = event.target as HTMLImageElement;
    image.src = '/angular.svg';
  }
}
