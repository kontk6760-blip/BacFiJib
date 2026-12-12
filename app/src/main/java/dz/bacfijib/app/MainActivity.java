package dz.bacfijib.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    int navy = Color.rgb(7, 25, 58);
    int blue = Color.rgb(174, 132, 48);
    int pale = Color.rgb(247, 246, 241);
    int white = Color.WHITE;
    int ink = Color.rgb(28, 39, 57);
    LinearLayout root, content;
    String stream = "اختر الشعبة";
    JSONObject catalog, selectedStream;
    String selectedSpecialty = "";

    void loadCatalog() {
        try (InputStream in = getAssets().open("content/catalog.json")) {
            byte[] data = new byte[in.available()];
            int read = in.read(data);
            catalog = new JSONObject(new String(data, 0, read, StandardCharsets.UTF_8));
        } catch (Exception e) {
            catalog = new JSONObject();
            Toast.makeText(this, "تعذر تحميل قائمة الشعب", Toast.LENGTH_LONG).show();
        }
    }

    public void onCreate(Bundle b) {
        super.onCreate(b);
        loadCatalog();
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        home();
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1, Color.rgb(226, 211, 174));
        return d;
    }

    TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(12, 12, 12, 12);
        return t;
    }

    void base(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(pale);
        root.setClipToPadding(false);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(),
                    insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(),
                    insets.getSystemWindowInsetBottom());
            return insets;
        });

        TextView head = text("📚 باك في جيب\n" + title, 23, white);
        head.setTypeface(null, Typeface.BOLD);
        head.setBackground(shape(navy, 0));
        head.setPadding(14, 22, 14, 22);
        root.addView(head, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(15, 16, 15, 20);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setBackground(shape(white, 22));
        nav.setElevation(8f);
        nav.setPadding(4, 4, 4, 4);
        String[] labels = {"🏠\nالرئيسية", "🎓\nالشعب", "⭐\nالمفضلة", "ℹ️\nحول"};
        Runnable[] actions = {
            () -> home(),
            () -> streams(),
            () -> section("المفضلة"),
            () -> section("حول التطبيق")
        };
        for (int i = 0; i < labels.length; i++) {
            final int n = i;
            TextView item = text(labels[i], 13, navy);
            item.setTypeface(null, Typeface.BOLD);
            item.setMinHeight(58);
            nav.addView(item, new LinearLayout.LayoutParams(0, 62, 1));
            item.setOnClickListener(v -> actions[n].run());
        }
        LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams(-1, 70);
        navParams.setMargins(10, 4, 10, 6);
        root.addView(nav, navParams);
        setContentView(root);
    }

    void button(String label, Runnable action) {
        TextView b = text(label, 17, ink);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        b.setTypeface(null, Typeface.BOLD);
        b.setMinHeight(66);
        b.setPadding(18, 14, 18, 14);
        b.setBackground(shape(white, 22));
        b.setElevation(2f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 7, 0, 9);
        content.addView(b, lp);
        b.setOnClickListener(v -> action.run());
    }

    void banner(String title, String subtitle) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(16, 20, 16, 20);
        box.setBackground(shape(navy, 28));
        TextView a = text(title, 25, white);
        a.setTypeface(null, Typeface.BOLD);
        TextView b = text(subtitle, 15, Color.rgb(220, 235, 255));
        box.addView(a);
        box.addView(b);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 4, 0, 16);
        content.addView(box, lp);
    }

    void home() {
        base("منصة التحضير للبكالوريا 2027");
        banner("🎓 نجاحك يبدأ من هنا", "كل ما تحتاجه للتحضير لشهادة البكالوريا");
        TextView current = text(
            selectedStream == null ? "لم تختر شعبة البكالوريا بعد" : "شعبتك الحالية: " + stream,
            17, blue);
        current.setTypeface(null, Typeface.BOLD);
        content.addView(current);
        button("🎓  اختيار شعبة البكالوريا", () -> streams());
        button("📚  المواد الدراسية والمعاملات", () -> subjects());
        button("🧭  تغيير الشعبة أو التخصص", () -> streams());
        button("📝  الاختبارات — قريباً", () -> section("الاختبارات"));
        button("📖  الدروس والملخصات — قريباً", () -> section("الدروس والملخصات"));
        button("📂  مواضيع البكالوريا — قريباً", () -> section("مواضيع البكالوريا"));
        TextView note = text("✨ واجهة بسيطة ومنظمة لمساعدتك على النجاح", 15, blue);
        content.addView(note);
    }

    void streams() {
        base("اختيار شعبة البكالوريا");
        banner("اختر شعبتك", "ستظهر لك المواد والمعاملات الخاصة بها");
        try {
            JSONArray list = catalog.getJSONArray("streams");
            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.getJSONObject(i);
                String name = item.getString("name");
                button("🎓  " + name + "     ←", () -> {
                    stream = name;
                    selectedStream = item;
                    selectedSpecialty = "";
                    chooseSpecialty(item);
                });
            }
        } catch (Exception e) {
            content.addView(text("تعذر قراءة قائمة الشعب", 17, Color.RED));
        }
        button("🏠  الرئيسية", () -> home());
    }

    void chooseSpecialty(JSONObject item) {
        JSONArray specialties = item.optJSONArray("specialties");
        if (specialties == null || specialties.length() == 0) {
            subjects();
            return;
        }
        base("اختيار التخصص");
        content.addView(text("الشعبة: " + stream, 18, blue));
        for (int i = 0; i < specialties.length(); i++) {
            String specialty = specialties.optString(i);
            button("📘  " + specialty, () -> {
                stream = item.optString("name") + " — " + specialty;
                selectedStream = item;
                selectedSpecialty = specialty;
                subjects();
            });
        }
        button("⬅️  الشعب", () -> streams());
    }

    void subjects() {
        base("المواد الدراسية");
        if (selectedStream == null) {
            content.addView(text("اختر شعبة البكالوريا أولاً", 18, ink));
            button("🎓  اختيار الشعبة", () -> streams());
            button("🏠  الرئيسية", () -> home());
            return;
        }

        TextView chosen = text("🎓  " + stream, 18, blue);
        chosen.setTypeface(null, Typeface.BOLD);
        content.addView(chosen);

        JSONArray list = selectedStream.optJSONArray("subjects");
        if (list == null || list.length() == 0) {
            content.addView(text("قائمة المواد غير متوفرة حالياً", 17, ink));
        } else {
            for (int i = 0; i < list.length(); i++) {
                JSONObject subject = list.optJSONObject(i);
                if (subject == null) continue;
                String name = subject.optString("name", "");
                int coefficient = subject.optInt("coefficient", 0);
                boolean optional = subject.optBoolean("optional", false);

                if (name.equals("التكنولوجيا") && !selectedSpecialty.isEmpty())
                    name += " — " + selectedSpecialty;
                if (name.equals("اللغة الأجنبية الثالثة") && !selectedSpecialty.isEmpty())
                    name = "اللغة " + selectedSpecialty;

                String label = "📘  " + name + "\nالمعامل: " + coefficient;
                if (optional) label += "  •  مادة اختيارية";
                final String chosenName = name;
                button(label, () -> section(chosenName));
            }
        }
        button("⬅️  تغيير الشعبة", () -> streams());
        button("🏠  الرئيسية", () -> home());
    }

    void section(String name) {
        if (name.contains("العلوم الطبيعية") || name.contains("علوم الطبيعة والحياة")) {
            scienceUnits();
            return;
        }
        base(name);
        content.addView(text("هذا القسم سنضيفه في المرحلة القادمة.", 18, ink));
        content.addView(text("نركز حالياً على التصميم وترتيب التطبيق.", 15, blue));
        button("⬅️  رجوع للمواد", () -> subjects());
        button("🏠  الرئيسية", () -> home());
    }

    String[] scienceTitles() {
        return new String[]{
            "تركيب البروتين",
            "العلاقة بين بنية ووظيفة البروتين",
            "النشاط الإنزيمي للبروتينات",
            "دور البروتينات في الدفاع عن الذات",
            "دور البروتينات في الاتصال العصبي",
            "النشاط التكتوني وبنية الكرة الأرضية",
            "البنيات الجيولوجية المرتبطة بالنشاط التكتوني",
            "تحويل الطاقة الضوئية إلى طاقة كيميائية",
            "تحويل الطاقة الكيميائية إلى ATP",
            "حوصلة التحولات الطاقوية على المستوى الخلوي"
        };
    }

    String[] scienceDetails() {
        return new String[]{
            "تدرس هذه الوحدة كيفية انتقال المعلومة الوراثية من ADN إلى ARNm ثم ترجمتها على مستوى الريبوزومات لتركيب البروتين.",
            "توضح كيف يحدد تسلسل الأحماض الأمينية والبنية الفراغية للبروتين تخصصه الوظيفي.",
            "تدرس دور الإنزيمات في تسريع التفاعلات الكيميائية والعوامل المؤثرة في نشاطها.",
            "تشرح دور البروتينات المناعية في التعرف على مولدات الضد والمساهمة في الاستجابة المناعية.",
            "تدرس دور البروتينات في انتقال الرسالة العصبية على مستوى المشابك.",
            "تتناول بنية الكرة الأرضية والصفائح التكتونية وحركاتها.",
            "تدرس الظواهر والبنيات الجيولوجية الناتجة عن حركات الصفائح.",
            "تشرح مراحل التركيب الضوئي وتحويل الطاقة الضوئية إلى طاقة كيميائية كامنة.",
            "تدرس آليات تحرير الطاقة الكيميائية من الجزيئات العضوية وإنتاج ATP.",
            "تربط بين مختلف التحولات الطاقوية التي تحدث على المستوى الخلوي."
        };
    }

    void scienceUnits() {
        base("علوم الطبيعة والحياة");
        content.addView(text("📚 وحدات برنامج السنة الثالثة ثانوي",21,navy));
        content.addView(text("شعبة علوم تجريبية — اختر الوحدة لقراءة محتواها.",16,Color.DKGRAY));
        String[] titles = scienceTitles();
        for (int i=0; i<titles.length; i++) {
            final int index=i;
            button("📘 الوحدة "+(i+1)+" : "+titles[i],()->scienceUnit(index));
        }
        button("⬅️ المواد",()->subjects());
        button("🏠 الرئيسية",()->home());
    }

    void scienceUnit(int index) {
        String[] titles=scienceTitles();
        String[] details=scienceDetails();
        base("الوحدة "+(index+1));
        content.addView(text(titles[index],22,navy));
        content.addView(text("📖 تقديم الوحدة",19,blue));
        content.addView(text(details[index],18,Color.DKGRAY));
        content.addView(text("🎯 ما ستتعلمه",19,blue));
        content.addView(text("• فهم المفاهيم العلمية الأساسية.\n• تحليل الوثائق والنتائج العلمية.\n• استعمال المصطلحات العلمية بدقة.\n• بناء استنتاج علمي واضح.",17,Color.DKGRAY));
        button("⬅️ جميع الوحدات",()->scienceUnits());
        button("🏠 الرئيسية",()->home());
    }

    @Override public void onBackPressed() {
        home();
    }
}
