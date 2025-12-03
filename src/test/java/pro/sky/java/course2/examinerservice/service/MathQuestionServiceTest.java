package pro.sky.java.course2.examinerservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.repository.MathQuestionRepository;

import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MathQuestionServiceTest {

    @Mock
    private MathQuestionRepository questionRepository;

    private MathQuestionService mathQuestionService;

    @BeforeEach
    void setUp() {
        mathQuestionService = new MathQuestionService(questionRepository);
    }

    @Test
    void add_WithQuestionAndAnswer_ShouldCallRepository() {
        String questionText = "2 + 2";
        String answerText = "4";
        Question expectedQuestion = new Question(questionText, answerText);
        when(questionRepository.add(any(Question.class))).thenReturn(expectedQuestion);
        Question result = mathQuestionService.add(questionText, answerText);
        assertNotNull(result);
        assertEquals(questionText, result.getQuestion());
        assertEquals(answerText, result.getAnswer());
        verify(questionRepository, times(1)).add(any(Question.class));
    }

    @Test
    void add_WithQuestionObject_ShouldCallRepository() {
        Question question = new Question("5 * 5", "25");
        when(questionRepository.add(question)).thenReturn(question);
        Question result = mathQuestionService.add(question);
        assertNotNull(result);
        assertEquals(question, result);
        verify(questionRepository).add(question);
    }

    @Test
    void remove_ShouldOnlyAffectMathQuestions() {
        Question mathQuestion = new Question("5 * 5", "25");
        when(questionRepository.remove(mathQuestion)).thenReturn(mathQuestion);
        Question result = mathQuestionService.remove(mathQuestion);
        assertNotNull(result);
        assertEquals(mathQuestion, result);
        verify(questionRepository).remove(mathQuestion);
    }

    @Test
    void remove_ExistingQuestion_ShouldCallRepository() {
        Question question = new Question("10 / 2", "5");
        when(questionRepository.remove(question)).thenReturn(question);
        Question result = mathQuestionService.remove(question);
        assertNotNull(result);
        assertEquals(question, result);
        verify(questionRepository).remove(question);
    }

    @Test
    void getAll_ShouldCallRepository() {
        Collection<Question> expectedQuestions = java.util.List.of(new Question("2 + 2", "4"), new Question("5 * 5", "25"));
        when(questionRepository.getAll()).thenReturn(expectedQuestions);
        Collection<Question> result = mathQuestionService.getAll();
        assertNotNull(result);
        assertEquals(expectedQuestions.size(), result.size());
        verify(questionRepository).getAll();
    }

    @Test
    void getSubjectName_ShouldReturnMath() {
        String subjectName = mathQuestionService.getSubjectName();
        assertEquals("Math", subjectName);
    }

    @Test
    void find_ExistingQuestion_ShouldReturnQuestion() {
        String questionText = "2 + 2";
        Question expectedQuestion = new Question(questionText, "4");
        when(questionRepository.find(questionText)).thenReturn(Optional.of(expectedQuestion));
        Question result = mathQuestionService.find(questionText);
        assertNotNull(result);
        assertEquals(expectedQuestion, result);
        verify(questionRepository).find(questionText);
    }

    @Test
    void find_NonExistingQuestion_ShouldReturnNull() {
        String questionText = "Несуществующий вопрос";
        when(questionRepository.find(questionText)).thenReturn(Optional.empty());
        Question result = mathQuestionService.find(questionText);
        assertNull(result);
        verify(questionRepository).find(questionText);
    }

    @Test
    void getRandomQuestion_WithQuestions_ShouldReturnQuestion() {
        Collection<Question> questions = java.util.List.of(new Question("2 + 2", "4"), new Question("5 * 5", "25"));
        when(questionRepository.getAll()).thenReturn(questions);
        Question result = mathQuestionService.getRandomQuestion();
        assertNotNull(result);
        assertTrue(result.getQuestion().matches("2 \\+ 2|5 \\* 5"));
        verify(questionRepository).getAll();
    }

    @Test
    void getRandomQuestion_EmptyCollection_ShouldReturnNull() {
        when(questionRepository.getAll()).thenReturn(java.util.List.of());
        Question result = mathQuestionService.getRandomQuestion();
        assertNull(result);
        verify(questionRepository).getAll();
    }
}