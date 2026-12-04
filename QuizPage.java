package site;

import java.util.List;
import java.util.Map;

// Short quiz. Answers are checked here on the server.
final class QuizPage {
    // answer is the position of the correct choice, starting at 0.
    private record Question(String text, List<String> choices, int answer, String source) {}

    private static final List<Question> QUESTIONS = List.of(
            new Question("According to Dei Verbum 2, why did God choose to reveal himself?",
                    List.of("Because people demanded it", "In his goodness and wisdom", "To replace human reason"), 1, "Dei Verbum 2"),
            new Question("Which passage says God can be perceived in what he has made?",
                    List.of("Romans 1:20", "John 1:14", "Hebrews 1:1-2"), 0, "Romans 1:20"),
            new Question("In whom is revelation brought to its fullness?",
                    List.of("The prophets", "The apostles", "Jesus Christ"), 2, "Dei Verbum 2 and 4"),
            new Question("How does the Magisterium relate to the word of God?",
                    List.of("It stands above it", "It serves it", "It is separate from it"), 1, "Dei Verbum 10"),
            new Question("How many books are in the Catholic canon of Scripture?",
                    List.of("66", "73", "81"), 1, "Catechism 120"),
            new Question("Which passage teaches that every person is made in the image of God?",
                    List.of("Genesis 1:27", "Acts 2:44-45", "2 Timothy 3:16"), 0, "Genesis 1:27"),
            new Question("What is the common good?",
                    List.of("The wealth held by the majority", "Social conditions that let everyone reach fulfillment", "The rules of a single group"), 1, "Compendium of the Social Doctrine, 164"),
            new Question("Which principle says we belong to one another?",
                    List.of("Solidarity", "Privacy", "Competition"), 0, "Compendium of the Social Doctrine, 192-196"));

    static String render(String user) {
        return build(null, user);
    }

    static String result(Map<String, String> answers, String user) {
        return build(answers, user);
    }

    // answers is null before the quiz is submitted.
    private static String build(Map<String, String> answers, String user) {
        StringBuilder items = new StringBuilder();
        int score = 0;

        for (int i = 0; i < QUESTIONS.size(); i++) {
            Question q = QUESTIONS.get(i);
            String key = "q" + i;
            String picked = answers == null ? "" : answers.getOrDefault(key, "");
            boolean correct = picked.equals(String.valueOf(q.answer()));
            if (correct) score++;

            items.append("<fieldset><legend>").append(i + 1).append(". ").append(q.text()).append("</legend>");
            for (int c = 0; c < q.choices().size(); c++) {
                items.append("<label class=\"choice\"><input type=\"radio\" required name=\"").append(key)
                        .append("\" value=\"").append(c).append('"')
                        .append(picked.equals(String.valueOf(c)) ? " checked" : "")
                        .append("><span>").append(q.choices().get(c)).append("</span></label>");
            }
            if (answers != null) {
                String note = correct ? "Correct." : "The answer is: " + q.choices().get(q.answer()) + ".";
                items.append("<p class=\"feedback ").append(correct ? "right" : "wrong").append("\">")
                        .append(note).append(" (").append(q.source()).append(")</p>");
            }
            items.append("</fieldset>");
        }

        String summary = answers == null
                ? QUESTIONS.size() + " questions on what you have read."
                : "You answered " + score + " of " + QUESTIONS.size() + " correctly.";

        String content = """
<div class="wrap narrow">
  <section class="page-head">
    <h1>Quiz</h1>
    <p class="lead" role="status">%s</p>
  </section>
  <form class="quiz" method="post" action="/quiz">
    %s
    <div class="actions"><button type="submit">Check answers</button><a class="text-link" href="/quiz">Start over</a></div>
  </form>
  <p class="next"><a href="/sources">Next: Sources</a></p>
</div>
""".formatted(summary, items);

        return Layout.page("Quiz", "/quiz", content, user);
    }
}
