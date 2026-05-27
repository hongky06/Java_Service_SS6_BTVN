package spring_boot.session06miniproject.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import spring_boot.session06miniproject.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
