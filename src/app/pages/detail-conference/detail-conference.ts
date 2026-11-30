import { ChangeDetectionStrategy, Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Conference } from '../../models/conferences';
import { DetailsConference } from '../details-conference';

@Component({
  selector: 'app-detail-conference',
  imports: [RouterLink],
  templateUrl: './detail-conference.html',
  styleUrl: './detail-conference.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DetailConference implements OnInit {
  conference: Conference | undefined;

  constructor(
    private detailsService: DetailsConference,
    private currentRoute: ActivatedRoute,
  ) {}

  ngOnInit(): void {
    const idRecherche = this.currentRoute.snapshot.paramMap.get('id');
    console.log('ID cherché :', idRecherche);

    this.conference = this.detailsService.getById(Number(idRecherche));
    console.log(this.conference);
  }

  getAvailablePlaces(): number {
    if (!this.conference) {
      return 0;
    }

    return this.detailsService.getAvailablePlaces(this.conference);
  }
}
