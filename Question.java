// ============================================================
// ANDROID QUIZ APP - JAVA CODE
// All files labeled clearly. Place each in the correct path.
// ============================================================


// ============================================================
// FILE 1: MainActivity.java  (Login Screen)
// Path: app/src/main/java/com/quiz/app/MainActivity.java
// ============================================================
package com.quiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin, btnRegister;
    TextView tvMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin   = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvMessage  = findViewById(R.id.tvMessage);

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            if (user.isEmpty() || pass.isEmpty()) {
                tvMessage.setText("Please fill all fields.");
                return;
            }
            // For local-only demo, skip API call and go directly to quiz
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("username", user);
            startActivity(intent);
        });

        btnRegister.setOnClickListener(v -> {
            tvMessage.setText("Registered! You can now login.");
        });
    }
}


// ============================================================
// FILE 2: QuizActivity.java  (Quiz Screen)
// Path: app/src/main/java/com/quiz/app/QuizActivity.java
// ============================================================
package com.quiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    TextView tvQuestion, tvTimer, tvScore, tvProgress;
    RadioGroup radioGroup;
    RadioButton rb1, rb2, rb3, rb4;
    Button btnNext;
    ProgressBar progressBar;

    List<Question> questions = new ArrayList<>();
    int currentQ = 0, score = 0;
    CountDownTimer countDownTimer;
    String username = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        username    = getIntent().getStringExtra("username");
        tvQuestion  = findViewById(R.id.tvQuestion);
        tvTimer     = findViewById(R.id.tvTimer);
        tvScore     = findViewById(R.id.tvScore);
        tvProgress  = findViewById(R.id.tvProgress);
        radioGroup  = findViewById(R.id.radioGroup);
        rb1 = findViewById(R.id.rb1);
        rb2 = findViewById(R.id.rb2);
        rb3 = findViewById(R.id.rb3);
        rb4 = findViewById(R.id.rb4);
        btnNext     = findViewById(R.id.btnNext);
        progressBar = findViewById(R.id.progressBar);

        loadQuestions();
        showQuestion();

        btnNext.setOnClickListener(v -> handleNext());
    }

    void loadQuestions() {
        questions.add(new Question("What does OOP stand for?",
            new String[]{"Object Oriented Programming","Open Object Protocol","Ordered Object Processing","None"}, 0));
        questions.add(new Question("Which keyword inherits a class in Java?",
            new String[]{"implements","extends","inherits","super"}, 1));
        questions.add(new Question("What is the size of int in Java?",
            new String[]{"2 bytes","4 bytes","8 bytes","Depends on OS"}, 1));
        questions.add(new Question("Which collection allows duplicate elements?",
            new String[]{"Set","Map","List","None of the above"}, 2));
        questions.add(new Question("What does JVM stand for?",
            new String[]{"Java Virtual Machine","Java Variable Method","Java Verified Module","None"}, 0));
    }

    void showQuestion() {
        if (currentQ >= questions.size()) { showResult(); return; }
        Question q = questions.get(currentQ);
        tvQuestion.setText(q.question);
        rb1.setText(q.options[0]);
        rb2.setText(q.options[1]);
        rb3.setText(q.options[2]);
        rb4.setText(q.options[3]);
        radioGroup.clearCheck();
        tvProgress.setText("Question " + (currentQ + 1) + " / " + questions.size());
        progressBar.setMax(questions.size());
        progressBar.setProgress(currentQ);
        tvScore.setText("Score: " + score);
        startTimer();
    }

    void startTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        countDownTimer = new CountDownTimer(15000, 1000) {
            public void onTick(long ms) {
                tvTimer.setText("⏱ " + (ms / 1000) + "s");
            }
            public void onFinish() {
                tvTimer.setText("⏱ 0s");
                handleNext();
            }
        }.start();
    }

    void handleNext() {
        if (countDownTimer != null) countDownTimer.cancel();
        int selectedId = radioGroup.getCheckedRadioButtonId();
        int selected = -1;
        if (selectedId == R.id.rb1) selected = 0;
        else if (selectedId == R.id.rb2) selected = 1;
        else if (selectedId == R.id.rb3) selected = 2;
        else if (selectedId == R.id.rb4) selected = 3;

        if (selected == questions.get(currentQ).answer) score++;
        currentQ++;
        showQuestion();
    }

    void showResult() {
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questions.size());
        intent.putExtra("username", username);
        startActivity(intent);
        finish();
    }
}


