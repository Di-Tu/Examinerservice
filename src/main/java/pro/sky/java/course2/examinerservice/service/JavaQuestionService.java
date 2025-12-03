package pro.sky.java.course2.examinerservice.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.repository.JavaQuestionRepository;

import java.util.Collection;
import java.util.Random;

@Service
@Qualifier("javaQuestionService")
public class JavaQuestionService implements QuestionServices {

    private final JavaQuestionRepository questionRepository;
    private final Random random = new Random();

    public JavaQuestionService(JavaQuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @PostConstruct
    public void initializeJavaQuestions() {
        add("Что такое Java?", "Язык программирования");
        add("Что такое JVM?", "Java Virtual Machine");
        add("Что такое ООП?", "Объектно-ориентированное программирование");
        add("Что такое наследование?", "Механизм наследования полей и методов родительского класса");
        add("Что такое инкапсуляция?", "Сокрытие реализации и данных");
        add("Что такое полиморфизм?", "Возможность использования одного интерфейса для разных типов");
        add("Что такое ArrayList?", "Реализация динамического массива");
        add("Что такое HashMap?", "Структура данных ключ-значение");
        add("Что такое Spring?", "Фреймворк для создания приложений");
        add("Что такое Maven?", "Инструмент для сборки проектов");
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
        return "Java";
    }
}