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
    final int navy = Color.rgb(6, 16, 35);
    final int navy2 = Color.rgb(13, 34, 65);
    final int gold = Color.rgb(232, 190, 92);
    final int pale = Color.rgb(7, 18, 38);
    final int white = Color.rgb(244, 247, 252);
    final int ink = Color.rgb(235, 241, 250);
    final int muted = Color.rgb(165, 181, 205);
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

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        loadCatalog();
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        home();
    }

    GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    TextView label(String s, int size, int color, int gravity) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(gravity);
        t.setPadding(8, 7, 8, 7);
        return t;
    }

    LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    GradientDrawable gradient(int first, int second, int radius, int border) {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{first, second}
        );
        d.setCornerRadius(radius);
        d.setStroke(1, border);
        return d;
    }

    void base(String title) {
        root = vertical();
        root.setBackgroundColor(navy);
        root.setClipToPadding(false);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(
                insets.getSystemWindowInsetLeft(),
                insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(),
                insets.getSystemWindowInsetBottom()
            );
            return insets;
        });

        LinearLayout header = vertical();
        header.setPadding(20, 15, 20, 15);
        header.setBackground(gradient(navy2, navy, 0, gold));

        TextView brand = label("✦  بــاك فــي جــيــب", 20, gold,
            Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        brand.setTypeface(null, Typeface.BOLD);
        header.addView(brand);

        TextView page = label(title, 13, white,
            Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        header.addView(page);
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        content = vertical();
        content.setPadding(16, 18, 16, 24);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackground(gradient(navy2, navy, 20, Color.rgb(75, 99, 137)));
        nav.setElevation(12f);
        nav.setPadding(5, 5, 5, 5);

        String[] labels = {"⌂\\nالرئيسية", "▦\\nالشعب", "☆\\nالمفضلة", "ⓘ\\nحول"};
        Runnable[] actions = {
            () -> home(),
            () -> streams(),
            () -> section("المفضلة"),
            () -> section("حول التطبيق")
        };

        for (int i = 0; i < labels.length; i++) {
            final int n = i;
            TextView item = label(labels[i], 12, i == 0 ? gold : white,
                Gravity.CENTER);
            item.setTypeface(null, Typeface.BOLD);
            item.setMinHeight(54);
            nav.addView(item, new LinearLayout.LayoutParams(0, 58, 1));
            item.setOnClickListener(v -> actions[n].run());
        }

        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.setMargins(12, 5, 12, 8);
        root.addView(nav, np);
        setContentView(root);
    }

    void card(String title, String subtitle, String icon, Runnable action) {
        LinearLayout box = vertical();
        box.setPadding(16, 15, 16, 15);
        box.setBackground(gradient(
            Color.rgb(19, 43, 78),
            Color.rgb(11, 28, 54),
            19,
            Color.rgb(66, 91, 128)
        ));
        box.setElevation(4f);

        TextView a = label(icon + "   " + title, 16, gold,
            Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        a.setTypeface(null, Typeface.BOLD);
        box.addView(a);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView b = label(subtitle, 13, muted,
                Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            box.addView(b);
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 6, 0, 10);
        content.addView(box, lp);
        box.setOnClickListener(v -> action.run());
    }

    void hero(String title, String subtitle) {
        LinearLayout box = vertical();
        box.setPadding(20, 23, 20, 23);
        box.setBackground(gradient(
            Color.rgb(24, 59, 105),
            Color.rgb(6, 19, 42),
            24,
            gold
        ));

        TextView small = label("BAC FI JIB   •   2027", 12, gold, Gravity.RIGHT);
        small.setTypeface(null, Typeface.BOLD);
        box.addView(small);

        TextView main = label(title, 25, white,
            Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        main.setTypeface(null, Typeface.BOLD);
        box.addView(main);

        TextView sub = label(subtitle, 14, Color.rgb(205, 218, 237), Gravity.RIGHT);
        box.addView(sub);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, 18);
        content.addView(box, lp);
    }

    void heading(String title, String subtitle) {
        TextView h = label("✦  " + title, 18, gold, Gravity.RIGHT);
        h.setTypeface(null, Typeface.BOLD);
        content.addView(h);
        if (subtitle != null) {
            content.addView(label(subtitle, 12, muted, Gravity.RIGHT));
        }
    }

    void button(String title, Runnable action) {
        card(title, "", "›", action);
    }

    void home() {
        base("منصة التحضير للبكالوريا");
        hero("رحلتك نحو النجاح", "نظّم مراجعتك وابدأ التحضير لبكالوريا 2027");

        LinearLayout status = new LinearLayout(this);
        status.setPadding(13, 13, 13, 13);
        status.setGravity(Gravity.CENTER);
        status.setBackground(gradient(navy2, navy, 17, gold));

        TextView statusText = label(
                selectedStream == null
                        ? "لم تختر شعبة البكالوريا بعد"
                        : "شعبتك الحالية: " + stream,
                14, gold, Gravity.CENTER);
        statusText.setTypeface(null, Typeface.BOLD);
        status.addView(statusText);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, 0, 0, 17);
        content.addView(status, sp);

        heading("مساحتك الدراسية", "كل أقسام التطبيق في مكان واحد");

        card("اختيار شعبة البكالوريا",
                "حدد الشعبة والتخصص لعرض المواد والمعاملات",
                "🎓", () -> streams());

        card("المواد الدراسية والمعاملات",
                "اطلع على قائمة مواد شعبتك",
                "📚", () -> subjects());

        card("الدروس والملخصات",
                "محتوى الدروس قيد الإضافة",
                "📖", () -> section("الدروس والملخصات"));

        card("الاختبارات والتدريب",
                "قسم الاختبارات قيد الإضافة",
                "✍", () -> section("الاختبارات"));

        card("مواضيع البكالوريا",
                "مواضيع السنوات السابقة قيد الإضافة",
                "📂", () -> section("مواضيع البكالوريا"));

        TextView foot = label("بالتنظيم والمثابرة تصنع نجاحك ✦",
                13, gold, Gravity.CENTER);
        content.addView(foot);
    }

    void streams() {
        base("شعب البكالوريا");
        hero("اختر مسارك الدراسي", "اختر الشعبة المناسبة لعرض المواد الخاصة بها");
        try {
            JSONArray list = catalog.getJSONArray("streams");
            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.getJSONObject(i);
                String name = item.getString("name");
                card(name, "عرض التخصصات والمواد والمعاملات",
                        "🎓", () -> {
                            stream = name;
                            selectedStream = item;
                            selectedSpecialty = "";
                            chooseSpecialty(item);
                        });
            }
        } catch (Exception e) {
            content.addView(label("تعذر قراءة قائمة الشعب", 16,
                    Color.RED, Gravity.CENTER));
        }
    }

    void chooseSpecialty(JSONObject item) {
        JSONArray specialties = item.optJSONArray("specialties");
        if (specialties == null || specialties.length() == 0) {
            subjects();
            return;
        }

        base("اختيار التخصص");
        hero("اختر تخصصك", "الشعبة: " + stream);
        for (int i = 0; i < specialties.length(); i++) {
            String specialty = specialties.optString(i);
            card(specialty, "اضغط لاختيار هذا التخصص",
                    "📘", () -> {
                        stream = item.optString("name") + " — " + specialty;
                        selectedStream = item;
                        selectedSpecialty = specialty;
                        subjects();
                    });
        }
        button("العودة إلى الشعب", () -> streams());
    }

    void subjects() {
        base("المواد الدراسية");
        if (selectedStream == null) {
            hero("ابدأ باختيار شعبتك", "ستظهر هنا المواد والمعاملات الخاصة بك");
            button("اختيار الشعبة", () -> streams());
            return;
        }

        hero("مواد شعبتك", stream);
        JSONArray list = selectedStream.optJSONArray("subjects");
        if (list == null || list.length() == 0) {
            content.addView(label("قائمة المواد غير متوفرة حالياً",
                    16, ink, Gravity.CENTER));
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

                String subtitle = "المعامل: " + coefficient;
                if (optional) subtitle += "  •  مادة اختيارية";

                final String chosenName = name;
                card(name, subtitle, "📘", () -> section(chosenName));
            }
        }
        button("تغيير الشعبة", () -> streams());
    }

    void section(String name) {
        if (name.contains("العلوم الطبيعية") ||
                name.contains("علوم الطبيعة والحياة")) {
            scienceUnits();
            return;
        }

        base(name);
        hero(name, "مساحتك الخاصة داخل باك في جيب");
        card("المحتوى قيد الإضافة",
                "سيتم إضافة المحتوى والوظائف لهذا القسم في مراحل التطوير القادمة",
                "✦", () -> {});
        button("العودة إلى المواد", () -> subjects());
        button("الرئيسية", () -> home());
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
        hero("وحدات العلوم", "شعبة علوم تجريبية • اختر الوحدة");
        String[] titles = scienceTitles();
        for (int i = 0; i < titles.length; i++) {
            final int index = i;
            card("الوحدة " + (i + 1), titles[i],
                    "📖", () -> scienceUnit(index));
        }
        button("العودة إلى المواد", () -> subjects());
    }

    void scienceUnit(int index) {
        String[] titles = scienceTitles();
        String[] details = scienceDetails();
        base("الوحدة " + (index + 1));
        hero(titles[index], "علوم الطبيعة والحياة");

        heading("تقديم الوحدة", null);
        TextView detail = label(details[index], 16, ink,
                Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        detail.setPadding(15, 15, 15, 15);
        detail.setBackground(bg(white, 17));
        content.addView(detail);

        heading("أهداف التعلم", null);
        card("فهم المفاهيم العلمية الأساسية",
                "التعرف على المصطلحات والمبادئ",
                "✓", () -> {});
        card("تحليل الوثائق والنتائج العلمية",
                "التدرب على منهجية التحليل",
                "✓", () -> {});
        card("بناء استنتاج علمي واضح",
                "تنظيم الإجابة والتعبير العلمي",
                "✓", () -> {});

        button("جميع الوحدات", () -> scienceUnits());
        button("الرئيسية", () -> home());
    }

    @Override public void onBackPressed() {
        home();
    }
}
