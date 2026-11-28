package com.example.myapplication2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tv_clock;
    private Button btn_start;

    private Boolean flag = false;

    // 建立 BroadcastReceiver 物件
    private BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // 解析 Intent 取得秒數資
            Bundle b = intent.getExtras();
            tv_clock.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d",
                    b.getInt("H"), b.getInt("M"), b.getInt("S")));
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tv_clock = findViewById(R.id.tv_clock);
        btn_start = findViewById(R.id.btn_start);

        // 註冊 Receiver（Android 13+ 必須指定 RECEIVER_NOT_EXPORTED）
        IntentFilter filter = new IntentFilter("MyMessage");
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(receiver, filter);
        }

        // 取得 Service 狀態
        flag = MyService.flag;

        if (flag)
            btn_start.setText("暫停");
        else
            btn_start.setText("開始");

        btn_start.setOnClickListener(v -> {
            flag = !flag;

            if (flag) {
                btn_start.setText("暫停");
                Toast.makeText(this, "計時開始", Toast.LENGTH_SHORT).show();
            } else {
                btn_start.setText("開始");
                Toast.makeText(this, "計時暫停", Toast.LENGTH_SHORT).show();
            }

            // 啟動 Service
            startService(new Intent(this, MyService.class).putExtra("flag", flag));
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(receiver); // 記得要在 onDestroy 註銷廣播
    }
}