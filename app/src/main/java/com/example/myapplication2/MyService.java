package com.example.myapplication2;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

public class MyService extends Service {

    static Boolean flag = false; // 計數器狀態
    private int h = 0, m = 0, s = 0; // 計數器數值
    private boolean threadStarted = false;

    @Override
    public IBinder onBind(Intent intent) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            flag = intent.getBooleanExtra("flag", false);
        }
        Log.d("MyService", "onStartCommand flag=" + flag);

        // Thread 只建立一次，之後用 flag 控制計時或暫停
        if (!threadStarted) {
            threadStarted = true;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    while (true) {
                        try {
                            Thread.sleep(1000); // 延遲 1 秒
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                        if (!flag) continue; // 暫停中就不計數

                        s++; // 計數器 +1
                        if (s >= 60) {
                            s = 0;
                            m++;
                            if (m >= 60) {
                                m = 0;
                                h++;
                            }
                        }

                        Intent i = new Intent("MyMessage");
                        Bundle bundle = new Bundle();
                        bundle.putInt("H", h);
                        bundle.putInt("M", m);
                        bundle.putInt("S", s);
                        i.putExtras(bundle);
                        i.setPackage(getPackageName());
                        sendBroadcast(i);
                        Log.d("MyService", "send " + h + ":" + m + ":" + s);
                    }
                }
            }).start();
        }

        return START_STICKY;
    }
}