package pro.sky.java.course2.examinerservice.service;

import pro.sky.java.course2.examinerservice.domain.Question;

import java.util.Collection;
import java.util.Map;

public interface ExaminerService {

    Collection<Question> getQuestions(int amount);

    Map<String, Object> getAllQuestionsFromAllSubjects();
}
