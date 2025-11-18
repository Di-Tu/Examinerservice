package pro.sky.java.course2.examinerservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.Collection;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExaminerServiceImplTest {

    @Mock
    private QuestionServices questionService;

    @InjectMocks
    private ExaminerServiceImpl examinerService;

    private Set<Question> testQuestions;

    @BeforeEach
    void setUp() {
        testQuestions = Set.of(new Question("Q1", "A1"), new Question("Q2", "A2"), new Question("Q3", "A3"), new Question("Q4", "A4"), new Question("Q5", "A5"));
    }

    @Test
    void getQuestions_ValidAmount_ShouldReturnUniqueQuestions() {
        int amount = 3;
        when(questionService.getAll()).thenReturn(testQuestions);
        when(questionService.getRandomQuestion()).thenReturn(new Question("Q1", "A1")).thenReturn(new Question("Q2", "A2")).thenReturn(new Question("Q3", "A3"));
        Collection<Question> result = examinerService.getQuestions(amount);
        assertNotNull(result);
        assertEquals(amount, result.size());
        verify(questionService, times(3)).getRandomQuestion();
    }

    @Test
    void getQuestions_AmountEqualsTotal_ShouldReturnAllQuestions() {
        int amount = testQuestions.size();
        when(questionService.getAll()).thenReturn(testQuestions);
        Collection<Question> result = examinerService.getQuestions(amount);
        assertNotNull(result);
        assertEquals(amount, result.size());
        assertEquals(testQuestions.size(), result.size());
        verify(questionService, never()).getRandomQuestion();
    }

    @Test
    void getQuestions_AmountExceedsTotal_ShouldThrowException() {
        int amount = 10;
        when(questionService.getAll()).thenReturn(testQuestions);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> examinerService.getQuestions(amount));

        assertTrue(exception.getMessage().contains("Запрошено больше вопросов"));
        verify(questionService, never()).getRandomQuestion();
    }

    @Test
    void getQuestions_ZeroAmount_ShouldReturnEmptyCollection() {
        int amount = 0;
        Collection<Question> result = examinerService.getQuestions(amount);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(questionService, never()).getAll();
        verify(questionService, never()).getRandomQuestion();
    }

    @Test
    void getQuestions_NegativeAmount_ShouldReturnEmptyCollection() {
        int amount = -5;
        Collection<Question> result = examinerService.getQuestions(amount);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(questionService, never()).getAll();
        verify(questionService, never()).getRandomQuestion();
    }

    @Test
    void getQuestions_EnsureUniqueQuestions() {
        int amount = 3;
        when(questionService.getAll()).thenReturn(testQuestions);
        when(questionService.getRandomQuestion()).thenReturn(new Question("Q1", "A1")).thenReturn(new Question("Q1", "A1")) // дубликат
                .thenReturn(new Question("Q2", "A2")).thenReturn(new Question("Q1", "A1")) // снова дубликат
                .thenReturn(new Question("Q3", "A3"));
        Collection<Question> result = examinerService.getQuestions(amount);
        assertEquals(amount, result.size());
        assertEquals(amount, result.stream().distinct().count());
        verify(questionService, atLeast(amount)).getRandomQuestion();
    }

    @Test
    void getQuestions_SingleQuestionAvailable() {
        Question singleQuestion = new Question("Single Q", "Single A");
        Set<Question> singleQuestionSet = Set.of(singleQuestion);
        when(questionService.getAll()).thenReturn(singleQuestionSet);
        Collection<Question> result = examinerService.getQuestions(1);
        assertEquals(1, result.size());
        assertTrue(result.contains(singleQuestion));
        verify(questionService, never()).getRandomQuestion();
    }

    @Test
    void getQuestions_OneQuestionInCollection_ShouldReturnThatQuestion() {
        Question singleQuestion = new Question("Single", "Answer");
        when(questionService.getAll()).thenReturn(Set.of(singleQuestion));
        Collection<Question> result = examinerService.getQuestions(1);
        assertEquals(1, result.size());
        assertTrue(result.contains(singleQuestion));
    }

    @Test
    void getQuestions_WhenRandomReturnsDuplicates_ShouldMakeAdditionalCalls() {
        Question question1 = new Question("Q1", "A1");
        Question question2 = new Question("Q2", "A2");
        when(questionService.getAll()).thenReturn(Set.of(question1, question2, new Question("Q3", "A3")));
        when(questionService.getRandomQuestion()).thenReturn(question1).thenReturn(question1).thenReturn(question2);
        Collection<Question> result = examinerService.getQuestions(2);
        assertEquals(2, result.size());
        verify(questionService, times(3)).getRandomQuestion(); // На один вызов больше из-за дубликата
    }
}