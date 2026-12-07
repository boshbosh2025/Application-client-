-- Données d'exemple chargées à chaque démarrage (la base H2 est en mémoire).
-- Les id ne sont pas fournis : H2 les génère dans l'ordre d'insertion (1, 2, 3, ...),
-- ce qui évite les conflits de clé lors des futurs POST.

INSERT INTO organizer (name, email, picture, university) VALUES
  ('Badia Bouhdid',    'badia.bouhdid@esprit.tn',  '/images/organizers/o1.jpg', 'ESPRIT'),
  ('Sami Ben Salah',   'sami.bensalah@enit.tn',    '/images/organizers/o2.jpg', 'ENIT'),
  ('Amira Trabelsi',   'amira.trabelsi@insat.tn',  '/images/organizers/o3.jpg', 'INSAT'),
  ('Youssef Gharbi',   'youssef.gharbi@fst.tn',    '/images/organizers/o4.jpg', 'FST');

INSERT INTO conference (title, description, conference_date, nbr_max, nbr_reservation, picture) VALUES
  ('Spring Boot & Angular Day',
   'Une journée pour construire une application full stack : API REST Spring Boot et front Angular.',
   '2027-02-10', 120, 45, '/images/conferences/c1.svg'),
  ('Microservices with Spring Cloud',
   'Eureka, OpenFeign, API Gateway et Config Server : de la théorie à la pratique.',
   '2027-03-05', 80, 80, '/images/conferences/c2.svg'),
  ('AI for Software Engineering',
   'Comment les assistants IA transforment la conception, le test et la maintenance du logiciel.',
   '2027-04-18', 200, 12, '/images/conferences/c3.svg'),
  ('Agile & DevOps Summit',
   'Scrum, CI/CD et culture DevOps dans les équipes de développement.',
   '2027-05-22', 60, 0, '/images/conferences/c4.svg');

INSERT INTO conference_organizer (conference_id, organizer_id) VALUES
  (1, 1), (1, 2),
  (2, 1), (2, 3),
  (3, 3), (3, 4),
  (4, 2);
