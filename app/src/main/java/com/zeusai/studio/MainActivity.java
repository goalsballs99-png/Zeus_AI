package com.zeusai.studio;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.view.View;
public class MainActivity extends Activity {
 private LinearLayout root;
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);return t;}
 private void card(String title,String desc,Runnable action){
  LinearLayout b=new LinearLayout(this);b.setOrientation(1);b.setPadding(dp(20),dp(18),dp(20),dp(18));
  GradientDrawable bg=new GradientDrawable();bg.setColor(0xff242035);bg.setCornerRadius(dp(18));b.setBackground(bg);
  TextView h=text(title,22);h.setTypeface(null,Typeface.BOLD);b.addView(h);TextView d=text(desc,15);d.setTextColor(0xffc5bddd);b.addView(d);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);root.addView(b,p);b.setOnClickListener(v->action.run());b.setFocusable(true);
 }
 private void base(){ScrollView sc=new ScrollView(this);sc.setFillViewport(true);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(48),dp(20),dp(24));root.setBackgroundColor(0xff100e19);sc.addView(root);setContentView(sc);}
 private void home(){base();TextView h=text("ZEUS AI",36);h.setTypeface(null,Typeface.BOLD);root.addView(h);TextView sub=text("Твоя студия искусственного интеллекта",17);sub.setPadding(0,0,0,dp(24));root.addView(sub);
 card("Изображения","Создавай фотографии и иллюстрации",()->studio("Изображения"));
 card("Видео","Оживляй идеи и фотографии",()->studio("Видео"));
 card("Музыка","Создавай аудио и музыку",()->studio("Музыка"));
 card("AI-чат","Общайся с помощником",()->studio("AI-чат"));
 card("Шаблоны","Готовые творческие сценарии",()->studio("Шаблоны"));
 card("Профиль","История и кредиты — в разработке",()->studio("Профиль"));}
 private void studio(String name){base();Button back=new Button(this);back.setText("Назад");back.setOnClickListener(v->home());root.addView(back);root.addView(text(name,30));EditText input=new EditText(this);input.setHint("Опиши свою идею");input.setTextColor(Color.WHITE);input.setHintTextColor(0xffaaa4bb);input.setMinLines(3);root.addView(input);TextView status=text("Демонстрационная версия. AI-сервер ещё не подключён.",16);root.addView(status);Button generate=new Button(this);generate.setText("Генерация пока недоступна");generate.setEnabled(false);root.addView(generate);}
 @Override public void onCreate(Bundle state){super.onCreate(state);home();}
}
