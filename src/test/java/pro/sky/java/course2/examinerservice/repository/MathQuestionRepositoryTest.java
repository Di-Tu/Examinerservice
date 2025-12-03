package pro.sky.java.course2.examinerservice.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MathQuestionRepositoryTest {

    private MathQuestionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new MathQuestionRepository();
    }

    @Test
    void add_MathQuestion_ShouldNotAffectJavaQuestions() {
        Question mathQuestion = new Question("2 + 2", "4");
        repository.add(mathQuestion);
        Collection<Question> allQuestions = repository.getAll();
        assertEquals(1, allQuestions.size());
        assertTrue(allQuestions.contains(mathQuestion));
    }

    @Test
    void find_MathQuestion_ShouldNotFindJavaQuestions() {
        Question mathQuestion = new Question("5 * 5", "25");
        repository.add(mathQuestion);
        Optional<Question> foundMath = repository.find("5 * 5");
        Optional<Question> foundJava = repository.find("Что такое Java?");
        assertTrue(foundMath.isPresent());
        assertFalse(foundJava.isPresent());
    }
}
