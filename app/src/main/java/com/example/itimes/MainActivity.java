package com.example.itimes;


import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Button btnCheck;
    TextView tvResult, tvDate;
    String channelURL = "https://t.me/s/it_dvizh_ua";
    Spinner spinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spinner = findViewById(R.id.spinner);
        btnCheck = findViewById(R.id.btnCheck);
        tvResult = findViewById(R.id.tvResult);
        tvDate = findViewById(R.id.tvDate);

        String[] group = {"Nvidia","Amd","Intel","Java","ОЗП","процесор","відеокарта","ціни","мем","ШІ","AI","Сем Альтман"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, group);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        btnCheck.setOnClickListener(v -> {
            if (spinner.getSelectedItem() != null) {
                checkTg(spinner.getSelectedItem().toString());
            }
        });
    }

    private void checkTg(String group) {
        tvResult.setText(R.string.status_loading);
        tvDate.setText("");
        new Thread(() -> {
            try {
                Document doc = Jsoup.connect(channelURL).userAgent("Mozilla/5.0").timeout(15000).get();
                Elements posts = doc.select(".tgme_widget_message");
                String dateTime = "дату не знайдено";
                String result = getString(R.string.status_not_found);

                if (!posts.isEmpty()) {
                    String query = group.toLowerCase(Locale.getDefault());
                    for (int i = posts.size() - 1; i >= 0; i--) {
                        Element lastPost = posts.get(i);
                        Element textElement = lastPost.selectFirst(".tgme_widget_message_text");
                        if (textElement == null) {
                            continue;
                        }
                        String postText = textElement.text();
                        if (postText.toLowerCase(Locale.getDefault()).contains(query)) {
                            result = postText;
                            Element timeElement = lastPost.selectFirst(".tgme_widget_message_date time");
                            if (timeElement != null) {
                                dateTime = timeElement.attr("datetime");
                                try {
                                    SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
                                    Date date = inputFormat.parse(dateTime);
                                    if (date != null) {
                                        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault());
                                        dateTime = outputFormat.format(date);
                                    }
                                } catch (Exception e) {
                                    // ignore parse exception and show raw datetime
                                }
                            } else {
                                dateTime = "Не вдалось отримати дату";
                            }
                            break;
                        }
                    }
                }

                String finalResult = result;
                String finalDate = dateTime;
                runOnUiThread(() -> {
                    tvResult.setText(finalResult);
                    tvDate.setText(finalDate);
                });
            } catch (Exception e) {
                runOnUiThread(() -> tvResult.setText(R.string.status_error));
            }
        }).start();
    }
}
