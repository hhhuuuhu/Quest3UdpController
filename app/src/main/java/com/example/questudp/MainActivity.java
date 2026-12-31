package com.example.questudp;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private EditText ip, port;
    private TextView status;
    private SharedPreferences prefs;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("udp", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(36,36,36,36);
        root.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this); title.setText("Meta Quest 3 手柄 UDP 遥操作"); title.setTextSize(24); title.setTypeface(null, Typeface.BOLD); root.addView(title);
        TextView hint = new TextView(this); hint.setText("配置接收端地址。启动后由 OpenXR 读取左右手柄 6DoF 与按键状态。"); hint.setTextSize(15); hint.setPadding(0,18,0,24); root.addView(hint);
        root.addView(label("UDP 服务器 IP")); ip = new EditText(this); ip.setSingleLine(); ip.setInputType( android.text.InputType.TYPE_CLASS_TEXT); ip.setText(prefs.getString("ip","192.168.3.250")); root.addView(ip);
        root.addView(label("UDP 端口")); port = new EditText(this); port.setSingleLine(); port.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); port.setText(String.valueOf(prefs.getInt("port",8765))); root.addView(port);
        Button save = new Button(this); save.setText("保存配置"); root.addView(save);
        status = new TextView(this); status.setText("状态：尚未连接 / 尚未发送"); status.setPadding(0,20,0,20); root.addView(status);
        Button start = new Button(this); start.setText("启动手柄数据发送"); root.addView(start);
        TextView note = new TextView(this); note.setText("说明：当前工程包含配置界面。OpenXR 沉浸式采集入口及 Meta loader 需按随附说明接入官方 SDK 后构建。"); note.setTextSize(12); note.setPadding(0,24,0,0); root.addView(note);
        setContentView(root);
        save.setOnClickListener(v -> saveConfig());
        start.setOnClickListener(v -> { if(saveConfig()) status.setText("配置已保存。请完成 README 中的 OpenXR NativeActivity 集成后启动采集。"); });
    }
    private TextView label(String s) { TextView t=new TextView(this); t.setText(s); t.setTextSize(16); t.setPadding(0,14,0,4); return t; }
    private boolean saveConfig() {
        String host=ip.getText().toString().trim(); String ps=port.getText().toString().trim();
        String[] a=host.split("\\.");
        if(a.length!=4){ip.setError("请输入 IPv4 地址");return false;}
        try { for(String x:a){int n=Integer.parseInt(x);if(n<0||n>255)throw new Exception();} int p=Integer.parseInt(ps);if(p<1||p>65535)throw new Exception();
            prefs.edit().putString("ip",host).putInt("port",p).apply(); status.setText("已保存："+host+":"+p); return true;
        } catch(Exception e){port.setError("端口范围 1–65535，IP 每段范围 0–255");return false;}
    }
}
