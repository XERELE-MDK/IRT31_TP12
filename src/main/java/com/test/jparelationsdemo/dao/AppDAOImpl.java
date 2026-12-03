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

    @Override
    @Transactional
    public void save(Instructor instructor) {
        entityManager.persist(instructor);
    }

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
            return;
        }

        List<Course> courses = instructor.getCourses();
        if (courses != null) {
            for (Course course : courses) {
                course.setInstructor(null);
            }
        }

        entityManager.remove(instructor);
    }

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

        if (detail.getInstructor() != null) {
            detail.getInstructor().setInstructorDetail(null);
        }

        entityManager.remove(detail);
    }

    @Override
    @Transactional
    public void save(Course course) {
        entityManager.persist(course);
    }

    @Override
    @Transactional
    public void deleteCourseById(int id) {
        Course course = entityManager.find(Course.class, id);
        if (course == null) {
            return;
        }
        entityManager.remove(course);
    }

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

    @Override
    @Transactional
    public void update(Student student) {
        entityManager.merge(student);
    }

    @Override
    @Transactional
    public void deleteStudentById(int id) {
        Student student = entityManager.find(Student.class, id);
        if (student == null) {
            return;
        }

        for (Course course : student.getCourses()) {
            course.getStudents().remove(student);
        }

        entityManager.remove(student);
    }

    @Override
    @Transactional(readOnly = true)
    public Course findCourseById(int id) {
        Course course = entityManager.find(Course.class, id);
        System.out.println(">>> find() terminé, accès à getStudents() :");
        System.out.println("Students: " + course.getStudents());
        return course;
    }

    @Override
    public List<Instructor> findAllInstructors() {
        return entityManager.createQuery("from Instructor", Instructor.class)
                .getResultList();
    }

    @Override
    public List<Instructor> findAllInstructorsJoinFetch() {
        return entityManager.createQuery(
                "select distinct i from Instructor i "
                        + "JOIN FETCH i.courses "
                        + "LEFT JOIN FETCH i.instructorDetail",
                Instructor.class).getResultList();
    }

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