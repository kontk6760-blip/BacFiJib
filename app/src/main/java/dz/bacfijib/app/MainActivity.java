package dz.bacfijib.app;

import android.app.Activity;
import android.os.Bundle;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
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
    JSONObject catalog;
    JSONObject selectedStream;
    String selectedSpecialty = "";

    void loadCatalog() {
        try (InputStream in = getAssets().open("content/catalog.json")) {
            byte[] data = new byte[in.available()];
            int read = in.read(data);
            catalog = new JSONObject(new String(data, 0, read, StandardCharsets.UTF_8));
        } catch (Exception e) {
            catalog = new JSONObject();
            Toast.makeText(this, "تعذر تحميل قاعدة المحتوى", Toast.LENGTH_LONG).show();
        }
    }

    public void onCreate(Bundle b) {
        super.onCreate(b);
        loadCatalog();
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
        try {
            JSONArray list = catalog.getJSONArray("streams");
            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.getJSONObject(i);
                String name = item.getString("name");
                button("🎓 " + name, () -> {
                    stream = name;
                    selectedStream = item;
                    selectedSpecialty = "";
                    chooseSpecialty(item);
                });
            }
        } catch (Exception e) {
            content.addView(text("تعذر قراءة قائمة الشعب.", 17, Color.RED));
        }
        button("⬅️ الرئيسية", () -> home());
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
            button("📘 " + specialty, () -> {
                stream = item.optString("name") + " — " + specialty;
                selectedStream = item;
                selectedSpecialty = specialty;
                subjects();
            });
        }
        button("⬅️ الشعب", () -> streams());
    }

    void subjects() {
        base("المواد الدراسية");
        content.addView(text("الشعبة: " + stream, 18, blue));

        if (selectedStream == null) {
            content.addView(text("اختر الشعبة أولاً لعرض موادها.", 17, Color.DKGRAY));
            button("🎓 اختيار الشعبة", () -> streams());
            button("🏠 الرئيسية", () -> home());
            return;
        }

        JSONArray list = selectedStream.optJSONArray("subjects");

        if (list == null || list.length() == 0) {
            content.addView(text("قائمة المواد غير متوفرة حالياً.", 17, Color.DKGRAY));
        } else {
            for (int i = 0; i < list.length(); i++) {
                JSONObject subject = list.optJSONObject(i);
                if (subject == null) continue;

                String subjectName = subject.optString("name", "");
                int coefficient = subject.optInt("coefficient", 0);
                boolean optional = subject.optBoolean("optional", false);

                if (subjectName.equals("التكنولوجيا") && !selectedSpecialty.isEmpty()) {
                    subjectName += " — " + selectedSpecialty;
                }

                if (subjectName.equals("اللغة الأجنبية الثالثة") && !selectedSpecialty.isEmpty()) {
                    subjectName = "اللغة " + selectedSpecialty + " (اللغة الأجنبية الثالثة)";
                }

                String label = "📖 " + subjectName + " | المعامل: " + coefficient;
                if (optional) label += " (للمعنيين)";

                final String chosenName = subjectName;
                button(label, () -> section(chosenName));
            }
        }

        button("⬅️ اختيار الشعبة", () -> streams());
        button("🏠 الرئيسية", () -> home());
    }

    void section(String name) {
        if (name.contains("العلوم الطبيعية") || name.contains("العلوم الطبيعة")) {
            scienceUnits();
            return;
        }
        base(name);
        content.addView(text("هذا القسم قيد إعداد المحتوى الدراسي.",17,Color.DKGRAY));
        button("⬅️ المواد",()->subjects());
        button("🏠 الرئيسية",()->home());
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
