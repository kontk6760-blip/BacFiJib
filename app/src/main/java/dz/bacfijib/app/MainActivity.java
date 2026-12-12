package dz.bacfijib.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {
    int navy = Color.rgb(12,48,65), blue = Color.rgb(25,105,145);
    int bg = Color.rgb(245,248,250), white = Color.WHITE;
    LinearLayout root, content;
    String stream = "اختر الشعبة";

    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        home();
    }

    GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(24);
        return d;
    }

    TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(12,12,12,12);
        return t;
    }

    void base(String title) {
        root = new LinearLayout(this);
        root.setOrientation(1); root.setBackgroundColor(bg);
        TextView head = text("📚 باك في جيب\n"+title,23,white);
        head.setTypeface(null,Typeface.BOLD);
        head.setBackgroundColor(navy);
        root.addView(head,new LinearLayout.LayoutParams(-1,-2));
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(1); content.setPadding(18,16,18,24);
        scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
    }

    void button(String label, Runnable action) {
        TextView b = text(label,18,navy);
        b.setTypeface(null,Typeface.BOLD);
        b.setBackground(shape(white));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,7,0,7);
        content.addView(b,lp);
        b.setOnClickListener(v -> action.run());
    }

    void home() {
        base("منصة المراجعة والتحضير");
        TextView welcome = text("مرحباً بك 👋\nرحلتك نحو النجاح تبدأ من هنا",21,navy);
        content.addView(welcome);
        button("🎓 اختيار شعبة البكالوريا",()->streams());
        button("📚 المواد والدروس",()->subjects());
        button("📝 الملخصات",()->section("الملخصات"));
        button("✍️ التمارين والحلول",()->section("التمارين والحلول"));
        button("🏆 مواضيع البكالوريا السابقة",()->section("مواضيع البكالوريا"));
        button("📊 متابعة التقدم",()->section("متابعة التقدم"));
        button("ℹ️ حول التطبيق",()->section("باك في جيب - الإصدار الأول"));
    }

    void streams() {
        base("اختيار الشعبة");
        String[] names={"علوم تجريبية","رياضيات","تقني رياضي","تسيير واقتصاد","آداب وفلسفة","لغات أجنبية","فنون"};
        for(String n:names) button("🎓 "+n,()->{
            stream=n;
            Toast.makeText(this,"تم اختيار "+n,Toast.LENGTH_SHORT).show();
            subjects();
        });
        button("⬅️ الرئيسية",()->home());
    }

    void subjects() {
        base("المواد الدراسية");
        TextView chosen=text("الشعبة: "+stream,18,blue);
        content.addView(chosen);
        String[] names={"اللغة العربية","الرياضيات","العلوم الطبيعية","العلوم الفيزيائية","اللغة الفرنسية","اللغة الإنجليزية","التاريخ والجغرافيا","العلوم الإسلامية","الفلسفة"};
        for(String n:names) button("📖 "+n,()->section(n));
        button("⬅️ اختيار الشعبة",()->streams());
        button("🏠 الرئيسية",()->home());
    }

    void section(String name) {
        base(name);
        content.addView(text("📘 "+name,22,navy));
        content.addView(text("هذا القسم قيد إعداد المحتوى الدراسي الموثوق.\nسنضيف الدروس والملخصات والتمارين والحلول تدريجياً وفق برنامج البكالوريا الجزائري.",17,Color.DKGRAY));
        button("⬅️ المواد",()->subjects());
        button("🏠 الرئيسية",()->home());
    }

    @Override public void onBackPressed() {
        home();
    }
}
