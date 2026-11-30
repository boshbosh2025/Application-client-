import { Injectable } from '@angular/core';
import { Conference } from '../models/conferences';

@Injectable({
  providedIn: 'root',
})
export class ConferenceService {
  list: Conference[] = [
    new Conference(
      1,
      'conference Angular',
      'web dev conference and workshop',
      '12-06-2026',
      20,
      19,
      '/angular.svg',
    ),
    new Conference(
      2,
      'conference React',
      'web dev conference and workshop',
      '12-06-2026',
      20,
      20,
      'https://th.bing.com/th/id/OIP.NJSv6DGoKTloI8d8im98zgHaE3?w=245&h=180&c=7&r=0&o=7&pid=1.7&rm=3',
    ),
  ];
}
