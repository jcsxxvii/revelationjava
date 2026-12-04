package site;

// Sign in with an emailed code.
final class LoginPage {
    static String login() {
        String content = """
<div class="wrap narrow">
  <section class="page-head">
    <h1>Sign in</h1>
    <p class="lead">Enter your email and we will send a six digit code. No password needed.</p>
  </section>
  <section class="form-card">
    <form method="post" action="/login">
      <label for="email">Email address</label>
      <input id="email" name="email" type="email" required maxlength="254" autocomplete="email" autofocus>
      <button type="submit">Send code</button>
      <p class="privacy">Your email is used only for sign-in codes and the newsletter, if you subscribe.</p>
    </form>
  </section>
</div>
""";
        return Layout.page("Sign in", "/login", content, null);
    }

    static String verify(String email) {
        String content = """
<div class="wrap narrow">
  <section class="page-head">
    <h1>Enter your code</h1>
    <p class="lead">We sent a code to %s.</p>
  </section>
  <section class="form-card">
    <form method="post" action="/verify">
      <label for="code">Six digit code</label>
      <input id="code" class="code-input" name="code" type="text" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" required autocomplete="one-time-code" autofocus>
      <button type="submit">Verify and sign in</button>
      <p class="privacy">The code expires in 10 minutes. After 5 wrong tries you need a new one.</p>
    </form>
    <div class="alt">
      <form method="post" action="/resend"><button class="remove" type="submit">Send a new code</button></form>
      <a class="text-link" href="/login">Use a different email</a>
    </div>
  </section>
</div>
""".formatted(Layout.escape(mask(email)));
        return Layout.page("Enter your code", "/login", content, null);
    }

    // j***@example.com
    private static String mask(String email) {
        int at = email.indexOf('@');
        return at <= 1 ? email : email.charAt(0) + "***" + email.substring(at);
    }
}
