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

    @Bean
    @Profile("!test")
    public CommandLineRunner commandLineRunner(AppDAO appDAO,
                                               InstructorRepository instructorRepository) {
        return runner -> {
            // createInstructor(appDAO);
            // findInstructor(appDAO);
            // deleteInstructor(appDAO);
            // findInstructorDetail(appDAO);
            // deleteInstructorDetail(appDAO);
            // createInstructorWithCourses(appDAO);
            // createCourseAndReviews(appDAO);
            // deleteCourse(appDAO);

            createCourseAndStudents(appDAO);
            // findCourseAndStudents(appDAO);
            // findStudentAndCourses(appDAO);
            // addMoreCoursesForStudent(appDAO);
            // deleteCourseTp12(appDAO);
            // deleteStudent(appDAO);
            // findCourseLazyOrEager(appDAO);
            // createInstructorsForNPlusOne(appDAO);
            // reproduceNPlusOne(appDAO);
            // fixNPlusOne(appDAO);
            // lazyInitializationException(appDAO);
            // lazySolution1SeparateQuery(appDAO);
            // lazySolution2JoinFetch(appDAO);
            // lazySolution3EntityGraph(instructorRepository);
        };
    }

    private void createInstructor(AppDAO appDAO) {
        Instructor instructor =
                new Instructor("Madhu", "Patel", "madhu@test.com");
        InstructorDetail detail =
                new InstructorDetail("http://www.youtube.com/@madhu", "Guitar");

        instructor.setInstructorDetail(detail);

        System.out.println("Saving instructor: " + instructor);
        appDAO.save(instructor);
        System.out.println("Done!");
    }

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
        appDAO.deleteInstructorById(id);
        System.out.println("Done!");
    }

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
        appDAO.deleteInstructorDetailById(id);
        System.out.println("Done!");
    }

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
        appDAO.save(instructor);
        System.out.println("Done!");
    }

    private void createCourseAndReviews(AppDAO appDAO) {
        Course course = new Course("Pacman - How To Score One Million Points");

        course.addReview(new Review("Great course... loved it!"));
        course.addReview(new Review("Cool course, job well done."));
        course.addReview(new Review("What a dumb course, you are an idiot!"));

        System.out.println("Saving the course: " + course);
        appDAO.save(course);
        System.out.println("Done! id du cours créé = " + course.getId() + " (à utiliser dans deleteCourse)");
    }

    private void deleteCourse(AppDAO appDAO) {
        int id = 3;
        System.out.println("Deleting course id: " + id);
        appDAO.deleteCourseById(id);
        System.out.println("Done!");
    }

    private void createCourseAndStudents(AppDAO appDAO) {
        Course course = new Course("Mathématiques");

        Student s1 = new Student("Ali", "Ahmed", "ali@test.com");
        Student s2 = new Student("Mariem", "Sidi", "mariem@test.com");

        course.addStudent(s1);
        course.addStudent(s2);

        System.out.println("Saving course: " + course);
        System.out.println("associated students: " + course.getStudents());

        appDAO.save(course);
        System.out.println("Done!");
    }

    private void findCourseAndStudents(AppDAO appDAO) {
        int id = 1;
        Course course = appDAO.findCourseAndStudentsByCourseId(id);
        System.out.println("Course: " + course);
        System.out.println("Students: " + course.getStudents());
    }

    private void findStudentAndCourses(AppDAO appDAO) {
        int id = 2;
        Student student = appDAO.findStudentAndCoursesByStudentId(id);
        System.out.println("Student: " + student);
        System.out.println("Courses: " + student.getCourses());
    }

    private void addMoreCoursesForStudent(AppDAO appDAO) {
        int studentId = 2;
        Student student = appDAO.findStudentAndCoursesByStudentId(studentId);

        student.addCourse(new Course("Physique"));
        student.addCourse(new Course("Chimie"));

        System.out.println("Updating student: " + student);
        appDAO.update(student);
        System.out.println("Done!");
    }

    private void deleteCourseTp12(AppDAO appDAO) {
        int id = 3;
        System.out.println("Deleting course id: " + id);
        appDAO.deleteCourseById(id);
        System.out.println("Done!");
    }

    private void deleteStudent(AppDAO appDAO) {
        int id = 1;
        System.out.println("Deleting student id: " + id);
        appDAO.deleteStudentById(id);
        System.out.println("Done!");
    }

    private void findCourseLazyOrEager(AppDAO appDAO) {
        int id = 1;
        System.out.println(">>> appel de find(Course, " + id + ")");
        appDAO.findCourseById(id);
    }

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

    private void reproduceNPlusOne(AppDAO appDAO) {
        List<Instructor> instructors = appDAO.findAllInstructors();
        for (Instructor i : instructors) {
            System.out.println(i.getFirstName() + " -> " + i.getCourses().size());
        }
    }

    private void fixNPlusOne(AppDAO appDAO) {
        List<Instructor> instructors = appDAO.findAllInstructorsJoinFetch();
        for (Instructor i : instructors) {
            System.out.println(i.getFirstName() + " -> " + i.getCourses().size());
        }
    }

    private void lazyInitializationException(AppDAO appDAO) {
        Instructor i = appDAO.findInstructorById(1);
        System.out.println("Instructor: " + i);
        System.out.println(i.getCourses());
    }

    private void lazySolution1SeparateQuery(AppDAO appDAO) {
        int id = 1;
        Instructor i = appDAO.findInstructorById(id);
        List<Course> cs = appDAO.findCoursesByInstructorId(id);
        i.setCourses(cs);
        System.out.println("Instructor: " + i);
        System.out.println("Courses: " + i.getCourses());
    }

    private void lazySolution2JoinFetch(AppDAO appDAO) {
        Instructor i = appDAO.findInstructorByIdJoinFetch(1);
        System.out.println("Instructor: " + i);
        System.out.println("Courses: " + i.getCourses());
    }

    private void lazySolution3EntityGraph(InstructorRepository repository) {
        Instructor i = repository.findById(1).orElseThrow();
        System.out.println("[@EntityGraph] Courses: " + i.getCourses());

        Instructor j = repository.findWithGraphById(1).orElseThrow();
        System.out.println("[@NamedEntityGraph] Courses: " + j.getCourses());

        Instructor k = repository.findInstructorWithCourses(1);
        System.out.println("[@Query JOIN FETCH] Courses: " + k.getCourses());
    }
}
