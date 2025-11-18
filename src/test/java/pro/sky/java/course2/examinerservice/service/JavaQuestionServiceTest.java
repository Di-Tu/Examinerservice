package pro.sky.java.course2.examinerservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JavaQuestionServiceTest {

    private JavaQuestionService javaQuestionService;

    @BeforeEach
    void setUp() {
        javaQuestionService = new JavaQuestionService();
    }

    @Test
    void add_WithQuestionAndAnswer_ShouldAddQuestion() {
        String questionText = "Что такое Java?";
        String answerText = "Язык программирования";
        Question result = javaQuestionService.add(questionText, answerText);
        assertNotNull(result);
        assertEquals(questionText, result.getQuestion());
        assertEquals(answerText, result.getAnswer());
        assertEquals(1, javaQuestionService.getAll().size());
        assertTrue(javaQuestionService.getAll().contains(result));
    }

    @Test
    void add_WithQuestionObject_ShouldAddQuestion() {
        Question question = new Question("Что такое OOP?", "Объектно-Ориентированное программирование");
        Question result = javaQuestionService.add(question);
        assertNotNull(result);
        assertEquals(question, result);
        assertEquals(1, javaQuestionService.getAll().size());
    }

    @Test
    void add_DuplicateQuestion_ShouldNotAddDuplicate() {
        Question question1 = new Question("Что такое Java?", "Язык программирования");
        Question question2 = new Question("Что такое Java?", "Язык программирования");
        assertEquals(question1, question2);
        assertEquals(question1.hashCode(), question2.hashCode());
        javaQuestionService.add(question1);
        javaQuestionService.add(question2);
        assertEquals(1, javaQuestionService.getAll().size());
    }

    @Test
    void remove_ExistingQuestion_ShouldRemoveAndReturnQuestion() {
        String questionText = "What is JVM?";
        String answerText = "Java Virtual Machine";
        javaQuestionService.add(questionText, answerText);
        Question result = javaQuestionService.remove(new Question(questionText, answerText));
        assertNotNull(result);
        assertEquals(questionText, result.getQuestion());
        assertEquals(answerText, result.getAnswer());
        assertEquals(0, javaQuestionService.getAll().size());
    }

    @Test
    void remove_NonExistingQuestion_ShouldReturnNull() {
        Question question = new Question("Что такое JVM?", "Java Virtual Machine");
        Question result = javaQuestionService.remove(question);
        assertNull(result);
    }

    @Test
    void getAll_ShouldReturnUnmodifiableCollection() {
        javaQuestionService.add("Q1", "A1");
        javaQuestionService.add("Q2", "A2");
        Collection<Question> result = javaQuestionService.getAll();
        assertEquals(2, result.size());
        assertThrows(UnsupportedOperationException.class, () -> {
            result.add(new Question("Q3", "A3"));
        });
    }

    @Test
    void getAll_ShouldReturnAllQuestionsAsQuestionObjects() {
        javaQuestionService.add("Q1", "A1");
        javaQuestionService.add("Q2", "A2");
        Collection<Question> result = javaQuestionService.getAll();
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(q -> q.getQuestion().equals("Q1") && q.getAnswer().equals("A1")));
        assertTrue(result.stream().anyMatch(q -> q.getQuestion().equals("Q2") && q.getAnswer().equals("A2")));
    }

    @Test
    void getRandomQuestion_WithQuestions_ShouldReturnQuestion() {
        javaQuestionService.add("Q1", "A1");
        javaQuestionService.add("Q2", "A2");
        javaQuestionService.add("Q3", "A3");
        Question result = javaQuestionService.getRandomQuestion();
        assertNotNull(result);
        assertTrue(result.getQuestion().matches("Q[123]"));
        assertTrue(result.getAnswer().matches("A[123]"));
    }

    @Test
    void getRandomQuestion_EmptyCollection_ShouldReturnNull() {
        Question result = javaQuestionService.getRandomQuestion();
        assertNull(result);
    }

    @Test
    void getRandomQuestion_MultipleCalls_ShouldReturnDifferentQuestions() {
        javaQuestionService.add("Q1", "A1");
        javaQuestionService.add("Q2", "A2");
        javaQuestionService.add("Q3", "A3");
        javaQuestionService.add("Q4", "A4");
        javaQuestionService.add("Q5", "A5");
        Set<Question> uniqueResults = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            Question randomQuestion = javaQuestionService.getRandomQuestion();
            if (randomQuestion != null) {
                uniqueResults.add(randomQuestion);
            }
        }
        assertTrue(uniqueResults.size() > 1, "Должны были вернуться разные вопросы, но: " + uniqueResults.size());
    }

    @Test
    void getRandomQuestion_Distribution_ShouldBeFair() {
        javaQuestionService.add("Q1", "A1");
        javaQuestionService.add("Q2", "A2");
        Map<String, Integer> distribution = new HashMap<>();
        int iterations = 1000;
        for (int i = 0; i < iterations; i++) {
            Question question = javaQuestionService.getRandomQuestion();
            distribution.merge(question.getQuestion(), 1, Integer::sum);
        }
        assertTrue(distribution.get("Q1") > iterations * 0.4); // ~40% минимум
        assertTrue(distribution.get("Q2") > iterations * 0.4); // ~40% минимум
    }

    @Test
    void find_ExistingQuestion_ShouldReturnQuestion() {
        String questionText = "Что такое Java?";
        String answerText = "Язык программирования";
        Question expected = javaQuestionService.add(questionText, answerText);
        Question result = javaQuestionService.find(questionText);
        assertNotNull(result);
        assertEquals(expected, result);
        assertEquals(questionText, result.getQuestion());
        assertEquals(answerText, result.getAnswer());
    }

    @Test
    void find_NonExistingQuestion_ShouldReturnNull() {
        String questionText = "Что такое Python?";
        Question result = javaQuestionService.find(questionText);
        assertNull(result);
    }

    @Test
    void find_WithDifferentCase_ShouldReturnNull() {
        Question question = new Question("Что такое Java?", "Язык программирования");
        javaQuestionService.add(question);
        Question result = javaQuestionService.find("что такое java?");
        assertNull(result);
    }

    @Test
    void find_EmptyCollection_ShouldReturnNull() {
        Question result = javaQuestionService.find("Есть вопросы");
        assertNull(result);
    }

    @Test
    void find_AfterAddingMultipleQuestions_ShouldFindCorrectOne() {
        javaQuestionService.add("Q1", "A1");
        javaQuestionService.add("Q2", "A2");
        javaQuestionService.add("Q3", "A3");
        Question result = javaQuestionService.find("Q2");
        assertNotNull(result);
        assertEquals("Q2", result.getQuestion());
        assertEquals("A2", result.getAnswer());
    }

    @Test
    void find_ShouldReturnFirstMatchingQuestion() {
        javaQuestionService.add("Уникальный вопрос", "Ответ 1");
        Question result = javaQuestionService.find("Уникальный вопрос");
        assertNotNull(result);
        assertEquals("Уникальный вопрос", result.getQuestion());
        assertEquals("Ответ 1", result.getAnswer());
    }

    @Test
    void add_DuplicateQuestionText_ShouldUpdateAnswer() {
        String questionText = "Что такое Java?";
        javaQuestionService.add(questionText, "Ответ 1");
        javaQuestionService.add(questionText, "Ответ 2"); // Обновляем ответ
        assertEquals(1, javaQuestionService.getAll().size());
        assertEquals("Ответ 2", javaQuestionService.find(questionText).getAnswer());
    }

    @Test
    void find_ExistingQuestion_ShouldReturnQuestionObject() {
        String questionText = "Что такое Java?";
        String answerText = "Язык программирования";
        javaQuestionService.add(questionText, answerText);
        Question result = javaQuestionService.find(questionText);
        assertNotNull(result);
        assertEquals(questionText, result.getQuestion());
        assertEquals(answerText, result.getAnswer());
    }
}
