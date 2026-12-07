import { inject, Injectable } from '@angular/core';
import { Conference } from '../models/conferences';
import { ConferenceService } from '../services/conference-service';

export interface ConferenceParticipant {
  id: number;
  name: string;
  initials: string;
  field: string;
}

@Injectable({
  providedIn: 'root',
})
export class DetailsConference {
  private conferenceService = inject(ConferenceService);

  private readonly participantNames = [
    'Ameni Ben Ali',
    'Ahmed Trabelsi',
    'Sarra Mansour',
    'Youssef Gharbi',
    'Ines Bouazizi',
    'Mehdi Kacem',
    'Nour Chikhaoui',
    'Rania Jebali',
    'Omar Abidi',
    'Lina Hamdi',
    'Walid Sassi',
    'Mayssa Ayari',
    'Taha Mhiri',
    'Hela Ben Salem',
    'Karim Dhouibi',
    'Eya Guesmi',
    'Nabil Fourati',
    'Salma Chaabane',
    'Fares Mejri',
    'Meriem Louati',
  ];

  getById(id: number): Conference | undefined {
    return this.conferenceService.list().find((conference) => conference.id === id);
  }

  getAvailablePlaces(conference: Conference): number {
    return conference.nbrMax - conference.nbrReservation;
  }

  getParticipants(conference: Conference): ConferenceParticipant[] {
    return this.participantNames
      .slice(0, conference.nbrReservation)
      .map((name, index) => {
        const initials = name
          .split(' ')
          .map((part) => part[0])
          .join('')
          .slice(0, 2);

        return {
          id: index + 1,
          name,
          initials,
          field: 'Étudiant(e) en informatique',
        };
      });
  }
}
