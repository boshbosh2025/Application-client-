import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { ListConf } from './list-conf/list-conf';
import { Login } from './pages/login/login';
import { NotFound } from './pages/not-found/not-found';
import { Speakers } from './speakers/speakers';
import { Search } from './search/search';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'list-conferences', component: ListConf },
  { path: 'users', component: Speakers },
  { path: 'list-amis', component: Search },
  { path: 'login', component: Login },
  { path: '**', component: NotFound },
];