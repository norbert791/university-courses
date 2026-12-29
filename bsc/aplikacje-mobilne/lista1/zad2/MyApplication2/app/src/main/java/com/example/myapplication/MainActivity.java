package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import java.util.Random;

public class MainActivity extends AppCompatActivity {
  private final int upperBound = 101;

  private int score = 0;
  private TextView promptView = null;
  private TextView scoreView = null;
  private EditText numberEditView = null;
  private final Random random = new Random();

  private int expectedAnswer = random.nextInt(upperBound);

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);
    promptView = findViewById(R.id.currentPrompt);
    scoreView = findViewById(R.id.scoreCounter);
    numberEditView = findViewById(R.id.editTextNumber);
  }

  public void guessButtonHandler(View view) {

    if (numberEditView.getText().toString().isEmpty()) {return;}

    String userGuessStr = numberEditView.getText().toString();
    int userGuess = Integer.parseInt(userGuessStr);

    score++;
    scoreView.setText(String.valueOf(score));

    if (userGuess > expectedAnswer) {
      promptView.setText(getString(R.string.toLargePrompt));
    } else if (userGuess < expectedAnswer) {
      promptView.setText(getString(R.string.toSmallPrompt));
    } else {
      onSuccess();
    }
  }

  private void onSuccess() {
    expectedAnswer = random.nextInt();
    promptView.setText(getString(R.string.userWinsText, score));
    score = 0;
    scoreView.setText(String.valueOf(score));
  }
}