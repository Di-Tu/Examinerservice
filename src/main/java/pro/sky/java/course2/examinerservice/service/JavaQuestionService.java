package pro.sky.java.course2.examinerservice.service;

import org.springframework.stereotype.Service;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.*;

@Service
public class JavaQuestionService implements QuestionServices {

    private final Map<String, Question> questions = new HashMap<>();
    private final Random random = new Random();

    @Override
    public Question add(String question, String answer) {
        Question newQuestion = new Question(question, answer);
        questions.put(question, newQuestion);
        return newQuestion;
    }

    @Override
    public Question add(Question question) {
        questions.put(question.getQuestion(), question);
        return question;
    }

    @Override
    public Question remove(Question question) {
        return questions.remove(question.getQuestion());
    }

    @Override
    public Collection<Question> getAll() {
        return Collections.unmodifiableCollection(questions.values());
    }

    @Override
    public Question getRandomQuestion() {
        if (questions.isEmpty()) {
            return null;
        }
        List<Question> questionList = new ArrayList<>(questions.values());
        return questionList.get(random.nextInt(questionList.size()));
    }

    @Override
    public Question find(String question) {
        return questions.get(question);
    }
}