// ============================================================
// FILE 3: ResultActivity.java  (Result Screen)
// Path: app/src/main/java/com/quiz/app/ResultActivity.java
// ============================================================
package com.quiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    TextView tvResult, tvUsername;
    Button btnPlayAgain, btnLeaderboard, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        int score     = getIntent().getIntExtra("score", 0);
        int total     = getIntent().getIntExtra("total", 5);
        String user   = getIntent().getStringExtra("username");

        tvResult   = findViewById(R.id.tvResult);
        tvUsername = findViewById(R.id.tvUsername);
        btnPlayAgain    = findViewById(R.id.btnPlayAgain);
        btnLeaderboard  = findViewById(R.id.btnLeaderboard);
        btnLogout       = findViewById(R.id.btnLogout);

        tvResult.setText(score + " / " + total);
        tvUsername.setText("Player: " + user);

        btnPlayAgain.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("username", user);
            startActivity(intent);
            finish();
        });

        btnLeaderboard.setOnClickListener(v -> {
            startActivity(new Intent(this, LeaderboardActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });
    }
}


// ============================================================
// FILE 4: LeaderboardActivity.java
// Path: app/src/main/java/com/quiz/app/LeaderboardActivity.java
// ============================================================
package com.quiz.app;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class LeaderboardActivity extends AppCompatActivity {

    ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        listView = findViewById(R.id.listView);

        // Static placeholder data (replace with API call using Retrofit for real backend)
        List<String> entries = new ArrayList<>();
        entries.add("1.  Player1       —  5 / 5");
        entries.add("2.  Player2       —  4 / 5");
        entries.add("3.  Player3       —  3 / 5");
        entries.add("4.  Player4       —  2 / 5");
        entries.add("5.  Player5       —  1 / 5");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_list_item_1, entries);
        listView.setAdapter(adapter);
    }
}


// ============================================================
// FILE 5: Question.java  (Model)
// Path: app/src/main/java/com/quiz/app/Question.java
// ============================================================
package com.quiz.app;

public class Question {
    String question;
    String[] options;
    int answer;

    public Question(String question, String[] options, int answer) {
        this.question = question;
        this.options  = options;
        this.answer   = answer;
    }
}


// ============================================================
// FILE 6: activity_main.xml  (Login Layout)
// Path: app/src/main/res/layout/activity_main.xml
// ============================================================
/*
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:padding="28dp"
    android:gravity="center" android:background="#1a1a2e">

    <TextView android:text="Online Quiz System"
        android:textSize="24sp" android:textColor="#5b9ef9"
        android:textStyle="bold" android:layout_marginBottom="6dp"
        android:layout_width="wrap_content" android:layout_height="wrap_content"/>

    <TextView android:text="Login to continue"
        android:textSize="14sp" android:textColor="#888888"
        android:layout_marginBottom="24dp"
        android:layout_width="wrap_content" android:layout_height="wrap_content"/>

    <EditText android:id="@+id/etUsername"
        android:hint="Username" android:textColorHint="#888"
        android:textColor="#ffffff" android:background="#0f3460"
        android:padding="14dp" android:layout_marginBottom="12dp"
        android:layout_width="match_parent" android:layout_height="wrap_content"/>

    <EditText android:id="@+id/etPassword"
        android:hint="Password" android:textColorHint="#888"
        android:textColor="#ffffff" android:background="#0f3460"
        android:inputType="textPassword" android:padding="14dp"
        android:layout_marginBottom="18dp"
        android:layout_width="match_parent" android:layout_height="wrap_content"/>

    <Button android:id="@+id/btnLogin" android:text="Login"
        android:backgroundTint="#4a7cff"
        android:layout_marginBottom="10dp"
        android:layout_width="match_parent" android:layout_height="wrap_content"/>

    <Button android:id="@+id/btnRegister" android:text="Register"
        android:backgroundTint="#2e4a7a"
        android:layout_width="match_parent" android:layout_height="wrap_content"/>

    <TextView android:id="@+id/tvMessage"
        android:textColor="#80ff9a" android:layout_marginTop="12dp"
        android:layout_width="wrap_content" android:layout_height="wrap_content"/>
</LinearLayout>
*/


