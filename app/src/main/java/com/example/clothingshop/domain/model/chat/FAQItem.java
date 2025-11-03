package com.example.clothingshop.domain.model.chat;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "faq")
public class FAQItem {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String question;
    private String answer;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public FAQItem() {
    }

    public FAQItem(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
} 