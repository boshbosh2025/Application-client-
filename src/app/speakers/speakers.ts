import { ChangeDetectionStrategy, Component } from '@angular/core';

interface UserProfile {
  id: number;
  name: string;
  role: string;
  email: string;
  initials: string;
  bio: string;
}

@Component({
  selector: 'app-speakers',
  imports: [],
  templateUrl: './speakers.html',
  styleUrl: './speakers.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Speakers {
  users: UserProfile[] = [
    {
      id: 1,
      name: 'Ameni Ben Ali',
      role: 'Experte Angular',
      email: 'ameni@example.com',
      initials: 'AB',
      bio: 'Développeuse front-end spécialisée dans Angular, les performances web et les applications accessibles.',
    },
    {
      id: 2,
      name: 'Ahmed Trabelsi',
      role: 'Développeur Full Stack',
      email: 'ahmed@example.com',
      initials: 'AT',
      bio: 'Ingénieur logiciel passionné par les architectures modernes, les API et les applications évolutives.',
    },
    {
      id: 3,
      name: 'Sarra Mansour',
      role: 'Designer UX/UI',
      email: 'sarra@example.com',
      initials: 'SM',
      bio: 'Designer d’expérience centrée sur l’ergonomie, la création de composants cohérents et l’accessibilité.',
    },
  ];

  selectedUser: UserProfile = this.users[0];

  selectUser(user: UserProfile): void {
    this.selectedUser = user;
  }
}
