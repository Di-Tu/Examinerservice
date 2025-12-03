package pro.sky.java.course2.examinerservice.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.*;

@Service
public class ExaminerServiceImpl implements ExaminerService {

    private final List<QuestionServices> questionServices;

    public ExaminerServiceImpl(@Qualifier("javaQuestionService") QuestionServices javaQuestionService, @Qualifier("mathQuestionService") QuestionServices mathQuestionService) {
        this.questionServices = List.of(javaQuestionService, mathQuestionService);
    }

    @Override
    public Collection<Question> getQuestions(int amount) {
        if (amount <= 0) {
            return Set.of();
        }
        Set<Question> allQuestions = new HashSet<>();
        for (QuestionServices service : questionServices) {
            allQuestions.addAll(service.getAll());
        }
        if (amount > allQuestions.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Запрошено больше вопросов (" + amount + "), чем доступно (" + allQuestions.size() + ")");
        }
        if (amount == allQuestions.size()) {
            return allQuestions;
        }
        Set<Question> randomQuestions = new HashSet<>();
        while (randomQuestions.size() < amount) {
            QuestionServices randomService = questionServices.get(new java.util.Random().nextInt(questionServices.size()));
            Question randomQuestion = randomService.getRandomQuestion();
            if (randomQuestion != null) {
                randomQuestions.add(randomQuestion);
            }
        }
        return randomQuestions;
    }

    @Override
    public Map<String, Object> getAllQuestionsFromAllSubjects() {
        Map<String, Object> result = new HashMap<>();
        List<Question> allQuestions = new ArrayList<>();
        Map<String, Integer> countBySubject = new HashMap<>();
        for (QuestionServices service : questionServices) {
            Collection<Question> subjectQuestions = service.getAll();
            allQuestions.addAll(subjectQuestions);
            String subjectName = service.getSubjectName();
            countBySubject.put(subjectName, subjectQuestions.size());
        }
        result.put("totalCount", allQuestions.size());
        result.put("countBySubject", countBySubject);
        result.put("questions", allQuestions);
        return result;
    }

    private String getSubjectName(QuestionServices service) {
        String className = service.getClass().getSimpleName();
        if (className.contains("Java")) {
            return "Java";
        } else if (className.contains("Math")) {
            return "Math";
        } else {
            return "Other";
        }
    }
}