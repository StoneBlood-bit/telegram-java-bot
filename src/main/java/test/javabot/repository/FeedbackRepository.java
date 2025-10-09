package test.javabot.repository;

import test.javabot.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Long, Feedback> {
}