// ============================================================
// FILE 7: activity_quiz.xml  (Quiz Layout)
// Path: app/src/main/res/layout/activity_quiz.xml
// ============================================================
/*
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:padding="22dp"
    android:background="#1a1a2e">

    <LinearLayout android:layout_width="match_parent"
        android:layout_height="wrap_content" android:orientation="horizontal">
        <TextView android:id="@+id/tvProgress"
            android:textColor="#aac4ff" android:textSize="13sp"
            android:layout_weight="1" android:layout_width="0dp"
            android:layout_height="wrap_content"/>
        <TextView android:id="@+id/tvTimer"
            android:textColor="#64dc96" android:textSize="15sp"
            android:textStyle="bold"
            android:layout_width="wrap_content" android:layout_height="wrap_content"/>
    </LinearLayout>

    <ProgressBar android:id="@+id/progressBar"
        style="?android:attr/progressBarStyleHorizontal"
        android:layout_width="match_parent" android:layout_height="8dp"
        android:layout_marginTop="8dp" android:layout_marginBottom="16dp"
        android:progressTint="#5b9ef9"/>

    <TextView android:id="@+id/tvQuestion"
        android:textColor="#ffffff" android:textSize="18sp"
        android:textStyle="bold" android:layout_marginBottom="20dp"
        android:layout_width="match_parent" android:layout_height="wrap_content"/>

    <RadioGroup android:id="@+id/radioGroup"
        android:layout_width="match_parent" android:layout_height="wrap_content"
        android:orientation="vertical">
        <RadioButton android:id="@+id/rb1" android:textColor="#fff"
            android:layout_width="match_parent" android:layout_height="wrap_content"
            android:padding="12dp" android:layout_marginBottom="8dp" android:background="#0f3460"/>
        <RadioButton android:id="@+id/rb2" android:textColor="#fff"
            android:layout_width="match_parent" android:layout_height="wrap_content"
            android:padding="12dp" android:layout_marginBottom="8dp" android:background="#0f3460"/>
        <RadioButton android:id="@+id/rb3" android:textColor="#fff"
            android:layout_width="match_parent" android:layout_height="wrap_content"
            android:padding="12dp" android:layout_marginBottom="8dp" android:background="#0f3460"/>
        <RadioButton android:id="@+id/rb4" android:textColor="#fff"
            android:layout_width="match_parent" android:layout_height="wrap_content"
            android:padding="12dp" android:layout_marginBottom="16dp" android:background="#0f3460"/>
    </RadioGroup>

    <LinearLayout android:layout_width="match_parent"
        android:layout_height="wrap_content" android:orientation="horizontal">
        <TextView android:id="@+id/tvScore"
            android:textColor="#ffd252" android:textSize="14sp" android:textStyle="bold"
            android:layout_weight="1" android:layout_width="0dp"
            android:layout_height="wrap_content"/>
        <Button android:id="@+id/btnNext" android:text="Next →"
            android:backgroundTint="#4a7cff"
            android:layout_width="wrap_content" android:layout_height="wrap_content"/>
    </LinearLayout>
</LinearLayout>
*/


// ============================================================
// FILE 8: activity_result.xml  (Result Layout)
// Path: app/src/main/res/layout/activity_result.xml
// ============================================================
/*
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:gravity="center"
    android:padding="28dp" android:background="#1a1a2e">

    <TextView android:text="Quiz Complete! 🎉"
        android:textSize="22sp" android:textColor="#aac4ff"
        android:textStyle="bold" android:layout_marginBottom="10dp"
        android:layout_width="wrap_content" android:layout_height="wrap_content"/>

    <TextView android:id="@+id/tvResult"
        android:textSize="52sp" android:textColor="#5b9ef9"
        android:textStyle="bold" android:layout_marginBottom="6dp"
        android:layout_width="wrap_content" android:layout_height="wrap_content"/>

    <TextView android:id="@+id/tvUsername"
        android:textSize="15sp" android:textColor="#888888"
        android:layout_marginBottom="30dp"
        android:layout_width="wrap_content" android:layout_height="wrap_content"/>

    <Button android:id="@+id/btnPlayAgain" android:text="Play Again"
        android:backgroundTint="#4a7cff" android:layout_marginBottom="10dp"
        android:layout_width="match_parent" android:layout_height="wrap_content"/>

    <Button android:id="@+id/btnLeaderboard" android:text="Leaderboard"
        android:backgroundTint="#2e4a7a" android:layout_marginBottom="10dp"
        android:layout_width="match_parent" android:layout_height="wrap_content"/>

    <Button android:id="@+id/btnLogout" android:text="Logout"
        android:backgroundTint="#c0392b"
        android:layout_width="match_parent" android:layout_height="wrap_content"/>
</LinearLayout>
*/


// ============================================================
// FILE 9: activity_leaderboard.xml  (Leaderboard Layout)
// Path: app/src/main/res/layout/activity_leaderboard.xml
// ============================================================
/*
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:padding="22dp"
    android:background="#1a1a2e">

    <TextView android:text="🏆 Leaderboard"
        android:textSize="22sp" android:textColor="#5b9ef9"
        android:textStyle="bold" android:layout_marginBottom="6dp"
        android:layout_width="wrap_content" android:layout_height="wrap_content"/>

    <TextView android:text="Top Players"
        android:textSize="13sp" android:textColor="#888888"
        android:layout_marginBottom="16dp"
        android:layout_width="wrap_content" android:layout_height="wrap_content"/>

    <ListView android:id="@+id/listView"
        android:layout_width="match_parent" android:layout_height="match_parent"
        android:dividerHeight="1dp" android:divider="#2e4a7a"/>
</LinearLayout>
*/


// ============================================================
// FILE 10: AndroidManifest.xml  (Add inside <application>)
// Path: app/src/main/AndroidManifest.xml
// ============================================================
/*
<uses-permission android:name="android.permission.INTERNET"/>

<application ...>
    <activity android:name=".MainActivity" android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN"/>
            <category android:name="android.intent.category.LAUNCHER"/>
        </intent-filter>
    </activity>
    <activity android:name=".QuizActivity"/>
    <activity android:name=".ResultActivity"/>
    <activity android:name=".LeaderboardActivity"/>
</application>
*/