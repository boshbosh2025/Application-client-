import { ChangeDetectionStrategy, Component } from '@angular/core';
import { ListConf } from '../../list-conf/list-conf';

@Component({
  selector: 'app-home',
  imports: [ListConf],
  templateUrl: './home.html',
  styleUrl: './home.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Home {
  user = {
    nom: 'bachar',
    email: 'medbacharmh@email.com',
  };

  amis = ['bachar', 'boshra', 'zayneb'];

  notificationsCount = 2;
  showNotifications = false;

  toggleNotifications(): void {
    this.showNotifications = !this.showNotifications;
  }
}
