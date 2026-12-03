package com.test.jparelationsdemo;

import com.test.jparelationsdemo.dao.AppDAO;
import com.test.jparelationsdemo.dao.InstructorRepository;
import com.test.jparelationsdemo.entity.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.util.List;

@SpringBootApplication
public class JpaRelationsDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(JpaRelationsDemoApplication.class, args);
    }

    // @Profile("!test") : le fil rouge ne s'exécute pas pendant "mvn test",
    // sinon chaque build insérerait des lignes en base et décalerait les ids.
    @Bean
    @Profile("!test")
    public CommandLineRunner commandLineRunner(AppDAO appDAO,
                                               InstructorRepository instructorRepository) {
        return runner -> {
            // Décommentez UNE SEULE méthode à la fois pour chaque exercice.

            // ===== TP 11 =====
            // createInstructor(appDAO);             // Ex. 5.1
            // findInstructor(appDAO);               // Ex. 5.2
            // deleteInstructor(appDAO);             // Ex. 5.2
            // findInstructorDetail(appDAO);         // Ex. 5.3
            // deleteInstructorDetail(appDAO);       // Ex. 5.3
            // createInstructorWithCourses(appDAO);  // Ex. 5.4
            // createCourseAndReviews(appDAO);       // Ex. 5.5
            // deleteCourse(appDAO);                 // Ex. 5.5

            // ===== TP 12 ===== (base neuve : sql/script.sql)
            createCourseAndStudents(appDAO);         // Ex. 5.2
            // findCourseAndStudents(appDAO);        // Ex. 5.3
            // findStudentAndCourses(appDAO);        // Ex. 5.3
            // addMoreCoursesForStudent(appDAO);     // Ex. 5.4 A
            // deleteCourseTp12(appDAO);             // Ex. 5.4 B
            // deleteStudent(appDAO);                // Ex. 5.4 C
            // findCourseLazyOrEager(appDAO);        // Ex. 5.5
            // createInstructorsForNPlusOne(appDAO); // Ex. 5.6 étape 1
            // reproduceNPlusOne(appDAO);            // Ex. 5.6 étape 2 (courses en EAGER)
            // fixNPlusOne(appDAO);                  // Ex. 5.6 étape 3 (courses en LAZY)
            // lazyInitializationException(appDAO);  // Ex. 5.7 étape 1
            // lazySolution1SeparateQuery(appDAO);   // Ex. 5.7 étape 2
            // lazySolution2JoinFetch(appDAO);       // Ex. 5.7 étape 3
            // lazySolution3EntityGraph(instructorRepository); // Ex. 5.7 étape 4
        };
    }

    // ---------- Ex. 5.1 : création en cascade ----------
    private void createInstructor(AppDAO appDAO) {
        Instructor instructor =
                new Instructor("Madhu", "Patel", "madhu@test.com");
        InstructorDetail detail =
                new InstructorDetail("http://www.youtube.com/@madhu", "Guitar");

        instructor.setInstructorDetail(detail);

        System.out.println("Saving instructor: " + instructor);
        appDAO.save(instructor); // sauve instructor ET detail grâce à CascadeType.ALL
        System.out.println("Done!");
    }

    // ---------- Ex. 5.2 : récupération et suppression en cascade ----------
    private void findInstructor(AppDAO appDAO) {
        int id = 1;
        Instructor instructor = appDAO.findInstructorById(id);
        if (instructor == null) {
            System.out.println("Aucun instructeur avec l'id " + id);
            return;
        }

        System.out.println("Instructor: " + instructor);
        System.out.println("Detail: " + instructor.getInstructorDetail());
    }

    private void deleteInstructor(AppDAO appDAO) {
        int id = 1;
        System.out.println("Deleting instructor id: " + id);
        appDAO.deleteInstructorById(id); // supprime AUSSI l'instructor_detail
        System.out.println("Done!");
    }

    // ---------- Ex. 5.3 : bidirectionnel ----------
    private void findInstructorDetail(AppDAO appDAO) {
        int id = 1;
        InstructorDetail detail = appDAO.findInstructorDetailById(id);
        if (detail == null) {
            System.out.println("Aucun instructor_detail avec l'id " + id);
            return;
        }

        System.out.println("Detail: " + detail);
        System.out.println("Associated instructor: " + detail.getInstructor());
    }

    private void deleteInstructorDetail(AppDAO appDAO) {
        int id = 1;
        System.out.println("Deleting instructor detail id: " + id);
        appDAO.deleteInstructorDetailById(id); // supprime UNIQUEMENT le détail
        System.out.println("Done!");
    }

    // ---------- Ex. 5.4 : instructeur + cours ----------
    private void createInstructorWithCourses(AppDAO appDAO) {
        Instructor instructor =
                new Instructor("Susan", "Public", "susan.public@test.com");
        instructor.setInstructorDetail(
                new InstructorDetail("http://www.youtube.com/@susan", "Video Games"));

        Course c1 = new Course("Air Guitar - The Ultimate Guide");
        Course c2 = new Course("The Pinball Masterclass");
        instructor.add(c1);
        instructor.add(c2);

        System.out.println("Saving instructor: " + instructor);
        appDAO.save(instructor); // cascade PERSIST : instructor + détail + 2 cours
        System.out.println("Done!");
    }

    // ---------- Ex. 5.5 : cours + avis ----------
    private void createCourseAndReviews(AppDAO appDAO) {
        Course course = new Course("Pacman - How To Score One Million Points");

        course.addReview(new Review("Great course... loved it!"));
        course.addReview(new Review("Cool course, job well done."));
        course.addReview(new Review("What a dumb course, you are an idiot!"));

        System.out.println("Saving the course: " + course);
        appDAO.save(course); // cascade ALL : persiste le cours ET ses 3 reviews
        System.out.println("Done! id du cours créé = " + course.getId() + " (à utiliser dans deleteCourse)");
    }

    private void deleteCourse(AppDAO appDAO) {
        // id du cours "Pacman" (affiché par createCourseAndReviews).
        // Sur une base neuve : 1 et 2 = cours de l'Ex. 5.4, 3 = Pacman.
        // ATTENTION : id 1 = "Air Guitar", qui n'a AUCUN avis -> la cascade ne se verrait pas.
        int id = 3;
        System.out.println("Deleting course id: " + id);
        appDAO.deleteCourseById(id); // supprime le cours ET ses reviews
        System.out.println("Done!");
    }

    // =====================================================================
    //                                TP 12
    // =====================================================================

    // ---------- Ex. 5.2 : créer un cours et ses étudiants ----------
    private void createCourseAndStudents(AppDAO appDAO) {
        Course course = new Course("Mathématiques");

        Student s1 = new Student("Ali", "Ahmed", "ali@test.com");
        Student s2 = new Student("Mariem", "Sidi", "mariem@test.com");

        course.addStudent(s1);
        course.addStudent(s2);

        System.out.println("Saving course: " + course);
        System.out.println("associated students: " + course.getStudents());

        appDAO.save(course); // cascade PERSIST : écrit course, s1, s2 + 2 lignes course_student
        System.out.println("Done!");
    }

    // ---------- Ex. 5.3 : récupérer avec JOIN FETCH ----------
    private void findCourseAndStudents(AppDAO appDAO) {
        int id = 1;
        Course course = appDAO.findCourseAndStudentsByCourseId(id);
        System.out.println("Course: " + course);
        System.out.println("Students: " + course.getStudents()); // déjà chargés
    }

    private void findStudentAndCourses(AppDAO appDAO) {
        int id = 2;
        Student student = appDAO.findStudentAndCoursesByStudentId(id);
        System.out.println("Student: " + student);
        System.out.println("Courses: " + student.getCourses()); // déjà chargés
    }

    // ---------- Ex. 5.4 A : ajouter des cours (merge) ----------
    private void addMoreCoursesForStudent(AppDAO appDAO) {
        int studentId = 2;
        Student student = appDAO.findStudentAndCoursesByStudentId(studentId);

        student.addCourse(new Course("Physique"));
        student.addCourse(new Course("Chimie"));

        System.out.println("Updating student: " + student);
        appDAO.update(student); // merge : met à jour student + insère les lignes manquantes
        System.out.println("Done!");
    }

    // ---------- Ex. 5.4 B : supprimer un cours (les étudiants restent) ----------
    private void deleteCourseTp12(AppDAO appDAO) {
        int id = 3; // "Chimie"
        System.out.println("Deleting course id: " + id);
        appDAO.deleteCourseById(id);
        System.out.println("Done!");
    }

    // ---------- Ex. 5.4 C : supprimer un étudiant en rompant les associations ----------
    private void deleteStudent(AppDAO appDAO) {
        int id = 1; // "Ali", inscrit en Mathématiques
        System.out.println("Deleting student id: " + id);
        appDAO.deleteStudentById(id);
        System.out.println("Done!");
    }

    // ---------- Ex. 5.5 : EAGER vs LAZY ----------
    private void findCourseLazyOrEager(AppDAO appDAO) {
        int id = 1;
        System.out.println(">>> appel de find(Course, " + id + ")");
        appDAO.findCourseById(id);
    }

    // ---------- Ex. 5.6 étape 1 : 3 instructeurs avec 2-3 cours chacun ----------
    private void createInstructorsForNPlusOne(AppDAO appDAO) {
        Instructor i1 = new Instructor("Madhu", "Patel", "madhu@test.com");
        i1.setInstructorDetail(new InstructorDetail("http://www.youtube.com/@madhu", "Guitar"));
        i1.add(new Course("Java Basics"));
        i1.add(new Course("Spring Boot"));

        Instructor i2 = new Instructor("Susan", "Public", "susan@test.com");
        i2.setInstructorDetail(new InstructorDetail("http://www.youtube.com/@susan", "Video Games"));
        i2.add(new Course("Air Guitar - The Ultimate Guide"));
        i2.add(new Course("The Pinball Masterclass"));
        i2.add(new Course("Pacman - How To Score"));

        Instructor i3 = new Instructor("John", "Doe", "john@test.com");
        i3.setInstructorDetail(new InstructorDetail("http://www.youtube.com/@john", "Chess"));
        i3.add(new Course("Docker"));
        i3.add(new Course("Kubernetes"));

        appDAO.save(i1);
        appDAO.save(i2);
        appDAO.save(i3);
        System.out.println("Done!");
    }

    // ---------- Ex. 5.6 étape 2 : reproduire le N+1 ----------
    private void reproduceNPlusOne(AppDAO appDAO) {
        List<Instructor> instructors = appDAO.findAllInstructors();
        for (Instructor i : instructors) {
            System.out.println(i.getFirstName() + " -> " + i.getCourses().size());
        }
    }

    // ---------- Ex. 5.6 étape 3 : corriger avec JOIN FETCH ----------
    private void fixNPlusOne(AppDAO appDAO) {
        List<Instructor> instructors = appDAO.findAllInstructorsJoinFetch();
        for (Instructor i : instructors) {
            System.out.println(i.getFirstName() + " -> " + i.getCourses().size());
        }
    }

    // ---------- Ex. 5.7 étape 1 : provoquer la LazyInitializationException ----------
    private void lazyInitializationException(AppDAO appDAO) {
        Instructor i = appDAO.findInstructorById(1); // transaction fermée à la sortie
        System.out.println("Instructor: " + i);
        System.out.println(i.getCourses());          // BOOM : proxy non initialisé
    }

    // ---------- Ex. 5.7 étape 2 : solution 1, requête séparée ----------
    private void lazySolution1SeparateQuery(AppDAO appDAO) {
        int id = 1;
        Instructor i = appDAO.findInstructorById(id);
        List<Course> cs = appDAO.findCoursesByInstructorId(id);
        i.setCourses(cs); // on rattache explicitement
        System.out.println("Instructor: " + i);
        System.out.println("Courses: " + i.getCourses());
    }

    // ---------- Ex. 5.7 étape 3 : solution 2, JOIN FETCH ----------
    private void lazySolution2JoinFetch(AppDAO appDAO) {
        Instructor i = appDAO.findInstructorByIdJoinFetch(1);
        System.out.println("Instructor: " + i);
        System.out.println("Courses: " + i.getCourses()); // hors transaction, sans erreur
    }

    // ---------- Ex. 5.7 étape 4 : solution 3, @EntityGraph (+ @Query) ----------
    private void lazySolution3EntityGraph(InstructorRepository repository) {
        Instructor i = repository.findById(1).orElseThrow();
        System.out.println("[@EntityGraph] Courses: " + i.getCourses());

        Instructor j = repository.findWithGraphById(1).orElseThrow();
        System.out.println("[@NamedEntityGraph] Courses: " + j.getCourses());

        Instructor k = repository.findInstructorWithCourses(1);
        System.out.println("[@Query JOIN FETCH] Courses: " + k.getCourses());
    }
}
