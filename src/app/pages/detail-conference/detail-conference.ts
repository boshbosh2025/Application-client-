import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { Conference } from '../../models/conferences';
import { ConferenceService } from '../../services/conference-service';
import { ConferenceParticipant, DetailsConference } from '../details-conference';

@Component({
  selector: 'app-detail-conference',
  imports: [RouterLink],
  templateUrl: './detail-conference.html',
  styleUrl: './detail-conference.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DetailConference {
  private readonly detailsService = inject(DetailsConference);
  private readonly conferenceService = inject(ConferenceService);
  private readonly currentRoute = inject(ActivatedRoute);

  readonly reservationsVisible = signal(false);

  readonly conferenceId = toSignal(
    this.currentRoute.paramMap.pipe(
      map((params) => {
        const id = Number(params.get('id'));
        return Number.isFinite(id) ? id : undefined;
      }),
    ),
    { initialValue: undefined },
  );

  readonly conference = computed(() => {
    const id = this.conferenceId();
    return id === undefined
      ? undefined
      : this.conferenceService.list().find((conference) => conference.id === id);
  });

  getAvailablePlaces(conference: Conference): number {
    return this.detailsService.getAvailablePlaces(conference);
  }

  getParticipants(conference: Conference): ConferenceParticipant[] {
    return this.detailsService.getParticipants(conference);
  }

  toggleReservations(): void {
    this.reservationsVisible.update((visible) => !visible);
  }

  reserve(conference: Conference): void {
    if (conference.nbrReservation < conference.nbrMax) {
      this.conferenceService.reserve(conference.id);
    }
  }

  cancelReservation(conference: Conference): void {
    if (conference.nbrReservation > 0) {
      this.conferenceService.cancelReservation(conference.id);
    }
  }
}
