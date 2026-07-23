package com.speakerAi.course.repository;

import com.speakerAi.activity.entity.*;
import com.speakerAi.activity.repository.*;
import com.speakerAi.category.entity.Category;
import com.speakerAi.category.repository.CategoryRepository;
import com.speakerAi.course.entity.*;
import com.speakerAi.domain.entity.LearningDomain;
import com.speakerAi.domain.repository.LearningDomainRepository;
import com.speakerAi.enrollment.repository.CourseEnrollmentRepository;
import com.speakerAi.lesson.entity.Lesson;
import com.speakerAi.lesson.repository.LessonRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties={"spring.jpa.hibernate.ddl-auto=none","spring.flyway.enabled=false"})
@AutoConfigureTestDatabase(replace=AutoConfigureTestDatabase.Replace.NONE)
class LearningRepositoriesIntegrationTest {
    @Autowired LearningDomainRepository domains; @Autowired CategoryRepository categories;
    @Autowired CourseRepository courses; @Autowired CourseModuleRepository modules; @Autowired LessonRepository lessons;
    @Autowired LessonActivityRepository activities; @Autowired CourseEnrollmentRepository enrollments;
    @Autowired UserActivityProgressRepository progress;

    @Test void persistsAndQueriesSprintOneGraph() throws Exception {
        String suffix=UUID.randomUUID().toString().substring(0,8);
        var domain=new LearningDomain();domain.setCode("LANG_"+suffix);domain.setName("Languages");domain.setActive(true);domains.save(domain);
        var category=new Category();category.setDomainId(domain.getId());category.setCode("ENG_"+suffix);category.setName("English");category.setActive(true);categories.save(category);
        var course=new Course();course.setCategoryId(category.getId());course.setCode("A1_"+suffix);course.setName("English A1 Test "+suffix);course.setLevel(CourseLevel.BEGINNER);course.setStatus(CourseStatus.PUBLISHED);courses.save(course);
        var module=new CourseModule();module.setCourseId(course.getId());module.setCode("M1");module.setName("Greetings");module.setOrderIndex(1);module.setActive(true);modules.save(module);
        var lesson=new Lesson();lesson.setModuleId(module.getId());lesson.setCode("L1");lesson.setName("Hello");lesson.setLessonType("MIXED");lesson.setOrderIndex(1);lesson.setActive(true);lessons.save(lesson);
        var activity=new LessonActivity();activity.setLessonId(lesson.getId());activity.setActivityType(ActivityType.THEORY);activity.setTitle("Read");activity.setContent("{\"body\":\"Hello\"}");activity.setOrderIndex(1);activity.setActive(true);activities.save(activity);
        UUID userId=UUID.randomUUID();

        assertTrue(courses.findByStatusOrderByNameAsc(CourseStatus.PUBLISHED).stream().anyMatch(c->c.getId().equals(course.getId())));
        assertEquals(1,modules.findByCourseIdAndActiveTrueOrderByOrderIndexAsc(course.getId()).size());
        assertEquals(1,lessons.findByModuleIdAndActiveTrueOrderByOrderIndexAsc(module.getId()).size());
        assertEquals(lesson.getId(),lessons.findByModuleIdInAndActiveTrueOrderByModuleIdAscOrderIndexAsc(List.of(module.getId())).getFirst().getId());
        assertEquals(lesson.getId(),lessons.findByIdAndActiveTrue(lesson.getId()).orElseThrow().getId());
        assertEquals(1,activities.findByLessonIdAndActiveTrueOrderByOrderIndexAsc(lesson.getId()).size());
        assertEquals(activity.getId(),activities.findByLessonIdInAndActiveTrueOrderByLessonIdAscOrderIndexAsc(List.of(lesson.getId())).getFirst().getId());
        assertTrue(enrollments.findByUserIdAndCourseId(userId,course.getId()).isEmpty());
        assertTrue(progress.findByUserIdAndActivityId(userId,activity.getId()).isEmpty());

        var duplicateOrder=new CourseModule();duplicateOrder.setCourseId(course.getId());duplicateOrder.setCode("M2");
        duplicateOrder.setName("Duplicate order");duplicateOrder.setOrderIndex(1);duplicateOrder.setActive(true);
        assertThrows(DataIntegrityViolationException.class,()->modules.saveAndFlush(duplicateOrder));
    }
}
