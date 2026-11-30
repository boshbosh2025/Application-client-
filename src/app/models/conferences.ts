//DTO response backendside
//structure abstrecte

export class Conference {
  id: number;
  title: string;
  description: string;
  date: string;
  nbrMax: number;
  nbrReservation: number;
  picture: string;

  constructor(
    id: number,
    title: string,
    description: string,
    date: string,
    nbrMax: number,
    nbrReservation: number,
    picture: string,
  ) {
    this.id = id;
    this.title = title;
    this.description = description;
    this.date = date;
    this.nbrMax = nbrMax;
    this.nbrReservation = nbrReservation;
    this.picture = picture;
  }
}
