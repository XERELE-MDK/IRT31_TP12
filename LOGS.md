# LOGS.md — TP 12 : logs SQL commentés et vérifications en base

**Étudiant :** Mohamed Elhafed Kah — matricule ESP 251015

Base : MariaDB, schéma `hb-05-many-to-many` recréé avec `sql/script.sql` avant la séquence.
Exercices lancés **dans l'ordre** ci-dessous, un seul appel décommenté à la fois dans le `CommandLineRunner`.
Logs obtenus avec `logging.level.org.hibernate.SQL=trace` et `logging.level.org.hibernate.orm.jdbc.bind=trace`.

---

## Exercice 5.1 — Mapping `@ManyToMany`

L'application démarre sans erreur de mapping (`Course.students` avec `@JoinTable`, `Student.courses` avec `mappedBy = "students"`).

---

## Exercice 5.2 — Créer un cours et ses étudiants

Appel : `createCourseAndStudents(appDAO)`

```
Saving course: Course{id=0, title='Mathématiques'}
associated students: [Student{id=0, firstName='Ali', ...}, Student{id=0, firstName='Mariem', ...}]
insert into course (instructor_id,title) values (?,?)
binding parameter (2:VARCHAR) <- [Mathématiques]
insert into student (email,first_name,last_name) values (?,?,?)
binding parameter (2:VARCHAR) <- [Ali]
insert into student (email,first_name,last_name) values (?,?,?)
binding parameter (2:VARCHAR) <- [Mariem]
insert into course_student (course_id,student_id) values (?,?)
binding parameter (1:INTEGER) <- [1]
binding parameter (2:INTEGER) <- [1]
insert into course_student (course_id,student_id) values (?,?)
binding parameter (1:INTEGER) <- [1]
binding parameter (2:INTEGER) <- [2]
Done!
```

**Analyse :** un seul `save(course)` donne 1 `insert` course + 2 `insert` student (cascade `PERSIST`) + **2 `insert` dans `course_student`**, écrits par Hibernate.

```
SELECT * FROM course_student;
+-----------+------------+
| course_id | student_id |
+-----------+------------+
|         1 |          1 |
|         1 |          2 |
+-----------+------------+
```

---

## Exercice 5.3 — Récupérer avec `JOIN FETCH`

Appel : `findCourseAndStudents(appDAO)` (id = 1)

```
select c1_0.id,c1_0.instructor_id,s1_0.course_id,s1_1.id,s1_1.email,s1_1.first_name,s1_1.last_name,c1_0.title
  from course c1_0
  join course_student s1_0 on c1_0.id=s1_0.course_id
  join student s1_1 on s1_1.id=s1_0.student_id
  where c1_0.id=?
binding parameter (1:INTEGER) <- [1]
Course: Course{id=1, title='Mathématiques'}
Students: [Student{id=1, firstName='Ali', ...}, Student{id=2, firstName='Mariem', ...}]
```

**Analyse :** **une seule requête** avec deux `join`. L'affichage de `getStudents()` ne déclenche aucune requête : la collection est déjà chargée.

Sens inverse, `findStudentAndCourses(appDAO)` (id = 2) :

```
select s1_0.id,c1_0.student_id,c1_1.id,c1_1.instructor_id,c1_1.title,s1_0.email,s1_0.first_name,s1_0.last_name
  from student s1_0
  join course_student c1_0 on s1_0.id=c1_0.student_id
  join course c1_1 on c1_1.id=c1_0.course_id
  where s1_0.id=?
binding parameter (1:INTEGER) <- [2]
Student: Student{id=2, firstName='Mariem', lastName='Sidi', email='mariem@test.com'}
Courses: [Course{id=1, title='Mathématiques'}]
```

---

## Exercice 5.4 A — Ajouter des cours à un étudiant (`merge`)

Appel : `addMoreCoursesForStudent(appDAO)` (étudiant id = 2)

```
select ... from student s1_0 join course_student ... where s1_0.id=?      <- findStudentAndCoursesByStudentId
Updating student: Student{id=2, firstName='Mariem', ...}
select ... from student s1_0 left join course_student ... where s1_0.id=? <- merge : relit l'état en base
insert into course (instructor_id,title) values (?,?)
binding parameter (2:VARCHAR) <- [Physique]
insert into course (instructor_id,title) values (?,?)
binding parameter (2:VARCHAR) <- [Chimie]
insert into course_student (course_id,student_id) values (?,?)
binding parameter (1:INTEGER) <- [2]
binding parameter (2:INTEGER) <- [2]
insert into course_student (course_id,student_id) values (?,?)
binding parameter (1:INTEGER) <- [3]
binding parameter (2:INTEGER) <- [2]
Done!
```

