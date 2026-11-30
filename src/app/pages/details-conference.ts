import { inject, Injectable } from '@angular/core';
import { Conference } from '../models/conferences';
import { ConferenceService } from '../services/conference-service';

@Injectable({
  providedIn: 'root',
})
export class DetailsConference {
  private conferenceService = inject(ConferenceService);

  getById(id: number): Conference | undefined {
    return this.conferenceService.list.find((conference) => conference.id === id);
  }

  getAvailablePlaces(conference: Conference): number {
    return conference.nbrMax - conference.nbrReservation;
  }
}
