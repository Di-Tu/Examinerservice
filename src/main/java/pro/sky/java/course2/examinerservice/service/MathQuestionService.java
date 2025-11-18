package pro.sky.java.course2.examinerservice.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.repository.MathQuestionRepository;

import java.util.Collection;
import java.util.Random;

@Service
@Qualifier("mathQuestionService")
public class MathQuestionService implements QuestionServices {

    private final MathQuestionRepository questionRepository;
    private final Random random = new Random();

    public MathQuestionService(MathQuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @PostConstruct
    public void initializeMathQuestions() {
        add("2 + 2", "4");
        add("5 * 5", "25");
        add("10 / 2", "5");
        add("15 - 7", "8");
        add("3^2", "9");
        add("√16", "4");
        add("7 * 8", "56");
        add("100 / 10", "10");
        add("12 + 15", "27");
        add("20 - 13", "7");
    }

    @Override
    public Question add(String question, String answer) {
        return questionRepository.add(new Question(question, answer));
    }

    @Override
    public Question add(Question question) {
        return questionRepository.add(question);
    }

    @Override
    public Question remove(Question question) {
        return questionRepository.remove(question);
    }

    @Override
    public Collection<Question> getAll() {
        return questionRepository.getAll();
    }

    @Override
    public Question getRandomQuestion() {
        Collection<Question> allQuestions = questionRepository.getAll();
        if (allQuestions.isEmpty()) {
            return null;
        }
        int randomIndex = random.nextInt(allQuestions.size());
        return allQuestions.stream().skip(randomIndex).findFirst().orElse(null);
    }

    @Override
    public Question find(String question) {
        return questionRepository.find(question).orElse(null);
    }

    @Override
    public String getSubjectName() {
        return "Math";
    }
}