**Analyse :** `merge` insère les 2 nouveaux cours (cascade `MERGE`) puis **seulement les 2 lignes manquantes** de jonction.

```
SELECT * FROM course_student;
+-----------+------------+
| course_id | student_id |
+-----------+------------+
|         1 |          1 |
|         1 |          2 |
|         2 |          2 |
|         3 |          2 |
+-----------+------------+
```

---

## Exercice 5.4 B — Supprimer un cours

Appel : `deleteCourseTp12(appDAO)` (cours id = 3, « Chimie »)

```
Deleting course id: 3
select ... from course c1_0 left join instructor ... where c1_0.id=?
select r1_0.course_id,r1_0.id,r1_0.comment from review r1_0 where r1_0.course_id=?
delete from course_student where course_id=?
binding parameter (1:INTEGER) <- [3]
delete from course where id=?
binding parameter (1:INTEGER) <- [3]
Done!
```

**Analyse :** Hibernate supprime d'abord **les lignes de jonction du cours**, puis le cours. **Aucun `delete from student`** (pas de `REMOVE`).

```
SELECT * FROM student;                 SELECT * FROM course_student;
+----+------------+-----------+        +-----------+------------+
| id | first_name | last_name |        | course_id | student_id |
+----+------------+-----------+        +-----------+------------+
|  1 | Ali        | Ahmed     |        |         1 |          1 |
|  2 | Mariem     | Sidi      |        |         1 |          2 |
+----+------------+-----------+        |         2 |          2 |
                                       +-----------+------------+
```

---

## Exercice 5.4 C — Supprimer un étudiant en rompant les associations

Appel : `deleteStudent(appDAO)` (étudiant id = 1, « Ali », inscrit en Mathématiques)

```
Deleting student id: 1
select s1_0.id,s1_0.email,s1_0.first_name,s1_0.last_name from student s1_0 where s1_0.id=?
select c1_0.student_id,c1_1.id,... from course_student c1_0 join course c1_1 ... where c1_0.student_id=?   <- student.getCourses()
select s1_0.course_id,s1_1.id,... from course_student s1_0 join student s1_1 ... where s1_0.course_id=?   <- course.getStudents()
delete from course_student where course_id=?
binding parameter (1:INTEGER) <- [1]
insert into course_student (course_id,student_id) values (?,?)
binding parameter (1:INTEGER) <- [1]
binding parameter (2:INTEGER) <- [2]
delete from student where id=?
binding parameter (1:INTEGER) <- [1]
Done!
```

**Analyse :**
- Aucune erreur FK : les lignes de jonction d'Ali disparaissent, le cours reste.
- `students` est une `List` (un « bag ») : pour retirer un élément, Hibernate **supprime toutes les lignes du cours puis réinsère celles qui restent** (ici Mariem). Avec un `Set`, il ferait un seul `delete` ciblé.

```
SELECT * FROM course_student;
+-----------+------------+
| course_id | student_id |
+-----------+------------+
|         1 |          2 |
|         2 |          2 |
+-----------+------------+
```

**Contre-épreuve (boucle de rupture commentée temporairement, étudiant id = 2) :**

```
delete from student where id=?
binding parameter (1:INTEGER) <- [2]
org.springframework.dao.DataIntegrityViolationException: could not execute statement [(conn=70) Cannot delete or update a parent row:
  a foreign key constraint fails (`hb-05-many-to-many`.`course_student`, CONSTRAINT `FK_STUDENT_05` FOREIGN KEY (`student_id`) REFERENCES `student` (`id`) ...)]
```

Sans rompre l'association, Hibernate ne touche pas à `course_student` (côté inverse) → **violation de FK**. La transaction est annulée (code remis en état ensuite).

---

## Exercice 5.5 — Fetch EAGER vs LAZY

Appel : `findCourseLazyOrEager(appDAO)` (cours id = 1). Le DAO fait `find()`, affiche un repère, puis lit `getStudents()`.

**LAZY (défaut de `@ManyToMany`) :**

```
>>> appel de find(Course, 1)
select c1_0.id,i1_0.id,...,c1_0.title from course c1_0 left join instructor i1_0 ... where c1_0.id=?
>>> find() terminé, accès à getStudents() :
select s1_0.course_id,s1_1.id,... from course_student s1_0 join student s1_1 on s1_1.id=s1_0.student_id where s1_0.course_id=?
Students: [Student{id=2, firstName='Mariem', ...}]
```

La requête sur les étudiants part **seulement à l'accès au getter**.

**EAGER (`Course.students` forcé temporairement en `FetchType.EAGER`) :**

