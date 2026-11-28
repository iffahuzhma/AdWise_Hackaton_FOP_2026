package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import my.edu.um.adwise.ui.Router;

/** Owner: A */
public class QuizView {

    public static Parent create(Router r) {
        return Screens.todo("Risk quiz",
            "One ToggleGroup of RadioButtons per question from r.app().quizQuestions() and quizOptions(q). On submit, build int[] answers (-1 if unanswered) and call r.app().submitQuiz(answers); show the profile and getAdvice(). Catches InvalidInputException.");
    }
}
