package pro.sky.java.course2.examinerservice.service;

import org.springframework.stereotype.Service;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JavaQuestionService implements QuestionServices {

    private final Map<String, String> questions = new HashMap<>(); // вопрос -> ответ
    private final Random random = new Random();

    @Override
    public Question add(String question, String answer) {
        questions.put(question, answer);
        return new Question(question, answer);
    }

    @Override
    public Question add(Question question) {
        questions.put(question.getQuestion(), question.getAnswer());
        return question;
    }

    @Override
    public Question remove(Question question) {
        String removedAnswer = questions.remove(question.getQuestion());
        if (removedAnswer != null) {
            return new Question(question.getQuestion(), removedAnswer);
        }
        return null;
    }

    @Override
    public Collection<Question> getAll() {
        return questions.entrySet().stream()
                .map(entry -> new Question(entry.getKey(), entry.getValue()))
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public Question getRandomQuestion() {
        if (questions.isEmpty()) {
            return null;
        }
        List<String> questionList = new ArrayList<>(questions.keySet());
        String randomQuestion = questionList.get(random.nextInt(questionList.size()));
        return new Question(randomQuestion, questions.get(randomQuestion));
    }

    @Override
    public Question find(String question) {
        String answer = questions.get(question);
        if (answer != null) {
            return new Question(question, answer);
        }
        return null;
    }
}