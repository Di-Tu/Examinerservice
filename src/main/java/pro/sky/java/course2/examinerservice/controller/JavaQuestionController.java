package pro.sky.java.course2.examinerservice.controller;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pro.sky.java.course2.examinerservice.domain.Question;
import pro.sky.java.course2.examinerservice.service.QuestionServices;

import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/exam/java")
public class JavaQuestionController {

    private final QuestionServices service;

    public JavaQuestionController(@Qualifier("javaQuestionService") QuestionServices service) {
        this.service = service;
    }

    @GetMapping("/add")
    public Question addQuestion(@RequestParam String question, @RequestParam String answer) {
        return service.add(question, answer);
    }

    @GetMapping("/remove")
    public Question removeQuestion(@RequestParam String question, @RequestParam String answer) {
        Question questionToRemove = new Question(question, answer);
        return service.remove(questionToRemove);
    }

    @GetMapping
    public Map<String, Object> getQuestions() {
        Collection<Question> questions = service.getAll();
        return Map.of("count", questions.size(), "questions", questions);
    }

    //     Найти вопрос по точному совпадению текста вопроса
    @GetMapping("/find")
    public ResponseEntity<Question> findQuestion(@RequestParam String question) {
        Question found = service.find(question);
        if (found == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(found);
    }
}