package com.shaikhutech.callrecorder;

import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ChildChallengeQuestionActivity extends AppCompatActivity {
    private TextView typeView;
    private TextView stemView;
    private ImageView sceneView;
    private View feedbackCard;
    private TextView feedbackTitleView;
    private TextView explanationView;
    private TextView nextButton;
    private TextView progressCurrentView;
    private TextView progressSuffixView;
    private ProgressBar progressBar;
    private ImageView progressStarView;

    private LinearLayout[] optionRows;
    private TextView[] optionTexts;
    private FrameLayout[] optionChecks;

    private int currentQuestionIndex = 0;
    private boolean answeredCorrect;

    private final Question[] questions = new Question[] {
            new Question(
                    "判断题",
                    R.drawable.child_challenge_q1_scene,
                    "只要对方说自己是老师，就可以相信他。",
                    new String[] {"正确", "错误"},
                    1,
                    "陌生账号说自己是老师，也可能是骗子。一定要通过家长、班主任电话或学校官方通知确认。",
                    false
            ),
            new Question(
                    "情景题",
                    R.drawable.child_challenge_q2_scene,
                    "遇到这种很着急的催促，你应该怎么办？",
                    new String[] {
                            "越着急越要马上转账",
                            "不着急，不转账，先找家长确认",
                            "先把自己的支付密码告诉对方",
                            "让同学帮自己先垫钱"
                    },
                    1,
                    "骗子常常用“马上”“限时”“不交就取消资格”来吓人，越着急越要先停下来确认。",
                    false
            ),
            new Question(
                    "判断题",
                    R.drawable.child_challenge_q3_scene,
                    "验证码只是一个数字，告诉老师也没关系。",
                    new String[] {"正确", "错误"},
                    1,
                    "验证码就像账户钥匙，不能告诉任何人。真正的老师也不会向你索要验证码。",
                    false
            ),
            new Question(
                    "情景题",
                    R.drawable.child_challenge_q4_scene,
                    "哪条通知更可疑？",
                    new String[] {
                            "通知1更可疑",
                            "通知2更可疑",
                            "两条都一定是真的",
                            "只要有二维码就一定是真的"
                    },
                    1,
                    "要求私下转账、不要告诉别人、马上付款的通知都很可疑，要先让家长核实。",
                    false
            ),
            new Question(
                    "情景题",
                    R.drawable.child_challenge_q5_scene,
                    "班级群里有人自称老师，让你马上缴资料费，还发来收款信息，你应该怎么做？",
                    new String[] {
                            "马上把钱转过去",
                            "先告诉家长，并核实老师身份",
                            "把验证码发给对方",
                            "把消息转给同学一起缴费"
                    },
                    1,
                    "涉及收费信息时，一定要先告诉家长，并确认老师身份，不要盲目转账。",
                    true
            )
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_challenge_question);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.child_status_bar));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.child_bottom_nav_groove));
        }

        typeView = findViewById(R.id.challenge_question_type);
        stemView = findViewById(R.id.challenge_question_stem);
        sceneView = findViewById(R.id.challenge_question_scene);
        feedbackCard = findViewById(R.id.challenge_question_feedback);
        feedbackTitleView = findViewById(R.id.challenge_question_feedback_title);
        explanationView = findViewById(R.id.challenge_question_explanation);
        nextButton = findViewById(R.id.challenge_question_next);
        progressCurrentView = findViewById(R.id.challenge_question_progress_current);
        progressSuffixView = findViewById(R.id.challenge_question_progress_suffix);
        progressBar = findViewById(R.id.challenge_question_progress_bar);
        progressStarView = findViewById(R.id.challenge_question_progress_star);

        optionRows = new LinearLayout[] {
                findViewById(R.id.challenge_option_a),
                findViewById(R.id.challenge_option_b),
                findViewById(R.id.challenge_option_c),
                findViewById(R.id.challenge_option_d)
        };
        optionTexts = new TextView[] {
                findViewById(R.id.challenge_option_a_text),
                findViewById(R.id.challenge_option_b_text),
                findViewById(R.id.challenge_option_c_text),
                findViewById(R.id.challenge_option_d_text)
        };
        optionChecks = new FrameLayout[] {
                findViewById(R.id.challenge_option_a_check),
                findViewById(R.id.challenge_option_b_check),
                findViewById(R.id.challenge_option_c_check),
                findViewById(R.id.challenge_option_d_check)
        };

        View backButton = findViewById(R.id.challenge_question_back);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        bindPressFeedback(backButton);

        for (int i = 0; i < optionRows.length; i++) {
            final int optionIndex = i;
            optionRows[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectOption(optionIndex);
                }
            });
            bindPressFeedback(optionRows[i]);
        }

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goNext();
            }
        });
        bindPressFeedback(nextButton);
        renderQuestion();
    }

    private void renderQuestion() {
        Question question = questions[currentQuestionIndex];
        answeredCorrect = false;
        typeView.setText(question.type);
        sceneView.setImageResource(question.sceneRes);
        stemView.setText(question.stem);
        explanationView.setText(question.explanation);
        feedbackTitleView.setText(R.string.child_challenge_question_feedback_title);
        feedbackTitleView.setTextColor(ContextCompat.getColor(this, R.color.child_home_green_dark));
        feedbackCard.setVisibility(View.GONE);
        nextButton.setText(question.isFinal
                ? R.string.child_challenge_question_finish
                : R.string.child_challenge_question_next);
        updateQuestionProgress();

        for (int i = 0; i < optionRows.length; i++) {
            if (i < question.options.length) {
                optionRows[i].setVisibility(View.VISIBLE);
                optionTexts[i].setText(question.options[i]);
                resetOption(i);
            } else {
                optionRows[i].setVisibility(View.GONE);
            }
        }
    }

    private void updateQuestionProgress() {
        final int currentNumber = currentQuestionIndex + 1;
        final int total = questions.length;
        progressCurrentView.setText(String.valueOf(currentNumber));
        progressSuffixView.setText(" / " + total + " 题");
        progressBar.setMax(total);
        progressBar.setProgress(currentNumber);
        progressBar.post(new Runnable() {
            @Override
            public void run() {
                int availableWidth = progressBar.getWidth() - progressStarView.getWidth();
                float ratio = total <= 1 ? 1f : (currentNumber - 1f) / (total - 1f);
                progressStarView.setTranslationX(Math.max(0, availableWidth) * ratio);
            }
        });
    }

    private void selectOption(int selectedIndex) {
        Question question = questions[currentQuestionIndex];
        answeredCorrect = selectedIndex == question.correctIndex;
        for (int i = 0; i < optionRows.length; i++) {
            resetOption(i);
        }
        if (answeredCorrect) {
            optionRows[selectedIndex].setBackgroundResource(R.drawable.bg_child_question_option_correct);
            optionTexts[selectedIndex].setTextColor(ContextCompat.getColor(this, R.color.child_home_green_dark));
            optionChecks[selectedIndex].setVisibility(View.VISIBLE);
            feedbackTitleView.setText(R.string.child_challenge_question_feedback_title);
            feedbackTitleView.setTextColor(ContextCompat.getColor(this, R.color.child_home_green_dark));
            explanationView.setText(question.explanation);
        } else {
            optionRows[selectedIndex].setBackgroundResource(R.drawable.bg_child_question_option_wrong);
            optionTexts[selectedIndex].setTextColor(ContextCompat.getColor(this, R.color.danger));
            feedbackTitleView.setText(R.string.child_challenge_question_feedback_retry_title);
            feedbackTitleView.setTextColor(ContextCompat.getColor(this, R.color.danger));
            explanationView.setText(R.string.child_challenge_question_feedback_retry_body);
        }
        feedbackCard.setVisibility(View.VISIBLE);
    }

    private void resetOption(int index) {
        optionRows[index].setBackgroundResource(R.drawable.bg_child_question_option);
        optionTexts[index].setTextColor(ContextCompat.getColor(this, R.color.child_home_text_primary));
        optionChecks[index].setVisibility(View.GONE);
    }

    private void goNext() {
        if (!answeredCorrect) {
            Toast.makeText(this, R.string.child_challenge_question_pick_answer, Toast.LENGTH_SHORT).show();
            return;
        }
        if (questions[currentQuestionIndex].isFinal) {
            finish();
            return;
        }
        currentQuestionIndex++;
        renderQuestion();
    }

    private void bindPressFeedback(final View view) {
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(0.98f).scaleY(0.98f).alpha(0.9f).setDuration(80).start();
                } else if (event.getAction() == MotionEvent.ACTION_UP
                        || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(110).start();
                }
                return false;
            }
        });
    }

    private static class Question {
        final String type;
        final int sceneRes;
        final String stem;
        final String[] options;
        final int correctIndex;
        final String explanation;
        final boolean isFinal;

        Question(String type, int sceneRes, String stem, String[] options,
                 int correctIndex, String explanation, boolean isFinal) {
            this.type = type;
            this.sceneRes = sceneRes;
            this.stem = stem;
            this.options = options;
            this.correctIndex = correctIndex;
            this.explanation = explanation;
            this.isFinal = isFinal;
        }
    }
}