```
>>> appel de find(Course, 1)
select c1_0.id,...,s1_0.course_id,s1_1.id,s1_1.email,s1_1.first_name,s1_1.last_name from course c1_0
  left join instructor ... left join course_student s1_0 on c1_0.id=s1_0.course_id
  left join student s1_1 on s1_1.id=s1_0.student_id where c1_0.id=?
>>> find() terminé, accès à getStudents() :
Students: [Student{id=2, firstName='Mariem', ...}]
```

Les étudiants sont chargés **dès le `find`**, même sans toucher au getter. Remis en **LAZY** ensuite.

---

## Exercice 5.6 — Reproduire ET corriger le problème N+1

Jeu de données (`createInstructorsForNPlusOne`) : 3 instructeurs (Madhu : 2 cours, Susan : 3 cours, John : 2 cours).

### AVANT — `Instructor.courses` en EAGER + `findAllInstructors()` (`from Instructor`)

```
select i1_0.id,i1_0.email,i1_0.first_name,i1_0.instructor_detail_id,i1_0.last_name from instructor i1_0     <- (1)
select id1_0.id,...,c1_0.instructor_id,c1_0.id,c1_0.title,... from instructor_detail id1_0
  left join instructor i1_0 on ... left join course c1_0 on i1_0.id=c1_0.instructor_id where id1_0.id=?    <- (N=1)
binding parameter (1:INTEGER) <- [1]
select id1_0.id,...,c1_0.instructor_id,c1_0.id,c1_0.title,... from instructor_detail id1_0
  left join instructor i1_0 on ... left join course c1_0 on i1_0.id=c1_0.instructor_id where id1_0.id=?    <- (N=2)
binding parameter (1:INTEGER) <- [2]
select id1_0.id,...,c1_0.instructor_id,c1_0.id,c1_0.title,... from instructor_detail id1_0
  left join instructor i1_0 on ... left join course c1_0 on i1_0.id=c1_0.instructor_id where id1_0.id=?    <- (N=3)
binding parameter (1:INTEGER) <- [3]
Madhu -> 2
Susan -> 3
John -> 2
```

**AVANT (N+1) : 4 requêtes** = 1 (liste) + 3 (une par instructeur). Avec 1000 instructeurs : 1001.
Remarque : le détail (`@OneToOne`, EAGER) et les cours (EAGER) sont tous deux à charger ; Hibernate les regroupe dans **un select par instructeur**, mais c'est bien le même schéma 1 + N.

### APRÈS — `Instructor.courses` remis en LAZY + `findAllInstructorsJoinFetch()`

```
select distinct i1_0.id,c1_0.instructor_id,c1_0.id,c1_0.title,i1_0.email,i1_0.first_name,id1_0.id,id1_0.hobby,id1_0.youtube_channel,i1_0.last_name
  from instructor i1_0
  join course c1_0 on i1_0.id=c1_0.instructor_id
  left join instructor_detail id1_0 on id1_0.id=i1_0.instructor_detail_id
Madhu -> 2
Susan -> 3
John -> 2
```

**APRÈS (JOIN FETCH) : 1 requête.** `getCourses()` ne déclenche plus rien.

**Pourquoi aussi `LEFT JOIN FETCH i.instructorDetail` ?** Avec la requête exacte de l'énoncé (`JOIN FETCH i.courses` seul), on obtient :

```
select distinct i1_0.id,c1_0.instructor_id,c1_0.id,c1_0.title,... from instructor i1_0 join course c1_0 on ...   <- 1
select id1_0.id,id1_0.hobby,... from instructor_detail id1_0 ... where id1_0.id=?                              <- détail 1
select id1_0.id,id1_0.hobby,... from instructor_detail id1_0 ... where id1_0.id=?                              <- détail 2
select id1_0.id,id1_0.hobby,... from instructor_detail id1_0 ... where id1_0.id=?                              <- détail 3
```

Le N+1 sur les cours a disparu, mais il en reste un **sur le détail**, car `@OneToOne` est EAGER par défaut. On le fetch donc aussi pour descendre à **1 requête**.

---

## Exercice 5.7 — `LazyInitializationException` et ses solutions

### Étape 1 — Provoquer l'exception

Appel : `lazyInitializationException(appDAO)` — `findInstructorById(1)` (`@Transactional`) puis `getCourses()` dans le `CommandLineRunner`.

