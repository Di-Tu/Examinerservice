package pro.sky.java.course2.examinerservice.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JavaQuestionRepositoryTest {

    private JavaQuestionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new JavaQuestionRepository();
    }

    @Test
    void add_JavaQuestion_ShouldNotAffectMathQuestions() {
        Question javaQuestion = new Question("Что такое Java?", "Язык");
        repository.add(javaQuestion);
        Collection<Question> allQuestions = repository.getAll();
        assertEquals(1, allQuestions.size());
        assertTrue(allQuestions.contains(javaQuestion));
    }

    @Test
    void find_JavaQuestion_ShouldNotFindMathQuestions() {
        Question javaQuestion = new Question("Что такое JVM?", "Виртуальная машина");
        repository.add(javaQuestion);
        Optional<Question> foundJava = repository.find("Что такое JVM?");
        Optional<Question> foundMath = repository.find("2 + 2");
        assertTrue(foundJava.isPresent());
        assertFalse(foundMath.isPresent());
    }
}
