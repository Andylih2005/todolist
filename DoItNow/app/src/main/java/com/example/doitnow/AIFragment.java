package com.example.doitnow;

import static androidx.core.content.ContextCompat.getSystemService;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.doitnow.Adapter.ToDoAdapter;
import com.example.doitnow.Adapter.kebiaoManager;
import com.example.doitnow.Model.ToDoModel;
import com.example.doitnow.Utils.DatabaseHandler;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AIFragment extends Fragment {
    private ToDoAdapter tasksAdapter;
    private EditText userInput;
    private Button sendButton;
    private LinearLayout chatContainer;
    private EditText startTimeEdit;
    private Calendar startCalendar;
    private FloatingActionButton fab;
    private DatabaseHandler db;
    private kebiaoManager Db;
    private ScrollView scrollView;
    List<ToDoModel> tasks;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ai, container, false);
        WebView webView = view.findViewById(R.id.webview2);
        webView.setVisibility(View.VISIBLE);
        webView.bringToFront();
        webView.clearCache(true);
        webView.clearHistory();   // 🔥 關鍵
        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        String loginUrl = "https://chat.deepseek.com/";
        webView.loadUrl(loginUrl);
        fab=view.findViewById(R.id.fab2);
        db = new DatabaseHandler(requireContext());
        db.openDatabase();
        Db=new kebiaoManager(requireContext());
        startCalendar = Calendar.getInstance();
        fab.setOnClickListener(v -> openDateTimePicker(startCalendar,startTimeEdit));
        /*userInput = view.findViewById(R.id.user_input);
        sendButton = view.findViewById(R.id.send_button);
        chatContainer = view.findViewById(R.id.chat_container);
        scrollView = view.findViewById(R.id.scrollView);

        sendButton.setOnClickListener(v -> {
            String inputText = userInput.getText().toString().trim();
            if (!inputText.isEmpty()) {
                addMessage(inputText, 0xFFE6D6F3,true); // 使用者
                addMessage("建议你选择安排在当天的15:00至16:30完成任务。", 0xFFF0F0F0,false); // AI
                userInput.setText("");
                scrollToBottom();
            }
        });*/

        return view;
    }
    private void openDateTimePicker(Calendar targetCalendar, EditText targetEditText) {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("選擇日期")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            if (targetCalendar != null) {
                targetCalendar.setTimeInMillis(selection);
                try {
                    updateTasksForDate(targetCalendar.getTime());
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }

                StringBuilder stringBuilder = new StringBuilder();
                for (ToDoModel toDoModel : tasks) {
                    stringBuilder.append(toDoModel.ToString());
                    Log.d("copy",toDoModel.ToString());
                }

                String textToCopy = stringBuilder.toString();
                Log.d("copy",textToCopy);
                ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("label", "我当天的行程是"+textToCopy+"请帮我安排这个任务要在哪个时间段完成");
                clipboard.setPrimaryClip(clip);
            }
        });

        datePicker.show(getParentFragmentManager(), "DATE_PICKER");
    }

    private String formatDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(date);
    }
    private void updateTasksForDate(Date date) throws ParseException {
        String clickedDate = formatDate(date);
        tasks = db.getTasksByDate(clickedDate);
        List<Lesson> lesson = Db.lessoninday(date);
        for (Lesson l : lesson) {
            tasks.add(l.toTodoModel());
        }
    }

    private void addMessage(String text, int backgroundColor,boolean alignRight) {
        TextView messageView = new TextView(getContext());
        messageView.setText(text);
        messageView.setTextSize(16);
        messageView.setPadding(20, 12, 20, 12);
        messageView.setBackgroundColor(backgroundColor);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 8, 0, 8);
        if (alignRight){
            params.gravity= Gravity.END;
        }else{
            params.gravity=Gravity.START;
        }
        messageView.setLayoutParams(params);

        chatContainer.addView(messageView);
    }

    private void scrollToBottom() {
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }
}
