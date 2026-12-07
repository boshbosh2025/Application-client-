import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { ListConf } from './list-conf/list-conf';
import { Login } from './pages/login/login';
import { NotFound } from './pages/not-found/not-found';
import { Speakers } from './speakers/speakers';
import { Search } from './search/search';
import { DetailConference } from './pages/detail-conference/detail-conference';
import { Organizers } from './models/organizer';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'list-conferences', component: ListConf },
  { path: 'detail/:id', component: DetailConference },
  { path: 'users', component: Speakers },
  { path: 'list-amis', component: Search },
  { path: 'login', component: Login },
  { path: 'organizers', component: Organizers },
  { path: '**', component: NotFound },
];