package my.edu.um.adwise.ui.screens;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import my.edu.um.adwise.exception.AdWiseException;
import my.edu.um.adwise.model.profile.RiskProfile;
import my.edu.um.adwise.model.user.Investor;
import my.edu.um.adwise.ui.Router;

/** Risk quiz: questions come from the backend, the profile is set by submitQuiz. Owner: A */
public class QuizView {

    public static Parent create(Router r) {
        String[] questions = r.app().quizQuestions();
        ToggleGroup[] groups = new ToggleGroup[questions.length];

        VBox list = new VBox(14);
        for (int q = 0; q < questions.length; q++) {
            groups[q] = new ToggleGroup();
            Label text = new Label((q + 1) + ". " + questions[q]);
            text.getStyleClass().add("card-heading");
            text.setWrapText(true);
            VBox box = new VBox(6, text);
            String[] options = r.app().quizOptions(q);
            for (int o = 0; o < options.length; o++) {
                RadioButton rb = new RadioButton(options[o]);
                rb.setToggleGroup(groups[q]);
                rb.setUserData(o);
                box.getChildren().add(rb);
            }
            box.getStyleClass().add("card");
            list.getChildren().add(box);
        }

        Label result = new Label();
        result.getStyleClass().add("result-text");
        Label advice = new Label();
        advice.setWrapText(true);

        Investor inv = (Investor) r.app().currentUser();
        if (inv.getProfile() != null)
            result.setText("Current profile: " + inv.getProfile().name()
                    + ". Answer again to change it.");

        Button submit = new Button("See my result");
        submit.setOnAction(e -> {
            int[] answers = new int[questions.length];
            for (int q = 0; q < questions.length; q++)
                answers[q] = groups[q].getSelectedToggle() == null
                        ? -1 : (Integer) groups[q].getSelectedToggle().getUserData();
            try {
                RiskProfile p = r.app().submitQuiz(answers);   // InvalidInput if any is -1
                result.setText("Your risk profile: " + p.name());
                advice.setText(p.getAdvice());
            } catch (AdWiseException ex) {
                r.showError(ex);
            }
        });

        return Screens.page("Risk Quiz", list, submit, result, advice);
    }
}
