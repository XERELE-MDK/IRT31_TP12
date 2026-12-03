package com.test.jparelationsdemo.dao;

import com.test.jparelationsdemo.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class AppDAOImpl implements AppDAO {

    private final EntityManager entityManager;

    @Autowired
    public AppDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    // ---------- Ex. 5.1 / 5.2 / 5.4 ----------

    @Override
    @Transactional
    public void save(Instructor instructor) {
        // cascade PERSIST : persiste aussi le détail et les cours rattachés
        entityManager.persist(instructor);
    }

    // TP12 Ex. 5.7 : la transaction se ferme au retour -> l'instructeur renvoyé est détaché
    @Override
    @Transactional(readOnly = true)
    public Instructor findInstructorById(int id) {
        return entityManager.find(Instructor.class, id);
    }

    @Override
    @Transactional
    public void deleteInstructorById(int id) {
        Instructor instructor = entityManager.find(Instructor.class, id);
        if (instructor == null) {
            return; // id inexistant : rien à supprimer (évite une IllegalArgumentException)
        }

        // Les cours ne sont pas supprimés en cascade (pas de REMOVE) : on les détache
        // de l'instructeur, sinon la FK course.instructor_id empêcherait le DELETE.
        List<Course> courses = instructor.getCourses();
        if (courses != null) {
            for (Course course : courses) {
                course.setInstructor(null);
            }
        }

        entityManager.remove(instructor); // supprime AUSSI l'instructor_detail (cascade ALL)
    }

    // ---------- Ex. 5.3 ----------

    @Override
    public InstructorDetail findInstructorDetailById(int id) {
        return entityManager.find(InstructorDetail.class, id);
    }

    @Override
    @Transactional
    public void deleteInstructorDetailById(int id) {
        InstructorDetail detail = entityManager.find(InstructorDetail.class, id);
        if (detail == null) {
            return;
        }

        // rompre la liaison bidirectionnelle : instructor.instructor_detail_id -> NULL
        if (detail.getInstructor() != null) {
            detail.getInstructor().setInstructorDetail(null);
        }

        entityManager.remove(detail); // supprime UNIQUEMENT le détail
    }

    // ---------- Ex. 5.5 ----------

    @Override
    @Transactional
    public void save(Course course) {
        // cascade ALL : persiste le cours ET ses reviews
        entityManager.persist(course);
    }

    @Override
    @Transactional
    public void deleteCourseById(int id) {
        Course course = entityManager.find(Course.class, id);
        if (course == null) {
            return;
        }
        // TP12 : pas de REMOVE vers Student -> les étudiants restent ;
        // Hibernate supprime lui-même les lignes course_student de ce cours (Course est propriétaire).
        entityManager.remove(course); // supprime aussi les reviews (cascade ALL), pas l'instructeur
    }

    // ===================== TP12 =====================

    // ---------- Ex. 5.3 : JOIN FETCH (une seule requête) ----------

    @Override
    public Course findCourseAndStudentsByCourseId(int id) {
        TypedQuery<Course> query = entityManager.createQuery(
                "select c from Course c "
                        + "JOIN FETCH c.students "
                        + "where c.id = :data", Course.class);
        query.setParameter("data", id);
        return query.getSingleResult();
    }

    @Override
    public Student findStudentAndCoursesByStudentId(int id) {
        TypedQuery<Student> query = entityManager.createQuery(
                "select s from Student s "
                        + "JOIN FETCH s.courses "
                        + "where s.id = :data", Student.class);
        query.setParameter("data", id);
        return query.getSingleResult();
    }

    // ---------- Ex. 5.4 ----------

    @Override
    @Transactional
    public void update(Student student) {
        // merge : met à jour l'étudiant, persiste les nouveaux cours (cascade MERGE)
        // et insère les lignes manquantes dans course_student
        entityManager.merge(student);
    }

    @Override
    @Transactional
    public void deleteStudentById(int id) {
        Student student = entityManager.find(Student.class, id);
        if (student == null) {
            return;
        }

        // Rompre l'association du côté PROPRIÉTAIRE (Course.students) pour chaque cours :
        // c'est ce qui fait supprimer les lignes course_student de cet étudiant.
        for (Course course : student.getCourses()) {
            course.getStudents().remove(student);
        }

        entityManager.remove(student);
    }

    // ---------- Ex. 5.5 ----------

    @Override
    @Transactional(readOnly = true)
    public Course findCourseById(int id) {
        Course course = entityManager.find(Course.class, id);
        // On touche les étudiants DANS la transaction pour voir QUAND la requête part
        System.out.println(">>> find() terminé, accès à getStudents() :");
        System.out.println("Students: " + course.getStudents());
        return course;
    }

    // ---------- Ex. 5.6 : N+1 ----------

    @Override
    public List<Instructor> findAllInstructors() {
        return entityManager.createQuery("from Instructor", Instructor.class)
                .getResultList();
    }

    @Override
    public List<Instructor> findAllInstructorsJoinFetch() {
        // LEFT JOIN FETCH sur le détail aussi : le @OneToOne est EAGER par défaut,
        // sans lui on garderait un second N+1 (un select instructor_detail par instructeur).
        return entityManager.createQuery(
                "select distinct i from Instructor i "
                        + "JOIN FETCH i.courses "
                        + "LEFT JOIN FETCH i.instructorDetail",
                Instructor.class).getResultList();
    }

    // ---------- Ex. 5.7 : LazyInitializationException ----------

    @Override
    public List<Course> findCoursesByInstructorId(int id) {
        TypedQuery<Course> query = entityManager.createQuery(
                "from Course where instructor.id = :data", Course.class);
        query.setParameter("data", id);
        return query.getResultList();
    }

    @Override
    public Instructor findInstructorByIdJoinFetch(int id) {
        TypedQuery<Instructor> query = entityManager.createQuery(
                "select i from Instructor i "
                        + "JOIN FETCH i.courses "
                        + "JOIN FETCH i.instructorDetail "
                        + "where i.id = :data", Instructor.class);
        query.setParameter("data", id);
        return query.getSingleResult();
    }
}