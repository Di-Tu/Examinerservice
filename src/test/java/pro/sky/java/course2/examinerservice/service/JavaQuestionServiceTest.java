package pro.sky.java.course2.examinerservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.repository.JavaQuestionRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JavaQuestionServiceTest {

    @Mock
    private JavaQuestionRepository questionRepository;

    private JavaQuestionService javaQuestionService;

    @BeforeEach
    void setUp() {
        javaQuestionService = new JavaQuestionService(questionRepository);
    }

    @Test
    void add_WithQuestionAndAnswer_ShouldCallRepository() {
        String questionText = "Что такое Java?";
        String answerText = "Язык программирования";
        Question expectedQuestion = new Question(questionText, answerText);
        when(questionRepository.add(any(Question.class))).thenReturn(expectedQuestion);
        Question result = javaQuestionService.add(questionText, answerText);
        assertNotNull(result);
        assertEquals(questionText, result.getQuestion());
        assertEquals(answerText, result.getAnswer());
        verify(questionRepository, times(1)).add(any(Question.class));
    }

    @Test
    void add_WithQuestionObject_ShouldCallRepository() {
        Question question = new Question("Что такое OOP?", "Объектно-Ориентированное программирование");
        when(questionRepository.add(question)).thenReturn(question);
        Question result = javaQuestionService.add(question);
        assertNotNull(result);
        assertEquals(question, result);
        verify(questionRepository, times(1)).add(question);
    }

    @Test
    void add_DuplicateQuestion_ShouldUpdateAnswer() {
        String questionText = "Что такое Java?";
        Question question1 = new Question(questionText, "Язык программирования");
        Question question2 = new Question(questionText, "Платформа");
        when(questionRepository.add(any(Question.class))).thenReturn(question1, question2);
        javaQuestionService.add(question1);
        javaQuestionService.add(question2);
        verify(questionRepository, times(2)).add(any(Question.class));
    }


    @Test
    void remove_ExistingQuestion_ShouldCallRepositoryAndReturnQuestion() {
        String questionText = "What is JVM?";
        String answerText = "Java Virtual Machine";
        Question question = new Question(questionText, answerText);
        when(questionRepository.remove(question)).thenReturn(question);
        Question result = javaQuestionService.remove(question);
        assertNotNull(result);
        assertEquals(questionText, result.getQuestion());
        assertEquals(answerText, result.getAnswer());
        verify(questionRepository).remove(question);
    }

    @Test
    void remove_NonExistingQuestion_ShouldReturnNull() {
        Question question = new Question("Что такое JVM?", "Java Virtual Machine");
        when(questionRepository.remove(question)).thenReturn(null);
        Question result = javaQuestionService.remove(question);
        assertNull(result);
        verify(questionRepository).remove(question);
    }

    @Test
    void getAll_ShouldCallRepositoryAndReturnCollection() {
        Collection<Question> expectedQuestions = Arrays.asList(new Question("Q1", "A1"), new Question("Q2", "A2"));
        when(questionRepository.getAll()).thenReturn(expectedQuestions);
        Collection<Question> result = javaQuestionService.getAll();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsAll(expectedQuestions));
        verify(questionRepository).getAll();
    }

    @Test
    void getAll_EmptyRepository_ShouldReturnEmptyCollection() {
        when(questionRepository.getAll()).thenReturn(Collections.emptyList());
        Collection<Question> result = javaQuestionService.getAll();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(questionRepository).getAll();
    }

    @Test
    void getRandomQuestion_WithQuestions_ShouldReturnQuestion() {
        Collection<Question> questions = Arrays.asList(new Question("Q1", "A1"), new Question("Q2", "A2"), new Question("Q3", "A3"));
        when(questionRepository.getAll()).thenReturn(questions);
        Question result = javaQuestionService.getRandomQuestion();
        assertNotNull(result);
        assertTrue(result.getQuestion().matches("Q[123]"));
        assertTrue(result.getAnswer().matches("A[123]"));
        verify(questionRepository).getAll();
    }

    @Test
    void getRandomQuestion_EmptyCollection_ShouldReturnNull() {
        when(questionRepository.getAll()).thenReturn(Collections.emptyList());
        Question result = javaQuestionService.getRandomQuestion();
        assertNull(result);
        verify(questionRepository).getAll();
    }

    @Test
    void getRandomQuestion_MultipleCalls_ShouldReturnDifferentQuestions() {
        Collection<Question> questions = Arrays.asList(new Question("Q1", "A1"), new Question("Q2", "A2"), new Question("Q3", "A3"), new Question("Q4", "A4"), new Question("Q5", "A5"));
        when(questionRepository.getAll()).thenReturn(questions);
        Set<Question> uniqueResults = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            Question randomQuestion = javaQuestionService.getRandomQuestion();
            if (randomQuestion != null) {
                uniqueResults.add(randomQuestion);
            }
        }
        assertTrue(uniqueResults.size() > 1, "Должны были вернуться разные вопросы, но получили: " + uniqueResults.size());
        verify(questionRepository, times(100)).getAll();
    }

    @Test
    void getSubjectName_ShouldReturnJava() {
        String subjectName = javaQuestionService.getSubjectName();
        assertEquals("Java", subjectName);
    }

    @Test
    void find_ExistingQuestion_ShouldReturnQuestion() {
        String questionText = "Что такое Java?";
        String answerText = "Язык программирования";
        Question expectedQuestion = new Question(questionText, answerText);
        when(questionRepository.find(questionText)).thenReturn(Optional.of(expectedQuestion));
        Question result = javaQuestionService.find(questionText);
        assertNotNull(result);
        assertEquals(expectedQuestion, result);
        assertEquals(questionText, result.getQuestion());
        assertEquals(answerText, result.getAnswer());
        verify(questionRepository).find(questionText);
    }

    @Test
    void find_NonExistingQuestion_ShouldReturnNull() {
        String questionText = "Что такое Python?";
        when(questionRepository.find(questionText)).thenReturn(Optional.empty());
        Question result = javaQuestionService.find(questionText);
        assertNull(result);
        verify(questionRepository).find(questionText);
    }

    @Test
    void find_WithDifferentCase_ShouldReturnNull() {
        String storedQuestion = "Что такое Java?";
        String searchQuestion = "что такое java?";
        when(questionRepository.find(searchQuestion)).thenReturn(Optional.empty());
        Question result = javaQuestionService.find(searchQuestion);
        assertNull(result);
        verify(questionRepository).find(searchQuestion);
    }

    @Test
    void find_EmptyRepository_ShouldReturnNull() {
        String questionText = "Есть вопросы";
        when(questionRepository.find(questionText)).thenReturn(Optional.empty());
        Question result = javaQuestionService.find(questionText);
        assertNull(result);
        verify(questionRepository).find(questionText);
    }

    @Test
    void find_AfterAddingMultipleQuestions_ShouldFindCorrectOne() {
        String targetQuestion = "Q2";
        Question expectedQuestion = new Question("Q2", "A2");
        when(questionRepository.find(targetQuestion)).thenReturn(Optional.of(expectedQuestion));
        Question result = javaQuestionService.find(targetQuestion);
        assertNotNull(result);
        assertEquals("Q2", result.getQuestion());
        assertEquals("A2", result.getAnswer());
        verify(questionRepository).find(targetQuestion);
    }

    @Test
    void add_DuplicateQuestionText_ShouldUpdateAnswer() {
        String questionText = "Что такое Java?";
        Question firstQuestion = new Question(questionText, "Ответ 1");
        Question secondQuestion = new Question(questionText, "Ответ 2");
        when(questionRepository.add(any(Question.class))).thenReturn(firstQuestion, secondQuestion);
        when(questionRepository.find(questionText)).thenReturn(Optional.of(secondQuestion));
        javaQuestionService.add(firstQuestion);
        javaQuestionService.add(secondQuestion);
        Question found = javaQuestionService.find(questionText);
        assertEquals("Ответ 2", found.getAnswer());
        verify(questionRepository, times(2)).add(any(Question.class));
        verify(questionRepository).find(questionText);
    }

    @Test
    void integration_AddFindRemove_ShouldWorkCorrectly() {
        String questionText = "Что такое Spring?";
        String answerText = "Фреймворк";
        Question question = new Question(questionText, answerText);
        when(questionRepository.add(question)).thenReturn(question);
        when(questionRepository.find(questionText)).thenReturn(Optional.of(question));
        when(questionRepository.remove(question)).thenReturn(question);
        Question added = javaQuestionService.add(question);
        assertNotNull(added);
        assertEquals(question, added);
        Question found = javaQuestionService.find(questionText);
        assertNotNull(found);
        assertEquals(question, found);
        Question removed = javaQuestionService.remove(question);
        assertNotNull(removed);
        assertEquals(question, removed);
        verify(questionRepository).add(question);
        verify(questionRepository).find(questionText);
        verify(questionRepository).remove(question);
    }
}