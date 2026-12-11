# Soul Fitness



Developer: João Marcos Carniel

GitHub: https://github.com/joaomcarniel/GymTrainingManagement

StudentId: 20082653

Dublin Business School



This project has been created as a solution for gyms and related fitness spaces. It uses the fiction name of Soul Fitness.





The entities used are: gyms, members, staff, logins, roles, workout\_plans, workout\_plan\_items, gym\_equipments, exercises and equipments



The stack used is Java on backend, Spring Boot, Spring Security, Spring Data JPA/Hibernate, thymeleaf, bootstrap, JavaScript, PostgreSQL and Maven.



The backup and ERD of the database is attached on the project so you can run the project on your own machine.



The project counts with 3 layers of access: member, staff and admin. As the names suggests, every access has different roles on the system.



For admin you can use User: admin, Password: admin

For member. User: member, Password: membermember

For staff. User: aine.nolan, Password: aineaine



These access are meant to be used for testing the system.



For the members access, the first page shown is the dashboard with informations about: active plans, total plans, total exercises, membership days.It also shows the Workout Plan and trainer observations if any. The members can see the gyms, equipments, exercises and the relation between gyms and equipments available. The members can only see theses pages.



For the staff access, they can add, edit or delete members, exercises and workoutplan since they are in contact with members in a daily bases. They can only see gyms, equipments and the relation between gym and equipments



For the admin access, all the access staff has plus they can edit, create or delete gyms, equipments and manage staff and logins deciding who can use the system.





The project has test layer where unit tests are executed.



ERD Included under the name of ERD\_GymManagement\_Database
Backup included under the name of Backup\_GymManagement\_Database

