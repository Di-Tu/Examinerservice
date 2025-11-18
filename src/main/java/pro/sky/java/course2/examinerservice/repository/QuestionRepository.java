package pro.sky.java.course2.examinerservice.repository;

import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.Collection;
import java.util.Optional;

public interface QuestionRepository {

    Question add(Question question);

    Question remove(Question question);

    Collection<Question> getAll();

    //Поиск нужного вопрос-ответ по точному совпадению вопроса
    Optional<Question> find(String question);
}