```
select i1_0.id,i1_0.email,i1_0.first_name,id1_0.id,id1_0.hobby,id1_0.youtube_channel,i1_0.last_name from instructor i1_0 left join instructor_detail id1_0 ... where i1_0.id=?
Instructor: Instructor{id=1, firstName='Madhu', lastName='Patel', email='madhu@test.com', instructorDetail=InstructorDetail{id=1, ...}}
org.hibernate.LazyInitializationException: Cannot lazily initialize collection of role 'com.test.jparelationsdemo.entity.Instructor.courses' with key '1' (no session)
	at org.hibernate.collection.spi.AbstractPersistentCollection.throwLazyInitializationException(AbstractPersistentCollection.java:647)
	at org.hibernate.collection.spi.AbstractPersistentCollection.withTemporarySessionIfNeeded(AbstractPersistentCollection.java:232)
	at org.hibernate.collection.spi.AbstractPersistentCollection.initialize(AbstractPersistentCollection.java:620)
	at org.hibernate.collection.spi.AbstractPersistentCollection.read(AbstractPersistentCollection.java:142)
	at org.hibernate.collection.spi.PersistentBag.toString(PersistentBag.java:637)
	at java.base/java.lang.String.valueOf(String.java:4530)
	at java.base/java.io.PrintStream.println(PrintStream.java:1023)
	at com.test.jparelationsdemo.JpaRelationsDemoApplication.lazyInitializationException(JpaRelationsDemoApplication.java:268)
```

L'instructeur s'affiche (son détail est EAGER), mais `courses` est un proxy vide et la session est fermée → exception.

### Étape 2 — Solution 1 : requête séparée

```
select i1_0.id,... from instructor i1_0 left join instructor_detail ... where i1_0.id=?      <- findInstructorById
select c1_0.id,c1_0.instructor_id,c1_0.title from course c1_0 where c1_0.instructor_id=?    <- findCoursesByInstructorId
select i1_0.id,... from instructor i1_0 left join instructor_detail ... where i1_0.id=?      <- Course.instructor (@ManyToOne EAGER)
Instructor: Instructor{id=1, firstName='Madhu', ...}
Courses: [Course{id=4, title='Java Basics'}, Course{id=5, title='Spring Boot'}]
```

Fonctionne hors transaction. Coût : plusieurs requêtes (dont une 3ᵉ due au `@ManyToOne` EAGER de `Course`).

### Étape 3 — Solution 2 : `JOIN FETCH`

```
select i1_0.id,c1_0.instructor_id,c1_0.id,c1_0.title,i1_0.email,i1_0.first_name,id1_0.id,id1_0.hobby,id1_0.youtube_channel,i1_0.last_name
  from instructor i1_0 join course c1_0 on i1_0.id=c1_0.instructor_id join instructor_detail id1_0 on id1_0.id=i1_0.instructor_detail_id
  where i1_0.id=?
Instructor: Instructor{id=1, firstName='Madhu', ...}
Courses: [Course{id=4, title='Java Basics'}, Course{id=5, title='Spring Boot'}]
```

**Une seule requête**, et `getCourses()` marche hors transaction.

### Étape 4 — Solution 3 : `@EntityGraph` (Spring Data JPA)

`InstructorRepository` : `findById` avec `@EntityGraph(attributePaths = {"courses", "instructorDetail"})`, `findWithGraphById` avec le `@NamedEntityGraph` de l'entité, et `findInstructorWithCourses` avec `@Query(... JOIN FETCH ...)`.

```
select i1_0.id,...,c1_0.instructor_id,c1_0.id,c1_0.title from instructor i1_0
  left join instructor_detail id1_0 on ... left join course c1_0 on i1_0.id=c1_0.instructor_id where i1_0.id=?
select ... from instructor i1_0 ... where i1_0.instructor_detail_id=?        <- côté inverse InstructorDetail.instructor (@OneToOne)
[@EntityGraph] Courses: [Course{id=4, title='Java Basics'}, Course{id=5, title='Spring Boot'}]

select i1_0.id,c1_0.instructor_id,c1_0.id,c1_0.title,... from instructor i1_0
  left join course c1_0 on ... left join instructor_detail id1_0 on ... where i1_0.id=?
select ... from instructor i1_0 ... where i1_0.instructor_detail_id=?
[@NamedEntityGraph] Courses: [Course{id=4, title='Java Basics'}, Course{id=5, title='Spring Boot'}]

select i1_0.id,c1_0.instructor_id,c1_0.id,c1_0.title,... from instructor i1_0 join course c1_0 on i1_0.id=c1_0.instructor_id where i1_0.id=?
select id1_0.id,id1_0.hobby,... from instructor_detail id1_0 ... where id1_0.id=?   <- détail EAGER non fetché par la @Query
[@Query JOIN FETCH] Courses: [Course{id=4, title='Java Basics'}, Course{id=5, title='Spring Boot'}]
```

Les trois variantes donnent accès à `getCourses()` **hors transaction, sans erreur** : les cours sont chargés par la jointure.
