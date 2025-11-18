package pro.sky.java.course2.examinerservice.repository;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
@Primary
public class JavaQuestionRepository implements QuestionRepository {

    private final Map<String, Question> questions = new HashMap<>();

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
        return questions.values();
    }

    @Override
    public Optional<Question> find(String question) {
        return Optional.ofNullable(questions.get(question));
    }
}
