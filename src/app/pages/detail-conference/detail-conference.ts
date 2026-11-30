import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { Conference } from '../../models/conferences';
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
  private readonly currentRoute = inject(ActivatedRoute);

  readonly reservationsVisible = signal(false);

  readonly conference = toSignal(
    this.currentRoute.paramMap.pipe(
      map((params) => {
        const id = Number(params.get('id'));
        const conference = Number.isFinite(id)
          ? this.detailsService.getById(id)
          : undefined;

        this.reservationsVisible.set(false);
        return conference;
      }),
    ),
    { initialValue: undefined },
  );

  getAvailablePlaces(conference: Conference): number {
    return this.detailsService.getAvailablePlaces(conference);
  }

  getParticipants(conference: Conference): ConferenceParticipant[] {
    return this.detailsService.getParticipants(conference);
  }

  toggleReservations(): void {
    this.reservationsVisible.update((visible) => !visible);
  }
}
