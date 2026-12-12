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
 card("AI-чат","Общайся с помощником",()->chat());
 card("Шаблоны","Готовые творческие сценарии",()->studio("Шаблоны"));
 card("Профиль","История и кредиты — в разработке",()->studio("Профиль"));}
 private void studio(String name){base();Button back=new Button(this);back.setText("Назад");back.setOnClickListener(v->home());root.addView(back);root.addView(text(name,30));EditText input=new EditText(this);input.setHint("Опиши свою идею");input.setTextColor(Color.WHITE);input.setHintTextColor(0xffaaa4bb);input.setMinLines(3);root.addView(input);TextView status=text("Демонстрационная версия. AI-сервер ещё не подключён.",16);root.addView(status);Button generate=new Button(this);generate.setText("Генерация пока недоступна");generate.setEnabled(false);root.addView(generate);}
 private String savedAccess = "";
 private void chat(){
  base();
  Button back=new Button(this);back.setText("Назад");back.setOnClickListener(v->home());root.addView(back);
  root.addView(text("AI-чат",30));
  EditText token=new EditText(this);token.setHint("Токен доступа ZEUS");token.setTextColor(Color.WHITE);token.setHintTextColor(0xffaaa4bb);token.setInputType(129);root.addView(token); token.setText(savedAccess); token.setVisibility(savedAccess.isEmpty()?View.VISIBLE:View.GONE);
  Button reset=new Button(this);reset.setText("Сменить пароль доступа");root.addView(reset);reset.setOnClickListener(v->{savedAccess="";getPreferences(MODE_PRIVATE).edit().remove("access").apply();token.setText("");token.setVisibility(View.VISIBLE);});
  EditText input=new EditText(this);input.setHint("Напиши сообщение");input.setTextColor(Color.WHITE);input.setHintTextColor(0xffaaa4bb);input.setMinLines(2);root.addView(input);
  Button send=new Button(this);send.setText("Отправить");root.addView(send);
  TextView status=text("",16);root.addView(status);
  LinearLayout history=new LinearLayout(this);history.setOrientation(1);root.addView(history);
  send.setOnClickListener(v->{
   String message=input.getText().toString().trim(), access=token.getText().toString().trim();
   if(message.isEmpty()||access.isEmpty()){status.setText("Введите токен и сообщение.");return;}
   if(message.length()>8000){status.setText("Сообщение слишком длинное.");return;}
   send.setEnabled(false);status.setText("ZEUS AI думает…");history.addView(text("Вы: "+message,17));input.setText("");
   new Thread(()->{
    String answer; java.net.HttpURLConnection c=null;
    try{
     c=(java.net.HttpURLConnection)new java.net.URL("https://zeus-ai-api-svz8.onrender.com/api/chat").openConnection();
     c.setRequestMethod("POST");c.setInstanceFollowRedirects(false);c.setConnectTimeout(90000);c.setReadTimeout(150000);c.setDoOutput(true);
     c.setRequestProperty("Authorization","Bearer "+access);c.setRequestProperty("Content-Type","application/json; charset=utf-8");
     byte[] body=new org.json.JSONObject().put("message",message).toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
     try(java.io.OutputStream out=c.getOutputStream()){out.write(body);}
     int result=c.getResponseCode();
     if(result!=200){answer=result==401?"Неверный токен доступа.":"Ошибка сервера: "+result;}
     else{
      java.io.ByteArrayOutputStream buffer=new java.io.ByteArrayOutputStream();
      try(java.io.InputStream in=c.getInputStream()){byte[] bytes=new byte[4096];int n;while((n=in.read(bytes))!=-1){buffer.write(bytes,0,n);}}
      answer=new org.json.JSONObject(buffer.toString("UTF-8")).optString("reply","");if(answer.trim().isEmpty())answer="Сервер вернул пустой ответ.";
     }
    }catch(Exception e){answer="Не удалось подключиться. Проверьте интернет и повторите.";}finally{if(c!=null)c.disconnect();}
    final String reply=answer;runOnUiThread(()->{if(reply.equals("Неверный токен доступа.")){savedAccess="";getPreferences(MODE_PRIVATE).edit().remove("access").apply();token.setVisibility(View.VISIBLE);}else if(!reply.startsWith("Ошибка сервера")&&!reply.startsWith("Не удалось")&&!reply.startsWith("Сервер вернул")){savedAccess=access;getPreferences(MODE_PRIVATE).edit().putString("access",access).apply();token.setVisibility(View.GONE); }history.addView(text("ZEUS AI: "+reply,17));status.setText("");send.setEnabled(true);});
   }).start();
  });
 }
 @Override public void onCreate(Bundle state){super.onCreate(state);savedAccess=getPreferences(MODE_PRIVATE).getString("access","");home();}
}
