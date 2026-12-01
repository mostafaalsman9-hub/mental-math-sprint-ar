package com.mostafa.mathsprint;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final Random rnd = new Random();
    TextView question, info;
    EditText answer;
    Button ok, start;
    RadioGroup level;
    int answerVal, score, lvl;
    boolean running;
    CountDownTimer timer;
    SharedPreferences sp;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Mental Math Sprint", "سباق الحساب الذهني"));
        sp = getSharedPreferences("mm", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        level = new RadioGroup(this);
        level.setOrientation(RadioGroup.HORIZONTAL);
        String[] en = { "Easy", "Medium", "Hard" };
        String[] arr = { "سهل", "متوسط", "صعب" };
        for (int i = 0; i < 3; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(t(en[i], arr[i]));
            rb.setId(100 + i);
            level.addView(rb);
        }
        level.check(100);
        root.addView(level);
        info = new TextView(this);
        info.setTextSize(18);
        info.setGravity(Gravity.CENTER);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));
        question = new TextView(this);
        question.setTextSize(48);
        question.setGravity(Gravity.CENTER);
        question.setText("?");
        root.addView(question, new LinearLayout.LayoutParams(-1, 0, 1));
        answer = new EditText(this);
        answer.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        answer.setGravity(Gravity.CENTER);
        answer.setTextSize(28);
        root.addView(answer, new LinearLayout.LayoutParams(-1, -2));
        ok = new Button(this);
        ok.setText(t("Confirm", "تأكيد"));
        ok.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { submit(); } });
        root.addView(ok, new LinearLayout.LayoutParams(-1, -2));
        start = new Button(this);
        start.setText(t("Start (60 s)", "ابدأ (60 ثانية)"));
        start.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { begin(); } });
        root.addView(start, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
        showBest();
    }

    int curLevel() {
        int id = level.getCheckedRadioButtonId();
        return id >= 100 && id <= 102 ? id - 100 : 0;
    }

    void showBest() {
        info.setText(t("Best (this level): ", "أفضل نتيجة (المستوى ده): ") + sp.getInt("best" + curLevel(), 0));
    }

    void begin() {
        score = 0;
        lvl = curLevel();
        running = true;
        start.setEnabled(false);
        for (int i = 0; i < level.getChildCount(); i++) level.getChildAt(i).setEnabled(false);
        next();
        timer = new CountDownTimer(60000, 250) {
            public void onTick(long ms) { info.setText(t("Time: ", "الوقت: ") + (ms / 1000 + 1) + "   " + t("Score: ", "النقاط: ") + score); }
            public void onFinish() { end(); }
        }.start();
    }

    void next() {
        int max = lvl == 0 ? 10 : (lvl == 1 ? 50 : 100);
        int op = rnd.nextInt(3);
        int a = rnd.nextInt(max) + 1, b = rnd.nextInt(max) + 1;
        String s;
        if (op == 0) { answerVal = a + b; s = a + " + " + b; }
        else if (op == 1) { if (b > a) { int x = a; a = b; b = x; } answerVal = a - b; s = a + " - " + b; }
        else {
            int m = lvl == 0 ? 10 : (lvl == 1 ? 12 : 20);
            a = rnd.nextInt(m) + 2; b = rnd.nextInt(m) + 2;
            answerVal = a * b; s = a + " x " + b;
        }
        question.setText(s);
        answer.setText("");
    }

    void submit() {
        if (!running) return;
        String s = answer.getText().toString().trim();
        if (s.length() == 0) return;
        try {
            if (Integer.parseInt(s) == answerVal) score++;
        } catch (Exception e) { }
        next();
    }

    void end() {
        running = false;
        start.setEnabled(true);
        for (int i = 0; i < level.getChildCount(); i++) level.getChildAt(i).setEnabled(true);
        String extra = "";
        if (score > sp.getInt("best" + lvl, 0)) { sp.edit().putInt("best" + lvl, score).apply(); extra = t("  New best!", "  رقم قياسي جديد!"); }
        question.setText(String.valueOf(score));
        info.setText(t("Time is up! Correct answers: ", "خلص الوقت! الإجابات الصح: ") + score + extra);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (running && timer != null) {
            timer.cancel();
            running = false;
            start.setEnabled(true);
            for (int i = 0; i < level.getChildCount(); i++) level.getChildAt(i).setEnabled(true);
            showBest();
        }
    }
}
