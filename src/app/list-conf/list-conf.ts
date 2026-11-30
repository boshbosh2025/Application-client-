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
  conferences: Conference[] = this.conferenceService.list;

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
      conference.nbrReservation++;
    }
  }
}
