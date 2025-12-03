package pro.sky.java.course2.examinerservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.server.ResponseStatusException;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExaminerServiceImplTest {

    @Mock
    @Qualifier("javaQuestionService")
    private QuestionServices javaQuestionService;

    @Mock
    @Qualifier("mathQuestionService")
    private QuestionServices mathQuestionService;

    private ExaminerServiceImpl examinerService;

    @BeforeEach
    void setUp() {
        examinerService = new ExaminerServiceImpl(javaQuestionService, mathQuestionService);
    }

    @Test
    void getQuestions_ValidAmount_ShouldReturnQuestionsFromBothServices() {
        int amount = 3;
        Set<Question> javaQuestions = Set.of(new Question("Что такое Java?", "Язык"), new Question("Что такое JVM?", "Виртуальная машина"));
        Set<Question> mathQuestions = Set.of(new Question("2 + 2", "4"), new Question("5 * 5", "25"));
        when(javaQuestionService.getAll()).thenReturn(javaQuestions);
        when(mathQuestionService.getAll()).thenReturn(mathQuestions);
        when(javaQuestionService.getRandomQuestion()).thenReturn(new Question("Что такое Java?", "Язык")).thenReturn(new Question("Что такое JVM?", "Виртуальная машина"));
        when(mathQuestionService.getRandomQuestion()).thenReturn(new Question("2 + 2", "4"));
        Collection<Question> result = examinerService.getQuestions(amount);
        assertNotNull(result);
        assertEquals(amount, result.size());
        verify(javaQuestionService, atLeastOnce()).getRandomQuestion();
        verify(mathQuestionService, atLeastOnce()).getRandomQuestion();
    }

    @Test
    void getQuestions_AmountExceedsTotal_ShouldThrowException() {
        int amount = 10;
        Set<Question> javaQuestions = Set.of(new Question("Q1", "A1"));
        Set<Question> mathQuestions = Set.of(new Question("Q2", "A2"));
        when(javaQuestionService.getAll()).thenReturn(javaQuestions);
        when(mathQuestionService.getAll()).thenReturn(mathQuestions);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> examinerService.getQuestions(amount));
        assertTrue(exception.getMessage().contains("Запрошено больше вопросов"));
        assertTrue(exception.getMessage().contains("10"));
        assertTrue(exception.getMessage().contains("2"));
    }

    @Test
    void getQuestions_ZeroAmount_ShouldReturnEmptyCollection() {
        Collection<Question> result = examinerService.getQuestions(0);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getQuestions_OneServiceEmpty_ShouldWorkWithOtherService() {
        int amount = 2;
        Set<Question> javaQuestions = Set.of(); // Пустой сервис
        Set<Question> mathQuestions = Set.of(new Question("2 + 2", "4"), new Question("5 * 5", "25"), new Question("10 / 2", "5"));

        when(javaQuestionService.getAll()).thenReturn(javaQuestions);
        when(mathQuestionService.getAll()).thenReturn(mathQuestions);
        when(mathQuestionService.getRandomQuestion()).thenReturn(new Question("2 + 2", "4")).thenReturn(new Question("5 * 5", "25")).thenReturn(new Question("10 / 2", "5"));
        Collection<Question> result = examinerService.getQuestions(amount);
        assertNotNull(result);
        assertEquals(amount, result.size());
        verify(mathQuestionService, atLeast(amount)).getRandomQuestion();
    }

    @Test
    void getAllQuestionsFromAllSubjects_ShouldReturnAllQuestionsWithCount() {
        Set<Question> javaQuestions = Set.of(new Question("Что такое Java?", "Язык"), new Question("Что такое JVM?", "Виртуальная машина"));
        Set<Question> mathQuestions = Set.of(new Question("2 + 2", "4"), new Question("5 * 5", "25"), new Question("10 / 2", "5"));
        when(javaQuestionService.getAll()).thenReturn(javaQuestions);
        when(mathQuestionService.getAll()).thenReturn(mathQuestions);
        when(javaQuestionService.getSubjectName()).thenReturn("Java");
        when(mathQuestionService.getSubjectName()).thenReturn("Math");
        Map<String, Object> result = examinerService.getAllQuestionsFromAllSubjects();
        assertNotNull(result);
        assertEquals(5, result.get("totalCount"));

        @SuppressWarnings("unchecked") Map<String, Integer> countBySubject = (Map<String, Integer>) result.get("countBySubject");
        assertNotNull(countBySubject);
        assertEquals(2, countBySubject.get("Java"));
        assertEquals(3, countBySubject.get("Math"));

        @SuppressWarnings("unchecked") List<Question> allQuestions = (List<Question>) result.get("questions");
        assertNotNull(allQuestions);
        assertEquals(5, allQuestions.size());

        verify(javaQuestionService).getAll();
        verify(mathQuestionService).getAll();
        verify(javaQuestionService).getSubjectName();
        verify(mathQuestionService).getSubjectName();
    }

    @Test
    void getAllQuestionsFromAllSubjects_EmptyRepositories_ShouldReturnEmptyResult() {
        when(javaQuestionService.getAll()).thenReturn(Set.of());
        when(mathQuestionService.getAll()).thenReturn(Set.of());
        when(javaQuestionService.getSubjectName()).thenReturn("Java");
        when(mathQuestionService.getSubjectName()).thenReturn("Math");
        Map<String, Object> result = examinerService.getAllQuestionsFromAllSubjects();
        assertNotNull(result);
        assertEquals(0, result.get("totalCount"));

        @SuppressWarnings("unchecked") Map<String, Integer> countBySubject = (Map<String, Integer>) result.get("countBySubject");
        assertNotNull(countBySubject);
        assertEquals(0, countBySubject.get("Java"));
        assertEquals(0, countBySubject.get("Math"));

        @SuppressWarnings("unchecked") List<Question> allQuestions = (List<Question>) result.get("questions");
        assertNotNull(allQuestions);
        assertTrue(allQuestions.isEmpty());
    }

    @Test
    void getAllQuestionsFromAllSubjects_OneServiceEmpty_ShouldReturnMixedResult() {
        Set<Question> javaQuestions = Set.of(); // Пустой Java сервис
        Set<Question> mathQuestions = Set.of(new Question("2 + 2", "4"), new Question("5 * 5", "25"));
        when(javaQuestionService.getAll()).thenReturn(javaQuestions);
        when(mathQuestionService.getAll()).thenReturn(mathQuestions);
        when(javaQuestionService.getSubjectName()).thenReturn("Java");
        when(mathQuestionService.getSubjectName()).thenReturn("Math");
        Map<String, Object> result = examinerService.getAllQuestionsFromAllSubjects();
        assertNotNull(result);
        assertEquals(2, result.get("totalCount"));

        @SuppressWarnings("unchecked") Map<String, Integer> countBySubject = (Map<String, Integer>) result.get("countBySubject");
        assertNotNull(countBySubject);
        assertEquals(0, countBySubject.get("Java"));
        assertEquals(2, countBySubject.get("Math"));

        @SuppressWarnings("unchecked") List<Question> allQuestions = (List<Question>) result.get("questions");
        assertNotNull(allQuestions);
        assertEquals(2, allQuestions.size());
    }
}