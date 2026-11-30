import { Injectable } from '@angular/core';
import { Conference } from '../models/conferences';

@Injectable({
  providedIn: 'root',
})
export class ConferenceService {
  list: Conference[] = [
    new Conference(
      1,
      'Conférence Angular',
      'Développement moderne d’applications web avec Angular et TypeScript.',
      '12-06-2026',
      20,
      19,
      '/angular.svg',
    ),
    new Conference(
      2,
      'Conférence Spring Boot',
      'Création d’API REST, sécurité et persistance avec Spring Boot.',
      '18-06-2026',
      25,
      16,
      'https://images.unsplash.com/photo-1515879218367-8466d910aaa4?auto=format&fit=crop&w=900&q=80',
    ),
    new Conference(
      3,
      'Conférence Power BI',
      'Analyse de données, tableaux de bord interactifs et visualisation avec Power BI.',
      '25-06-2026',
      30,
      21,
      'https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=900&q=80',
    ),
    new Conference(
      4,
      'Conférence Design UI/UX',
      'Conception d’interfaces modernes, ergonomiques et accessibles.',
      '02-07-2026',
      18,
      12,
      'https://images.unsplash.com/photo-1561070791-2526d30994b5?auto=format&fit=crop&w=900&q=80',
    ),
    new Conference(
      5,
      'Conférence RxJS',
      'Programmation réactive, observables et gestion des flux avec RxJS.',
      '08-07-2026',
      22,
      14,
      'https://images.unsplash.com/photo-1555066931-4365d14bab8c?auto=format&fit=crop&w=900&q=80',
    ),
  ];
}
