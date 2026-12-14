package com.termux.app;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import com.termux.R;
import com.termux.shared.termux.TermuxConstants;
import java.io.*;
import java.util.Properties;

final class PremiumUi {
    private static final String[][] THEMES = {
        {"Neon Red", "#100608", "#ff3434"},
        {"Cyber Blue", "#071321", "#00d9ff"},
        {"Matrix", "#020c04", "#35ff68"},
        {"Royal Purple", "#150b25", "#bd83ff"},
        {"AMOLED", "#000000", "#eeeeee"},
        {"Gold", "#171208", "#ffc65b"},
        {"Ocean", "#081c29", "#79cfff"},
        {"Nord", "#2e3440", "#eceff4"},
        {"Dracula", "#282a36", "#f8f8f2"},
        {"Solar Dark", "#002b36", "#93a1a1"},
        {"Solar Light", "#fdf6e3", "#586e75"},
        {"Forest", "#102015", "#a8e6a3"},
        {"Rose", "#28121d", "#ffb5ce"},
        {"Ice", "#101e2a", "#c7f4ff"},
        {"Amber", "#201600", "#ffbf00"},
        {"Slate", "#202832", "#d6e2ef"},
        {"Lavender", "#211a30", "#e0c6ff"},
        {"Mint", "#09251e", "#9affd7"},
        {"Copper", "#24150e", "#f1a575"},
        {"Cherry", "#290911", "#ff8299"},
        {"Paper", "#f5f1e8", "#252525"},
        {"Mono", "#161616", "#d0d0d0"},
        {"Deep Sea", "#001b22", "#59e1dc"},
        {"Sunset", "#30151c", "#ffad77"},
        {"Lime", "#182000", "#c9ff52"},
        {"Indigo", "#151536", "#aabaff"},
        {"Sand", "#efe2c6", "#493721"},
        {"Graphite", "#222222", "#b9c5d0"},
        {"Electric", "#10102a", "#8f8aff"},
        {"Snow", "#ffffff", "#222222"}
    };
    private static int dp(TermuxActivity a,int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    private static TextView label(TermuxActivity a,String text,int size){
        TextView v=new TextView(a); v.setText(text); v.setTextSize(size); v.setTextColor(Color.WHITE);
        v.setTypeface(Typeface.DEFAULT,Typeface.BOLD); v.setPadding(dp(a,12),dp(a,8),dp(a,12),dp(a,8)); return v;
    }
    static void install(TermuxActivity a, boolean splash){
        LinearLayout root=a.findViewById(R.id.activity_termux_root_view);
        LinearLayout bar=new LinearLayout(a); bar.setGravity(Gravity.CENTER_VERTICAL); bar.setBackgroundColor(0xff180b10);
        TextView menu=label(a,"☰",22); menu.setContentDescription("Open sessions"); menu.setOnClickListener(v->a.getDrawer().openDrawer(Gravity.LEFT)); bar.addView(menu);
        TextView title=label(a,"MRAPRGUILD",15); bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView setup=label(a,"Setup",14); setup.setContentDescription("MRAPRGUILD full setup"); setup.setOnClickListener(v->SetupAddon.show(a)); bar.addView(setup);
        TextView themes=label(a,"Themes",14); themes.setOnClickListener(v->choose(a)); bar.addView(themes);
        root.addView(bar,0,new LinearLayout.LayoutParams(-1,dp(a,52)));
        a.getWindow().setStatusBarColor(0xff100608); a.getWindow().setNavigationBarColor(0xff100608);
        android.content.BroadcastReceiver battery = new android.content.BroadcastReceiver() {
            @Override public void onReceive(android.content.Context context, android.content.Intent intent) {
                int level=intent.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL,-1);
                int scale=intent.getIntExtra(android.os.BatteryManager.EXTRA_SCALE,-1);
                int status=intent.getIntExtra(android.os.BatteryManager.EXTRA_STATUS,0);
                int temp=intent.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE,Integer.MIN_VALUE);
                if(level<0 || scale<=0) return;
                String state=status==2?"Charging":status==5?"Full":status==3?"Discharging":status==4?"Not charging":"Unknown";
                File home=new File(a.getFilesDir(),"home");
                if(!home.isDirectory()) return;
                android.util.AtomicFile file=new android.util.AtomicFile(new File(home,".mraprguild-battery"));
                FileOutputStream out=null;
                try {
                    out=file.startWrite();
                    String value=(100L*level/scale)+"% "+state+(temp==Integer.MIN_VALUE?"":String.format(java.util.Locale.US," • %.1f°C",temp/10.0))+"\n";
                    out.write(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    file.finishWrite(out);
                } catch(IOException e){if(out!=null)file.failWrite(out);}
            }
        };
        android.content.IntentFilter filter=new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED);
        a.registerReceiver(battery,filter);
        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(View v){}
            public void onViewDetachedFromWindow(View v){try{a.unregisterReceiver(battery);}catch(IllegalArgumentException ignored){}}
        });
        if(splash) splash(a);
    }
    private static void splash(TermuxActivity a){
        FrameLayout parent=a.findViewById(android.R.id.content);
        LinearLayout overlay=new LinearLayout(a); overlay.setOrientation(LinearLayout.VERTICAL); overlay.setGravity(Gravity.CENTER);
        overlay.setBackgroundColor(0xff100608); overlay.setClickable(true);
        ImageView logo=new ImageView(a); logo.setImageResource(R.drawable.mraprguild_launcher);
        overlay.addView(logo,new LinearLayout.LayoutParams(dp(a,120),dp(a,120)));
        overlay.addView(label(a,"MRAPRGUILD TERMINAL PRO",20));
        parent.addView(overlay,new FrameLayout.LayoutParams(-1,-1));
        logo.setScaleX(.7f); logo.setScaleY(.7f); logo.animate().scaleX(1f).scaleY(1f).setDuration(450).start();
        overlay.postDelayed(()->overlay.animate().alpha(0f).setDuration(250).withEndAction(()->parent.removeView(overlay)).start(),750);
    }
    static void choose(TermuxActivity a){
        ListView list=new ListView(a);
        list.setAdapter(new BaseAdapter(){
            public int getCount(){return THEMES.length;}
            public Object getItem(int i){return THEMES[i];}
            public long getItemId(int i){return i;}
            public View getView(int i,View old,ViewGroup parent){
                TextView row=label(a,THEMES[i][0]+"   >_  Terminal",16);
                row.setTextColor(Color.parseColor(THEMES[i][2]));
                GradientDrawable bg=new GradientDrawable(); bg.setColor(Color.parseColor(THEMES[i][1])); bg.setCornerRadius(dp(a,8));
                row.setBackground(bg); row.setMinHeight(dp(a,56)); return row;
            }
        });
        AlertDialog dialog=new AlertDialog.Builder(a).setTitle("Terminal themes · 30").setView(list).setNegativeButton("Close",null).create();
        list.setOnItemClickListener((p,v,i,id)->{if(apply(a,i))dialog.dismiss();}); dialog.show();
    }
    private static boolean apply(TermuxActivity a,int i){
        try {
            File file=TermuxConstants.TERMUX_COLOR_PROPERTIES_FILE;
            File dir=file.getParentFile();
            if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Storage not ready");
            Properties props=new Properties();
            if(file.isFile())try(InputStream in=new FileInputStream(file)){props.load(in);}
            props.setProperty("background",THEMES[i][1]); props.setProperty("foreground",THEMES[i][2]); props.setProperty("cursor",THEMES[i][2]);
            try(OutputStream out=new FileOutputStream(file)){props.store(out,"MRAPRGUILD "+THEMES[i][0]);}
            a.mTermuxTerminalSessionClient.checkForFontAndColors(); a.mTerminalView.invalidate();
            return true;
        }catch(Exception e){Toast.makeText(a,"Theme could not be saved: "+e.getMessage(),Toast.LENGTH_LONG).show();return false;}
    }
}
