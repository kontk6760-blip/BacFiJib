package dz.bacfijib.app;

import android.app.Activity;
import android.app.DownloadManager;
import android.database.Cursor;
import android.content.Context;
import android.net.Uri;
import android.content.Intent;
import android.os.Environment;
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
import java.net.HttpURLConnection;
import java.net.URL;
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
    JSONArray bacArchive = new JSONArray();
    JSONObject summariesData = new JSONObject();
    String selectedSpecialty = "";
    String summaryStreamId = "";
    String summarySpecialty = "";
    String summarySubjectName = "";
    JSONObject summaryCurrentUnit;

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

    void loadSummaries() {
        try (InputStream in = getAssets().open("content/summaries.json")) {
            byte[] data = new byte[in.available()];
            int read = in.read(data);
            summariesData = new JSONObject(
                new String(data, 0, read, StandardCharsets.UTF_8));
        } catch (Exception e) {
            summariesData = new JSONObject();
            Toast.makeText(this, "تعذر تحميل ملف الملخصات",
                Toast.LENGTH_LONG).show();
        }
    }

    void loadArchive() {
        try (InputStream in = getAssets().open("content/bac_archive_verified.json")) {
            byte[] data = new byte[in.available()];
            int read = in.read(data);
            bacArchive = new JSONArray(new String(data, 0, read, StandardCharsets.UTF_8));
        } catch (Exception e) {
            bacArchive = new JSONArray();
            Toast.makeText(this, "تعذر تحميل أرشيف البكالوريا", Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        loadCatalog();
        loadArchive();
        loadSummaries();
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
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(navy);
        root.setClipToPadding(false);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        header.setPadding(18, 10, 18, 10);
        header.setBackgroundColor(navy2);

        LinearLayout brandBox = vertical();
        brandBox.setGravity(Gravity.CENTER_VERTICAL);

        TextView brand = label("✦  باك في جيب", 19, gold,
                Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        brand.setTypeface(null, Typeface.BOLD);
        brandBox.addView(brand);

        TextView page = label(title, 12, muted, Gravity.RIGHT);
        page.setPadding(8, 1, 8, 0);
        brandBox.addView(page);
        header.addView(brandBox, new LinearLayout.LayoutParams(0, -2, 1));

        TextView year = label("2027", 12, gold, Gravity.CENTER);
        year.setTypeface(null, Typeface.BOLD);
        year.setPadding(11, 7, 11, 7);
        year.setBackground(bg(Color.rgb(31, 57, 91), 12));
        header.addView(year);

        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(65, 83, 112));
        root.addView(line, new LinearLayout.LayoutParams(-1, 1));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);

        content = vertical();
        content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        content.setPadding(16, 17, 16, 24);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        nav.setBackground(gradient(navy2, navy,
                18, Color.rgb(55, 76, 108)));
        nav.setElevation(8f);
        nav.setPadding(5, 5, 5, 5);

        String[] icons = {"⌂", "▦", "☆", "ⓘ"};
        String[] names = {"الرئيسية", "الشعب", "المفضلة", "حول"};
        Runnable[] actions = {
            () -> { stopMockTimer(); home(); },
            () -> { stopMockTimer(); streams(); },
            () -> { stopMockTimer(); section("المفضلة"); },
            () -> { stopMockTimer(); section("حول التطبيق"); }
        };

        int activeTab = -1;
        if ("منصة التحضير للبكالوريا".equals(title)) activeTab = 0;
        else if ("شعب البكالوريا".equals(title)) activeTab = 1;
        else if ("المفضلة".equals(title)) activeTab = 2;
        else if ("حول التطبيق".equals(title)) activeTab = 3;

        for (int i = 0; i < names.length; i++) {
            final int n = i;
            boolean active = i == activeTab;

            LinearLayout item = vertical();
            item.setGravity(Gravity.CENTER);
            item.setPadding(2, 5, 2, 5);
            if (active) item.setBackground(bg(Color.rgb(31, 57, 91), 12));

            TextView symbol = label(icons[i], 21,
                    active ? gold : white, Gravity.CENTER);
            symbol.setPadding(2, 0, 2, 0);
            item.addView(symbol);

            TextView caption = label(names[i], 10,
                    active ? gold : muted, Gravity.CENTER);
            caption.setPadding(1, 2, 1, 1);
            item.addView(caption);

            nav.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
            item.setOnClickListener(v -> actions[n].run());
        }

        LinearLayout.LayoutParams np =
                new LinearLayout.LayoutParams(-1, -2);
        np.setMargins(12, 5, 12, 8);
        root.addView(nav, np);
        setContentView(root);
    }

    void card(String title, String subtitle, String icon, Runnable action) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        box.setPadding(13, 12, 12, 12);
        box.setMinimumHeight(76);
        box.setBackground(gradient(
                Color.rgb(21, 44, 77),
                Color.rgb(12, 28, 52),
                16,
                Color.rgb(48, 70, 103)));
        box.setElevation(2f);

        TextView symbol = label(
                icon == null || icon.isEmpty() ? "›" : icon,
                22, gold, Gravity.CENTER);
        symbol.setPadding(0, 0, 0, 0);
        symbol.setBackground(bg(Color.rgb(31, 57, 91), 13));
        box.addView(symbol, new LinearLayout.LayoutParams(46, 46));

        LinearLayout texts = vertical();
        texts.setGravity(Gravity.CENTER_VERTICAL);
        texts.setPadding(12, 0, 8, 0);

        TextView heading = label(title, 15, white,
                Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(3, 3, 3, 3);
        texts.addView(heading);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView detail = label(subtitle, 12, muted,
                    Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            detail.setPadding(3, 2, 3, 2);
            detail.setLineSpacing(2f, 1f);
            texts.addView(detail);
        }

        box.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));

        TextView arrow = label("‹", 24, gold, Gravity.CENTER);
        arrow.setPadding(3, 0, 3, 0);
        box.addView(arrow, new LinearLayout.LayoutParams(23, -2));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 5, 0, 7);
        content.addView(box, lp);
        box.setOnClickListener(v -> action.run());
    }

    void hero(String title, String subtitle) {
        LinearLayout box = vertical();
        box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        box.setPadding(19, 17, 19, 17);
        box.setBackground(gradient(
                Color.rgb(29, 65, 108),
                Color.rgb(10, 27, 51),
                20,
                Color.rgb(153, 122, 61)));

        TextView small = label("BAC FI JIB  •  BAC 2027",
                10, gold, Gravity.RIGHT);
        small.setTypeface(null, Typeface.BOLD);
        box.addView(small);

        TextView main = label(title, 22, white,
                Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        main.setTypeface(null, Typeface.BOLD);
        main.setPadding(4, 7, 4, 5);
        box.addView(main);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = label(subtitle, 13,
                    Color.rgb(213, 224, 239), Gravity.RIGHT);
            sub.setPadding(4, 2, 4, 2);
            sub.setLineSpacing(2f, 1f);
            box.addView(sub);
        }

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, 17);
        content.addView(box, lp);
    }

    void heading(String title, String subtitle) {
        TextView h = label(title, 17, gold, Gravity.RIGHT);
        h.setTypeface(null, Typeface.BOLD);
        h.setPadding(3, 11, 3, 3);
        content.addView(h);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = label(subtitle, 12, muted, Gravity.RIGHT);
            sub.setPadding(3, 0, 3, 5);
            content.addView(sub);
        }
    }

    void button(String title, Runnable action) {
        card(title, "", "", action);
    }

    void home() {
        base("منصة التحضير للبكالوريا");

        hero("مرحباً بك في باك في جيب",
                "كل ما تحتاجه للتحضير لبكالوريا 2027 في مكان واحد.");

        LinearLayout status = vertical();
        status.setPadding(15, 13, 15, 13);
        status.setGravity(Gravity.CENTER_VERTICAL);
        status.setBackground(gradient(
                Color.rgb(23, 48, 81),
                Color.rgb(12, 29, 52),
                16, gold));

        TextView statusTitle = label(
                selectedStream == null
                        ? "ابدأ رحلتك باختيار شعبة البكالوريا"
                        : "شعبتك الدراسية الحالية",
                13, muted, Gravity.RIGHT);
        status.addView(statusTitle);

        TextView statusText = label(
                selectedStream == null
                        ? "لم تختر شعبتك بعد • اضغط لاختيارها"
                        : stream,
                16, gold, Gravity.RIGHT);
        statusText.setTypeface(null, Typeface.BOLD);
        statusText.setPadding(4, 5, 4, 2);
        status.addView(statusText);

        status.setOnClickListener(v -> streams());
        LinearLayout.LayoutParams sp =
                new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, 0, 0, 15);
        content.addView(status, sp);

        heading("ابدأ من هنا", "اختر الشعبة أولاً لتنظيم مسارك الدراسي");
        card("اختيار شعبة البكالوريا",
                "حدد الشعبة والتخصص لمتابعة تحضيرك",
                "🎓", () -> streams());

        heading("التعلم والمراجعة", "ملخصات منظمة حسب الشعبة والمادة");
        card("الدروس والملخصات",
                "راجع ملخصات المواد بلغتها المناسبة",
                "📖", () -> summaryStreams());

        heading("التدريب وقياس المستوى",
                "اختبر معلوماتك وتابع نتائجك");
        card("الاختبارات والتدريب",
                "أسئلة QCM وتمارين ومحاكاة تدريبية",
                "✍️", () -> trainingHome());

        heading("أرشيف البكالوريا", "مواضيع السنوات السابقة وتصحيحاتها");
        card("مواضيع البكالوريا",
                "تصفح مواضيع 2008 إلى 2026 وحمّل ملفات PDF",
                "📂", () -> archiveHome());
        card("ملفاتي المحمّلة",
                "تابع حالة التحميل وافتح ملفاتك مباشرة",
                "📥", () -> downloadsHome());

        TextView foot = label(
                "بالتنظيم والمثابرة تصنع نجاحك ✦",
                13, gold, Gravity.CENTER);
        foot.setPadding(5, 18, 5, 10);
        content.addView(foot);
    }

    void streams() {
        base("شعب البكالوريا");
        hero("اختر شعبتك الدراسية",
                "خطوة واحدة لتنظيم الملخصات والاختبارات حسب مسارك.");

        heading("الشعب المتاحة", "اضغط على شعبتك للمتابعة");
        try {
            JSONArray list = catalog.getJSONArray("streams");
            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.getJSONObject(i);
                String name = item.getString("name");
                JSONArray specialties = item.optJSONArray("specialties");
                String detail = specialties == null || specialties.length() == 0
                        ? "اختيار هذه الشعبة"
                        : specialties.length() + " تخصصات متاحة";

                card(name, detail, "🎓", () -> {
                    stream = name;
                    selectedStream = item;
                    selectedSpecialty = "";
                    chooseSpecialty(item);
                });
            }
        } catch (Exception e) {
            card("تعذر قراءة قائمة الشعب",
                    "تحقق من ملف بيانات الشعب catalog.json",
                    "⚠️", () -> {});
        }
        button("العودة إلى الرئيسية", () -> home());
    }

    void chooseSpecialty(JSONObject item) {
        JSONArray specialties = item.optJSONArray("specialties");
        if (specialties == null || specialties.length() == 0) {
            selectedStream = item;
            selectedSpecialty = "";
            stream = item.optString("name");
            home();
            return;
        }

        base("اختيار التخصص");
        hero("اختر تخصصك",
                "الشعبة: " + item.optString("name"));
        heading("التخصصات المتاحة",
                "اختر التخصص المطابق لمسارك الدراسي");

        for (int i = 0; i < specialties.length(); i++) {
            String specialty = specialties.optString(i);
            card(specialty, "اعتماد هذا التخصص ومتابعة التحضير",
                    "📘", () -> {
                stream = item.optString("name") + " — " + specialty;
                selectedStream = item;
                selectedSpecialty = specialty;
                home();
            });
        }
        button("العودة إلى قائمة الشعب", () -> streams());
    }

    // مكتبة ملخصات البكالوريا
    void summaryStreams() {
        base("دروس وملخصات");
        hero("مكتبة الملخصات",
                "ملخصات منظمة تساعدك على مراجعة دروس البكالوريا.");
        heading("1 • اختر الشعبة", "ابدأ بتحديد مسارك الدراسي");
        try {
            JSONArray list = catalog.getJSONArray("streams");
            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.getJSONObject(i);
                card(item.optString("name"),
                        "عرض المواد والملخصات المتاحة",
                        "🎓", () -> summaryChooseSpecialty(item));
            }
        } catch (Exception e) {
            card("تعذر تحميل الشعب",
                    "تحقق من ملف بيانات الشعب catalog.json",
                    "⚠️", () -> {});
        }
        button("العودة إلى الرئيسية", () -> home());
    }

    void summaryChooseSpecialty(JSONObject item) {
        JSONArray specialties = item.optJSONArray("specialties");
        if (specialties == null || specialties.length() == 0) {
            summarySubjects(item, "");
            return;
        }

        base("اختيار التخصص");
        hero("تخصصات الشعبة", item.optString("name"));
        heading("2 • اختر التخصص",
                "حدد التخصص لعرض المواد المناسبة له");
        for (int i = 0; i < specialties.length(); i++) {
            String specialty = specialties.optString(i);
            card(specialty, "عرض ملخصات هذا التخصص",
                    "📘", () -> summarySubjects(item, specialty));
        }
        button("العودة إلى الشعب", () -> summaryStreams());
    }

    void summarySubjects(JSONObject item, String specialty) {
        base("ملخصات المواد");
        String streamId = item.optString("id", "");
        hero("موادك الدراسية", item.optString("name") +
                (specialty.isEmpty() ? "" : " — " + specialty));
        heading("3 • اختر المادة",
                "افتح المادة لعرض الوحدات والملخصات");

        JSONArray list = item.optJSONArray("subjects");
        if (list == null || list.length() == 0) {
            card("المواد غير متوفرة حالياً",
                    "لم تُضف قائمة المواد لهذه الشعبة بعد.",
                    "📚", () -> {});
        } else {
            for (int i = 0; i < list.length(); i++) {
                JSONObject subject = list.optJSONObject(i);
                if (subject == null) continue;
                String name = subject.optString("name", "");
                if (name.equals("التكنولوجيا") && !specialty.isEmpty())
                    name += " — " + specialty;
                if (name.equals("اللغة الأجنبية الثالثة") && !specialty.isEmpty())
                    name = "اللغة " + specialty;
                final String chosen = name;
                card(name, "عرض وحدات وملخصات المادة",
                        "📖", () -> summaryUnits(streamId, specialty, chosen));
            }
        }
        button("العودة إلى التخصصات", () -> summaryChooseSpecialty(item));
    }

    void summaryUnits(String streamId, String specialty, String subjectName) {
        summaryStreamId = streamId;
        summarySpecialty = specialty;
        summarySubjectName = subjectName;

        base("وحدات الملخصات");
        hero(subjectName, "اختر الوحدة التي تريد مراجعتها");
        heading("4 • وحدات المادة", "كل وحدة تضم ملخصاتها الخاصة");

        JSONObject streamData = null;
        JSONArray streams = summariesData.optJSONArray("streams");
        if (streams != null) {
            for (int i = 0; i < streams.length(); i++) {
                JSONObject candidate = streams.optJSONObject(i);
                if (candidate == null) continue;
                if (candidate.optString("id").equals(streamId) &&
                    candidate.optString("specialty", "").equals(specialty)) {
                    streamData = candidate;
                    break;
                }
            }
        }

        JSONObject subjectData = null;
        if (streamData != null) {
            JSONArray subjects = streamData.optJSONArray("subjects");
            if (subjects != null) {
                for (int i = 0; i < subjects.length(); i++) {
                    JSONObject candidate = subjects.optJSONObject(i);
                    if (candidate != null &&
                        candidate.optString("name").equals(subjectName)) {
                        subjectData = candidate;
                        break;
                    }
                }
            }
        }

        JSONArray units = subjectData == null ? null :
            subjectData.optJSONArray("units");

        // دمج التاريخ والجغرافيا لأنهما مادة واحدة في الفهرس
        if ("math".equals(streamId) && "التاريخ والجغرافيا".equals(subjectName) && streamData != null) {
            units = new JSONArray();
            JSONArray sourceSubjects = streamData.optJSONArray("subjects");

            if (sourceSubjects != null) {
                String[] names = {"التاريخ", "الجغرافيا"};

                for (String sourceName : names) {
                    for (int i = 0; i < sourceSubjects.length(); i++) {
                        JSONObject source = sourceSubjects.optJSONObject(i);
                        if (source == null ||
                            !source.optString("name").equals(sourceName)) continue;

                        JSONArray sourceUnits = source.optJSONArray("units");
                        if (sourceUnits == null) continue;

                        for (int j = 0; j < sourceUnits.length(); j++) {
                            JSONObject original = sourceUnits.optJSONObject(j);
                            if (original == null) continue;

                            try {
                                JSONObject copy = new JSONObject(original.toString());
                                copy.put("title", sourceName + " • " +
                                    original.optString("title", "وحدة"));
                                units.put(copy);
                            } catch (Exception ignored) {}
                        }
                    }
                }
            }
        }

        if (units == null || units.length() == 0) {
            card("الملخصات قيد الإضافة",
                "لم نضف ملخصات مراجَعة لهذه المادة بعد. ستظهر هنا عند تجهيزها.",
                "📚", () -> {});
        } else {
            for (int i = 0; i < units.length(); i++) {
                JSONObject unit = units.optJSONObject(i);
                if (unit == null) continue;
                card(unit.optString("title", "وحدة"),
                    "افتح ملخصات هذه الوحدة", "📘",
                    () -> summaryShowUnit(unit, subjectName));
            }
        }

        button("العودة إلى المواد", () -> {
            JSONObject original = null;
            JSONArray catalogStreams = catalog.optJSONArray("streams");
            if (catalogStreams != null) {
                for (int i = 0; i < catalogStreams.length(); i++) {
                    JSONObject x = catalogStreams.optJSONObject(i);
                    if (x != null && x.optString("id").equals(streamId)) {
                        original = x;
                        break;
                    }
                }
            }
            if (original != null) summarySubjects(original, specialty);
            else summaryStreams();
        });
    }

    void summaryShowUnit(JSONObject unit, String subjectName) {
        summaryCurrentUnit = unit;
        summarySubjectName = subjectName;

        base("ملخصات الوحدة");
        hero(unit.optString("title", "ملخصات الوحدة"), subjectName);
        heading("ملخصات هذه الوحدة", "اختر الملخص الذي تريد قراءته");

        JSONArray summaries = unit.optJSONArray("summaries");
        if (summaries == null || summaries.length() == 0) {
            card("لا توجد ملخصات في هذه الوحدة",
                    "ستظهر الملخصات هنا بعد إضافتها ومراجعتها.",
                    "📖", () -> {});
        } else {
            for (int i = 0; i < summaries.length(); i++) {
                JSONObject summary = summaries.optJSONObject(i);
                if (summary == null) continue;
                String title = summary.optString("title", "ملخص");
                String body = summary.optString("content", "");
                card(title, "افتح الملخص للقراءة والمراجعة", "📄",
                    () -> summaryOpen(title, body));
            }
        }
        button("العودة إلى الوحدات",
                () -> summaryUnits(summaryStreamId, summarySpecialty,
                    summarySubjectName));
    }

    void summaryOpen(String title, String bodyText) {
        base("قراءة الملخص");
        hero(title, "ملخص للمراجعة والحفظ");
        heading("محتوى الملخص", "يمكنك تحديد النص ونسخه عند الحاجة");

        TextView text = label(bodyText, 16, white, Gravity.RIGHT);
        text.setGravity(Gravity.RIGHT | Gravity.TOP);
        text.setTextDirection(View.TEXT_DIRECTION_RTL);
        text.setTextIsSelectable(true);
        text.setLineSpacing(7f, 1.2f);
        text.setPadding(18, 20, 18, 24);

        LinearLayout summaryCard = new LinearLayout(this);
        summaryCard.setOrientation(LinearLayout.VERTICAL);
        summaryCard.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        summaryCard.setPadding(5, 5, 5, 5);
        summaryCard.setBackground(bg(Color.rgb(18, 37, 65), 16));
        summaryCard.addView(text, new LinearLayout.LayoutParams(-1, -2));
        content.addView(summaryCard,
                new LinearLayout.LayoutParams(-1, -2));

        button("العودة إلى ملخصات الوحدة", () -> {
            if (summaryCurrentUnit != null) {
                summaryShowUnit(summaryCurrentUnit, summarySubjectName);
            } else {
                summaryUnits(summaryStreamId, summarySpecialty,
                    summarySubjectName);
            }
        });
    }

    void section(String name) {
        if (name.contains("العلوم الطبيعية") ||
                name.contains("علوم الطبيعة والحياة")) {
            scienceUnits();
            return;
        }

        base(name);

        if (name.contains("حول")) {
            hero("باك في جيب",
                    "منصة تعليمية لمرافقتك في التحضير لبكالوريا 2027");

            heading("عن التطبيق",
                    "كل ما تحتاجه لتنظيم مراجعتك في مكان واحد");

            card("دروس وملخصات",
                    "ملخصات منظمة حسب الشعب والمواد والوحدات",
                    "▤", () -> summaryStreams());

            card("الاختبارات والتدريب",
                    "اختبر معلوماتك وتابع نتائج تقدمك",
                    "✓", () -> trainingHome());

            card("مواضيع البكالوريا",
                    "أرشيف المواضيع والتصحيحات حسب السنوات",
                    "▦", () -> archiveHome());

            heading("معلومات التطبيق", "بيانات النسخة الحالية");

            card("الإصدار 3.1",
                    "باك في جيب • Bac Fi Jib • التحضير لبكالوريا 2027",
                    "✦", () -> {});

            card("هدف التطبيق",
                    "تسهيل الوصول إلى موارد المراجعة والتدريب وتنظيم رحلة التحضير للبكالوريا",
                    "★", () -> {});

            button("العودة إلى الرئيسية", () -> home());
            return;
        }

        hero("المفضلة", "مساحة لحفظ المحتوى الذي تريد الرجوع إليه");

        card("المفضلة قيد التطوير",
                "سيتم تفعيل حفظ الدروس والمواضيع للرجوع إليها لاحقاً",
                "☆", () -> {});

        button("العودة إلى الرئيسية", () -> home());
    }


    void trainingHome() {
        base("الاختبارات والتدريب");
        hero("مركز التدريب",
                "اختبر مستواك، راجع أخطاءك، وتابع تقدمك خطوة بخطوة");

        heading("أدوات التدريب", "اختر طريقة المراجعة المناسبة لك");

        card("اختبار QCM",
                "أسئلة اختيار من متعدد حسب الشعبة والمادة والدرس",
                "📝", () -> {
                    exerciseMode = false;
                    mockMode = false;
                    qcmStart();
                });

        card("تمارين حسب الدروس",
                "تدرّب مع التصحيح والتفسير بعد كل إجابة",
                "📚", () -> exerciseStart());

        card("محاكاة البكالوريا",
                "اختبار تجريبي بوقت تختاره ونتيجة في النهاية",
                "⏱️", () -> mockStart());

        heading("متابعة مستواك", "راجع نتائج محاولاتك السابقة");

        card("سجل التقدم",
                "تابع نتائجك والأسئلة التي تحتاج إلى مراجعتها",
                "📊", () -> qcmHistory());

        heading("نصائح للمراجعة", "عادات بسيطة تساعدك على التحسن");

        card("تدرّب بانتظام",
                "خصص وقتاً ثابتاً للتدريب كل يوم",
                "✓", () -> {});

        card("راجع التصحيحات",
                "افهم سبب الخطأ قبل الانتقال إلى سؤال آخر",
                "✓", () -> {});

        card("نظّم مراجعتك",
                "امنح وقتاً أكبر للدروس التي تحتاج إلى دعم",
                "✓", () -> {});

        button("العودة إلى الرئيسية", () -> home());
    }


    JSONArray qcmSession = new JSONArray();
    int qcmIndex = 0;
    int qcmCorrect = 0;
    String qcmSubject = "";
    String qcmLesson = "";
    boolean qcmLastCorrect = false;
    boolean qcmAnswered = false;

    boolean exerciseMode = false;
    boolean mockMode = false;
    int[] mockAnswers = new int[0];
    long mockTimeLeft = 600000L;
    int mockDurationMinutes = 60;
    android.os.CountDownTimer mockTimer;
    TextView mockTimerLabel;

    void exerciseStart() {
        stopMockTimer();
        exerciseMode = true;
        mockMode = false;
        qcmStart();
    }

    void mockStart() {
        stopMockTimer();
        exerciseMode = false;
        mockMode = true;
        qcmStart();
    }

    void mockDurationPage() {
        stopMockTimer();
        base("ضبط وقت المحاكاة");
        hero("محاكاة البكالوريا",
            "اكتب المدة التي تريدها بالدقائق ثم ابدأ الاختبار");

        content.addView(label("مدة الاختبار بالدقائق", 17, ink,
            Gravity.RIGHT));

        EditText durationInput = new EditText(this);
        durationInput.setSingleLine(true);
        durationInput.setInputType(
            android.text.InputType.TYPE_CLASS_NUMBER);
        durationInput.setHint("مثال: 60");
        durationInput.setTextColor(white);
        durationInput.setHintTextColor(muted);
        durationInput.setTextSize(20);
        durationInput.setGravity(Gravity.CENTER);
        durationInput.setPadding(18, 14, 18, 14);
        durationInput.setBackground(bg(navy2, 16));
        content.addView(durationInput,
            new LinearLayout.LayoutParams(-1, -2));

        card("ملاحظة",
            "يمكنك اختيار أي مدة من دقيقة واحدة إلى 600 دقيقة. لن يبدأ الوقت حتى تضغط على زر البداية.",
            "⏱️", () -> {});

        button("ابدأ الاختبار", () -> {
            String value = durationInput.getText().toString().trim();
            if (value.isEmpty()) {
                Toast.makeText(this, "اكتب مدة الاختبار أولاً",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                int minutes = Integer.parseInt(value);
                if (minutes < 1 || minutes > 600) {
                    Toast.makeText(this,
                        "اختر مدة بين 1 و600 دقيقة",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                mockDurationMinutes = minutes;
                mockTimeLeft = minutes * 60000L;
                qcmIndex = 0;
                qcmCorrect = 0;
                java.util.Arrays.fill(mockAnswers, -1);
                qcmQuestion();
                startMockTimer();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "المدة المدخلة غير صحيحة",
                    Toast.LENGTH_SHORT).show();
            }
        });

        button("العودة إلى الدروس", () -> qcmLessons(qcmSubject));
    }

    void stopMockTimer() {
        if (mockTimer != null) {
            mockTimer.cancel();
            mockTimer = null;
        }
    }

    void startMockTimer() {
        stopMockTimer();
        mockTimeLeft = mockDurationMinutes * 60000L;
        mockTimer = new android.os.CountDownTimer(mockTimeLeft, 1000L) {
            @Override public void onTick(long millisUntilFinished) {
                mockTimeLeft = millisUntilFinished;
                if (mockTimerLabel != null) {
                    long seconds = millisUntilFinished / 1000L;
                    mockTimerLabel.setText(String.format(
                        java.util.Locale.US,
                        "الوقت المتبقي: %02d:%02d",
                        seconds / 60, seconds % 60
                    ));
                }
            }

            @Override public void onFinish() {
                mockTimeLeft = 0;
                mockTimer = null;
                qcmResult();
            }
        }.start();
    }

    JSONArray loadQcmBank() {
        try {
            InputStream in = getAssets().open("content/qcm_questions.json");
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            in.close();
            JSONObject data = new JSONObject(
                new String(out.toByteArray(), StandardCharsets.UTF_8));
            return data.optJSONArray("questions") == null
                ? new JSONArray() : data.optJSONArray("questions");
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    void qcmStart() {
        if (selectedStream == null) {
            qcmStreams();
        } else {
            qcmSubjects();
        }
    }

    void qcmStreams() {
        base("اختيار الشعبة للاختبار");
        hero("ابدأ تدريبك", "اختر شعبتك للوصول إلى الأسئلة المناسبة");
        heading("1 • الشعبة الدراسية", "حدد مسارك الدراسي");

        JSONArray list = catalog.optJSONArray("streams");
        if (list == null || list.length() == 0) {
            card("الشعب غير متوفرة", "تعذر تحميل قائمة الشعب حالياً",
                    "⚠️", () -> {});
        } else {
            for (int i = 0; i < list.length(); i++) {
                final JSONObject item = list.optJSONObject(i);
                if (item == null) continue;
                card(item.optString("name"), "متابعة إلى التخصص والمواد",
                        "🎓", () -> {
                    selectedStream = item;
                    stream = item.optString("name");
                    selectedSpecialty = "";
                    qcmSpecialties(item);
                });
            }
        }
        button("العودة إلى التدريب", () -> trainingHome());
    }

    void qcmSpecialties(JSONObject item) {
        JSONArray specialties = item.optJSONArray("specialties");
        if (specialties == null || specialties.length() == 0) {
            qcmSubjects();
            return;
        }

        base("اختيار التخصص");
        hero("تخصصات الشعبة", stream);
        heading("2 • اختر تخصصك", "حتى تظهر لك المواد الصحيحة");

        for (int i = 0; i < specialties.length(); i++) {
            final String specialty = specialties.optString(i);
            card(specialty, "عرض مواد هذا التخصص", "📘", () -> {
                selectedSpecialty = specialty;
                stream = item.optString("name") + " — " + specialty;
                selectedStream = item;
                qcmSubjects();
            });
        }
        button("العودة إلى الشعب", () -> qcmStreams());
    }

    String qcmSubjectName(JSONObject subject) {
        String name = subject.optString("name", "");
        if (name.equals("التكنولوجيا") && !selectedSpecialty.isEmpty())
            name += " — " + selectedSpecialty;
        if (name.equals("اللغة الأجنبية الثالثة") && !selectedSpecialty.isEmpty())
            name = "اللغة " + selectedSpecialty;
        return name;
    }

    void qcmSubjects() {
        base("مواد الاختبار");
        hero("اختر المادة", stream);
        heading("3 • المواد الدراسية", "المعامل ظاهر بجانب كل مادة");

        JSONArray list = selectedStream == null ? null :
            selectedStream.optJSONArray("subjects");

        if (list == null || list.length() == 0) {
            card("المواد غير متوفرة",
                    "تحقق من بيانات الشعبة وحاول لاحقاً",
                    "⚠️", () -> {});
        } else {
            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.optJSONObject(i);
                if (item == null) continue;
                String name = qcmSubjectName(item);
                if (item.optBoolean("optional", false))
                    name += " (اختيارية)";
                final String chosen = name;
                card(chosen, "المعامل: " + item.optInt("coefficient", 0),
                    "📝", () -> qcmLessons(chosen));
            }
        }
        button("تغيير الشعبة", () -> qcmStreams());
        button("العودة إلى التدريب", () -> trainingHome());
    }

    void qcmLessons(String subject) {
        qcmSubject = subject;
        base(mockMode ? "دروس المحاكاة" :
            exerciseMode ? "تمارين حسب الدروس" : "دروس الاختبار");

        hero(subject, mockMode ?
            "اختر درساً أو ابدأ محاكاة أسئلة المادة" :
            "اختر الدرس الذي تريد التدرب فيه");
        heading("4 • اختر نطاق التدريب",
                "يمكنك اختيار درس محدد أو جميع أسئلة المادة");

        JSONArray bank = loadQcmBank();
        java.util.LinkedHashSet<String> lessons =
            new java.util.LinkedHashSet<>();
        String streamId = selectedStream == null ? "" :
            selectedStream.optString("id", "");

        for (int i = 0; i < bank.length(); i++) {
            JSONObject q = bank.optJSONObject(i);
            if (q == null) continue;
            if (streamId.equals(q.optString("streamId")) &&
                subject.equals(q.optString("subject"))) {
                String lesson = q.optString("lesson", "عام");
                if (!lesson.trim().isEmpty()) lessons.add(lesson);
            }
        }

        if (lessons.isEmpty()) {
            card("الأسئلة قيد الإضافة",
                    "لم نضف أسئلة مراجَعة لهذه المادة بعد.",
                    "📚", () -> {});
        } else {
            card(mockMode ? "محاكاة كل أسئلة المادة" : "جميع دروس المادة",
                "عدد الأسئلة المتاحة: " + countSubjectQuestions(subject),
                "📝", () -> qcmBegin(subject, ""));

            for (String lesson : lessons) {
                card(lesson,
                    mockMode ? "محاكاة تدريبية لهذا الدرس" :
                    exerciseMode ? "تمارين مع التصحيح والتفسير" :
                    "ابدأ اختبار هذا الدرس",
                    "📖", () -> qcmBegin(subject, lesson));
            }
        }

        button("العودة إلى المواد", () -> qcmSubjects());
        button("العودة إلى التدريب", () -> trainingHome());
    }

    int countSubjectQuestions(String subject) {
        int count = 0;
        String streamId = selectedStream == null ? "" :
            selectedStream.optString("id", "");
        JSONArray bank = loadQcmBank();
        for (int i = 0; i < bank.length(); i++) {
            JSONObject q = bank.optJSONObject(i);
            if (q != null &&
                streamId.equals(q.optString("streamId")) &&
                subject.equals(q.optString("subject"))) count++;
        }
        return count;
    }

    void qcmBegin(String subject, String lesson) {
        stopMockTimer();
        mockTimerLabel = null;
        qcmSubject = subject;
        qcmLesson = lesson;
        qcmSession = new JSONArray();
        qcmIndex = 0;
        qcmCorrect = 0;
        String streamId = selectedStream == null ? "" :
            selectedStream.optString("id", "");
        JSONArray bank = loadQcmBank();
        for (int i = 0; i < bank.length(); i++) {
            JSONObject q = bank.optJSONObject(i);
            if (q == null) continue;
            if (streamId.equals(q.optString("streamId")) &&
                subject.equals(q.optString("subject")) &&
                (lesson.isEmpty() || lesson.equals(q.optString("lesson")))) {
                qcmSession.put(q);
            }
        }
        if (qcmSession.length() == 0) {
            qcmLessons(subject);
            return;
        }
        mockAnswers = new int[qcmSession.length()];
        java.util.Arrays.fill(mockAnswers, -1);
        if (mockMode) {
            mockDurationPage();
            return;
        }
        qcmQuestion();
    }

    void qcmQuestion() {
        qcmAnswered = false;
        if (qcmIndex >= qcmSession.length()) {
            qcmResult();
            return;
        }

        JSONObject q = qcmSession.optJSONObject(qcmIndex);
        if (q == null) {
            qcmIndex++;
            qcmQuestion();
            return;
        }

        base(mockMode ? "محاكاة البكالوريا التدريبية" :
            exerciseMode ? "تمارين حسب الدروس" : "اختبار QCM");

        int number = qcmIndex + 1;
        int total = qcmSession.length();
        hero(qcmSubject, "السؤال " + number + " من " + total);

        TextView progress = label(
            "التقدم: " + number + " / " + total,
            13, muted, Gravity.CENTER);
        content.addView(progress);

        if (mockMode) {
            long secondsLeft = mockTimeLeft / 1000L;
            String timeText = String.format(java.util.Locale.US,
                "الوقت المتبقي: %02d:%02d",
                secondsLeft / 60, secondsLeft % 60);
            mockTimerLabel = label(timeText, 17, gold, Gravity.CENTER);
            mockTimerLabel.setTypeface(null, Typeface.BOLD);
            mockTimerLabel.setPadding(12, 12, 12, 12);
            mockTimerLabel.setBackground(bg(navy2, 14));
            content.addView(mockTimerLabel);
        }

        heading(q.optString("lesson", qcmLesson),
            "اقرأ السؤال جيداً ثم اختر إجابة واحدة");

        TextView question = label(q.optString("question"),
            18, ink, Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        question.setPadding(18, 22, 18, 22);
        question.setBackground(bg(navy2, 18));
        content.addView(question);

        heading("الاختيارات", "اضغط على الإجابة التي تراها صحيحة");

        JSONArray options = q.optJSONArray("options");
        if (options == null || options.length() < 2) {
            card("سؤال غير مكتمل",
                "سيتم تجاوزه بعد مراجعة بنك الأسئلة.",
                "⚠️", () -> {
                    qcmIndex++;
                    qcmQuestion();
                });
            return;
        }

        String[] letters = {"أ", "ب", "ج", "د", "هـ", "و"};
        for (int i = 0; i < options.length(); i++) {
            final int selected = i;
            String letter = i < letters.length ? letters[i] :
                String.valueOf(i + 1);
            card("الخيار " + letter, options.optString(i),
                "◉", () -> qcmAnswer(selected));
        }

        if (mockMode) {
            button("تسليم المحاكاة وإنهاء الاختبار",
                () -> qcmResult());
        }
    }

    void qcmAnswer(int selected) {
        if (qcmAnswered) return;
        JSONObject q = qcmSession.optJSONObject(qcmIndex);
        if (q == null) return;
        qcmAnswered = true;

        if (mockMode) {
            if (qcmIndex >= 0 && qcmIndex < mockAnswers.length)
                mockAnswers[qcmIndex] = selected;
            qcmIndex++;
            qcmQuestion();
            return;
        }

        qcmLastCorrect = selected == q.optInt("answer", -1);
        if (qcmLastCorrect) qcmCorrect++;
        qcmFeedback(q);
    }

    void qcmFeedback(JSONObject q) {
        base(exerciseMode ? "حل التمرين" : "تصحيح الإجابة");

        hero(qcmLastCorrect ? "إجابة صحيحة ✓" : "حاول مرة أخرى",
            "تصحيح السؤال " + (qcmIndex + 1) +
            " من " + qcmSession.length());

        JSONArray options = q.optJSONArray("options");
        int answer = q.optInt("answer", -1);

        if (options != null && answer >= 0 &&
            answer < options.length()) {
            heading("الإجابة الصحيحة", null);
            card(options.optString(answer),
                "هذه هي الإجابة المعتمدة في التصحيح",
                "✓", () -> {});
        }

        heading("التفسير", "افهم سبب صحة الإجابة");
        TextView explanation = label(
            q.optString("explanation",
                "لا يوجد تفسير مضاف لهذا السؤال."),
            15, ink, Gravity.RIGHT);
        explanation.setPadding(16, 18, 16, 18);
        explanation.setBackground(bg(navy2, 16));
        content.addView(explanation);

        button("السؤال التالي", () -> {
            qcmIndex++;
            qcmQuestion();
        });
    }

    void qcmResult() {
        if (mockMode) {
            mockResult();
            return;
        }

        int total = qcmSession.length();
        double mark = total == 0 ? 0 :
            (qcmCorrect * 20.0 / total);
        String result = String.format(
            java.util.Locale.US, "%.2f", mark);

        String record = stream + " | " + qcmSubject + " | " +
            (qcmLesson.isEmpty() ? "كل الدروس" : qcmLesson) +
            " | " + qcmCorrect + "/" + total + " | " +
            result + "/20";

        android.content.SharedPreferences prefs =
            getSharedPreferences("qcm_progress", MODE_PRIVATE);
        String old = prefs.getString("history", "");
        prefs.edit().putString("history",
            record + (old.isEmpty() ? "" : "\n" + old)).apply();

        base("نتيجة الاختبار");
        hero("انتهى الاختبار بنجاح", qcmSubject);

        heading("نتيجتك النهائية", "علامتك محسوبة على 20");
        card("العلامة", result + " / 20", "🏆", () -> {});
        card("الإجابات الصحيحة",
            qcmCorrect + " من " + total, "✓", () -> {});
        card("الإجابات الخاطئة",
            (total - qcmCorrect) + " من " + total,
            "✦", () -> {});

        heading("ماذا تريد أن تفعل الآن؟", null);
        button("إعادة الاختبار",
            () -> qcmBegin(qcmSubject, qcmLesson));
        button("اختيار مادة أخرى", () -> qcmSubjects());
        button("سجل التقدم", () -> qcmHistory());
        button("الرئيسية", () -> home());
    }

    void mockResult() {
        stopMockTimer();
        mockTimerLabel = null;

        int total = qcmSession.length();
        int correct = 0;
        int answered = 0;

        for (int i = 0; i < total; i++) {
            JSONObject q = qcmSession.optJSONObject(i);
            int selected = i < mockAnswers.length ?
                mockAnswers[i] : -1;
            if (selected >= 0) answered++;
            if (q != null && selected == q.optInt("answer", -2))
                correct++;
        }

        double mark = total == 0 ? 0 : correct * 20.0 / total;
        String result = String.format(
            java.util.Locale.US, "%.2f", mark);

        String record = stream + " | " + qcmSubject + " | " +
            (qcmLesson.isEmpty() ? "كل الدروس" : qcmLesson) +
            " | " + correct + "/" + total + " | " + result + "/20";

        android.content.SharedPreferences prefs =
            getSharedPreferences("mock_progress", MODE_PRIVATE);
        String old = prefs.getString("history", "");
        prefs.edit().putString("history",
            record + (old.isEmpty() ? "" : "\n" + old)).apply();

        base("نتيجة المحاكاة التدريبية");
        hero("انتهت المحاكاة", qcmSubject);

        heading("النتيجة النهائية", "علامتك محسوبة على 20");
        card("العلامة", result + " / 20", "🏆", () -> {});
        card("الإجابات الصحيحة",
            correct + " من " + total, "✓", () -> {});
        card("الإجابات الخاطئة",
            (answered - correct) + " من " + total, "✦", () -> {});
        card("الأسئلة غير المجابة",
            (total - answered) + " من " + total, "○", () -> {});

        heading("التصحيح المفصل",
            "راجع إجابتك والإجابة الصحيحة وتفسير كل سؤال");

        for (int i = 0; i < total; i++) {
            JSONObject q = qcmSession.optJSONObject(i);
            if (q == null) continue;

            JSONArray options = q.optJSONArray("options");
            int answer = q.optInt("answer", -1);
            int selected = i < mockAnswers.length ?
                mockAnswers[i] : -1;

            heading("السؤال " + (i + 1),
                q.optString("lesson", "عام"));

            TextView question = label(
                q.optString("question"), 16, ink, Gravity.RIGHT);
            question.setPadding(14, 16, 14, 16);
            question.setBackground(bg(navy2, 14));
            content.addView(question);

            if (selected >= 0 && options != null &&
                selected < options.length()) {
                card("إجابتك",
                    options.optString(selected),
                    selected == answer ? "✓" : "✗", () -> {});
            } else {
                card("إجابتك", "لم تجب عن هذا السؤال",
                    "○", () -> {});
            }

            if (options != null && answer >= 0 &&
                answer < options.length()) {
                card("الإجابة الصحيحة",
                    options.optString(answer), "✓", () -> {});
            }

            TextView explanation = label(
                q.optString("explanation",
                    "لا يوجد تفسير مضاف لهذا السؤال."),
                14, ink, Gravity.RIGHT);
            explanation.setPadding(14, 14, 14, 14);
            explanation.setBackground(bg(navy2, 14));
            content.addView(explanation);
        }

        heading("الخطوة التالية", null);
        button("إعادة المحاكاة",
            () -> qcmBegin(qcmSubject, qcmLesson));
        button("اختيار مادة أخرى", () -> qcmSubjects());
        button("العودة إلى التدريب", () -> trainingHome());
        button("الرئيسية", () -> home());
    }

    void qcmHistory() {
        base("سجل التقدم");
        hero("مسيرتك الدراسية", "تابع نتائج اختباراتك ومحاكاة البكالوريا");

        android.content.SharedPreferences qcmPrefs =
            getSharedPreferences("qcm_progress", MODE_PRIVATE);
        android.content.SharedPreferences mockPrefs =
            getSharedPreferences("mock_progress", MODE_PRIVATE);

        String qcmHistory = qcmPrefs.getString("history", "");
        String mockHistory = mockPrefs.getString("history", "");

        heading("نتائج اختبارات QCM", "نتائج التدريبات العادية");

        if (qcmHistory.trim().isEmpty()) {
            card("لا توجد نتائج بعد",
                "أكمل اختباراً لتظهر نتيجتك هنا.",
                "📊", () -> {});
        } else {
            String[] records = qcmHistory.split("\n");
            for (String line : records) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", -1);

                String title = parts.length > 1 ?
                    parts[1].trim() : "اختبار محفوظ";
                String details = parts.length > 0 ?
                    parts[0].trim() : "";

                if (parts.length > 2)
                    details += " • " + parts[2].trim();
                if (parts.length > 3)
                    details += " • " + parts[3].trim();
                if (parts.length > 4)
                    details += " • " + parts[4].trim();

                card(title, details, "📊", () -> {});
            }
        }

        heading("نتائج المحاكاة", "محاكاة الاختبار مع الوقت المحدد");

        if (mockHistory.trim().isEmpty()) {
            card("لا توجد محاكاة محفوظة",
                "ابدأ محاكاة تدريبية لتظهر نتائجها هنا.",
                "⏱️", () -> {});
        } else {
            String[] records = mockHistory.split("\n");
            for (String line : records) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", -1);

                String title = parts.length > 1 ?
                    parts[1].trim() : "محاكاة محفوظة";
                String details = parts.length > 0 ?
                    parts[0].trim() : "";

                if (parts.length > 2)
                    details += " • " + parts[2].trim();
                if (parts.length > 3)
                    details += " • " + parts[3].trim();
                if (parts.length > 4)
                    details += " • " + parts[4].trim();

                card(title, details, "🏆", () -> {});
            }
        }

        button("ابدأ اختباراً جديداً", () -> qcmStart());
        button("العودة إلى التدريب", () -> trainingHome());
        button("الرئيسية", () -> home());
    }

    void trainingPage(String title, String subtitle, String detail) {
        base(title);
        hero(title, subtitle);
        card("ماذا ستجد في هذا القسم؟", detail,
                "✦", () -> {});
        card("حالة التطوير",
                "الواجهة جاهزة، وسيتم تفعيل الأسئلة والتمارين والنتائج تدريجياً.",
                "🚧", () -> {});
        button("العودة إلى الاختبارات والتدريب",
                () -> trainingHome());
        button("الرئيسية", () -> home());
    }


    void archiveHome() {
        base("مواضيع البكالوريا");
        hero("أرشيف البكالوريا", "مواضيع وتصحيحات من 2008 إلى 2026");
        heading("اختر شعبتك", "تصفح مواضيع البكالوريا حسب الشعبة والسنة");

        String[] names = {"علوم تجريبية", "رياضيات", "تقني رياضي",
            "تسيير واقتصاد", "آداب وفلسفة", "لغات أجنبية"};
        String[] icons = {"🧬", "📐", "⚙️", "📊", "📚", "🌍"};

        for (int i = 0; i < names.length; i++) {
            final String selected = names[i];
            card(selected, "عرض السنوات والمواضيع والتصحيحات",
                icons[i], () -> archiveYears(selected));
        }

        button("الرئيسية", () -> home());
    }


    void archiveYears(String chosenStream) {
        base("سنوات البكالوريا");
        hero(chosenStream, "اختر السنة لعرض المواضيع والتصحيحات");
        heading("السنوات المتاحة", "الأحدث أولاً");

        int count = 0;
        for (int year = 2026; year >= 2008; year--) {
            final int selectedYear = year;
            boolean found = false;

            for (int i = 0; i < bacArchive.length(); i++) {
                JSONObject item = bacArchive.optJSONObject(i);
                if (item != null && item.optInt("year") == year &&
                    chosenStream.equals(item.optString("stream"))) {
                    found = true;
                    break;
                }
            }

            if (found) {
                count++;
                card("بكالوريا " + year,
                    "مواضيع المواد والتصحيحات النموذجية",
                    "📅", () -> archiveSubjects(selectedYear, chosenStream));
            }
        }

        if (count == 0) {
            card("لا توجد سنوات متاحة",
                "لم نعثر على أرشيف لهذه الشعبة حالياً.", "📂", () -> {});
        }

        button("العودة إلى الشعب", () -> archiveHome());
    }


    void archiveSubjects(int year, String chosenStream) {
        JSONObject record = null;

        for (int i = 0; i < bacArchive.length(); i++) {
            JSONObject item = bacArchive.optJSONObject(i);
            if (item != null && item.optInt("year") == year &&
                chosenStream.equals(item.optString("stream"))) {
                record = item;
                break;
            }
        }

        base("مواد " + year);
        hero("بكالوريا " + year, chosenStream);

        if (record == null) {
            card("الأرشيف غير متاح",
                "لم نعثر على بيانات هذه السنة.", "⚠️", () -> {});
            button("العودة إلى السنوات",
                () -> archiveYears(chosenStream));
            return;
        }

        JSONArray subjects = record.optJSONArray("subjects");
        heading("مواد الامتحان",
            "اختر مادة لفتح الموضوع والتصحيح أو تحميلهما");

        if (subjects != null && subjects.length() > 0) {
            card("عدد المواد", subjects.length() + " مادة متاحة",
                "📚", () -> {});

            for (int i = 0; i < subjects.length(); i++) {
                JSONObject subject = subjects.optJSONObject(i);
                if (subject == null) continue;
                final JSONObject selected = subject;
                card(subject.optString("name", "مادة"),
                    "الموضوع • التصحيح • تحميل PDF", "📄",
                    () -> archiveSubject(selected, year, chosenStream));
            }

            dividerLine:
            {
                View line = new View(this);
                line.setBackgroundColor(Color.rgb(48, 66, 91));
                LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(-1, 1);
                lp.setMargins(0, 12, 0, 12);
                content.addView(line, lp);
            }

            button("تحميل جميع ملفات سنة " + year,
                () -> confirmDownloadAll(subjects, year));
        } else {
            card("لا توجد مواد",
                "لم تتم إضافة مواد لهذه السنة بعد.", "📂", () -> {});
        }

        button("العودة إلى السنوات",
            () -> archiveYears(chosenStream));
    }

    void confirmDownloadAll(JSONArray subjects, int year) {
        new android.app.AlertDialog.Builder(this)
            .setTitle("تحميل أرشيف سنة " + year)
            .setMessage("سيتم تحميل جميع المواضيع والتصحيحات المتاحة. قد يستهلك ذلك الإنترنت ومساحة التخزين. هل تريد المتابعة؟")
            .setNegativeButton("إلغاء", (d, w) -> d.dismiss())
            .setPositiveButton("تحميل الكل", (d, w) -> downloadAllYear(subjects, year))
            .show();
    }


    String fetchEddirasaCookie(String originalUrl) throws Exception {
        URL firstUrl = new URL(originalUrl);
        if (!"https".equalsIgnoreCase(firstUrl.getProtocol())) {
            throw new Exception("تم رفض رابط تنزيل غير آمن");
        }
        HttpURLConnection first = (HttpURLConnection) firstUrl.openConnection();
        first.setInstanceFollowRedirects(false);
        first.setConnectTimeout(15000);
        first.setReadTimeout(15000);
        first.setRequestMethod("GET");
        int firstCode = first.getResponseCode();
        String redirect = first.getHeaderField("Location");
        first.disconnect();

        if (redirect == null || redirect.isEmpty()) {
            throw new Exception("لم يتم العثور على تحويل Cookie");
        }

        URL secondUrl = new URL(firstUrl, redirect);
        if (!"https".equalsIgnoreCase(secondUrl.getProtocol())) {
            throw new Exception("تم رفض رابط تحويل غير آمن");
        }
        HttpURLConnection second = (HttpURLConnection) secondUrl.openConnection();
        second.setInstanceFollowRedirects(false);
        second.setConnectTimeout(15000);
        second.setReadTimeout(15000);
        second.setRequestMethod("GET");
        second.getResponseCode();

        String setCookie = second.getHeaderField("Set-Cookie");
        second.disconnect();

        if (setCookie == null || setCookie.isEmpty()) {
            throw new Exception("الموقع لم يرسل Cookie");
        }

        return setCookie.split(";", 2)[0].trim();
    }

    long enqueueArchivePdf(DownloadManager manager, String url,
                           String fileName, String title, int year,
                           String cookie) {
        DownloadManager.Request request =
                new DownloadManager.Request(Uri.parse(url));
        request.addRequestHeader("Cookie", cookie);
        request.setTitle("باك في جيب - " + title + " " + year);
        request.setDescription("جارٍ تحميل ملف البكالوريا");
        request.setMimeType("application/pdf");
        request.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS, fileName);
        return manager.enqueue(request);
    }

    boolean waitForArchiveDownload(DownloadManager manager, long id) {
        long deadline = System.currentTimeMillis() + 15L * 60L * 1000L;

        while (System.currentTimeMillis() < deadline) {
            try (Cursor cursor = manager.query(
                    new DownloadManager.Query().setFilterById(id))) {

                if (cursor == null || !cursor.moveToFirst()) {
                    return false;
                }

                int status = cursor.getInt(cursor.getColumnIndexOrThrow(
                        DownloadManager.COLUMN_STATUS));

                if (status == DownloadManager.STATUS_SUCCESSFUL) {
                    return true;
                }

                if (status == DownloadManager.STATUS_FAILED) {
                    return false;
                }

            } catch (Exception e) {
                return false;
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        manager.remove(id);
        return false;
    }

    void downloadAllYear(JSONArray subjects, int year) {
        Toast.makeText(this, "بدأ تجهيز التحميل المتسلسل...",
                Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            int queued = 0;
            int failed = 0;

            try {
                DownloadManager manager = (DownloadManager)
                        getSystemService(DOWNLOAD_SERVICE);

                android.content.SharedPreferences.Editor editor =
                        getSharedPreferences("bac_archive_downloads",
                                MODE_PRIVATE).edit();

                for (int i = 0; i < subjects.length(); i++) {
                    JSONObject subject = subjects.optJSONObject(i);
                    if (subject == null) continue;

                    String name = subject.optString("name", "subject");

                    for (String kind : new String[]{"topic", "correction"}) {
                        String url = subject.optString(kind + "_pdf", "");

                        if (!subject.optBoolean(kind + "_pdf_valid", false)
                                || url.isEmpty()) {
                            failed++;
                            continue;
                        }

                        try {
                            String cookie = fetchEddirasaCookie(url);
                            String key = "bac_" + year + "_" + name + "_" + kind;
                            String fileName = "BAC_" + year + "_" + i
                                    + "_" + kind + ".pdf";

                            long id = enqueueArchivePdf(manager, url,
                                    fileName, name, year, cookie);

                            editor.putLong(key, id);
                            editor.apply();

                            if (waitForArchiveDownload(manager, id)) {
                                queued++;
                            } else {
                                failed++;
                            }

                        } catch (Exception fileError) {
                            failed++;
                        }
                    }
                }

                final int completed = queued;
                final int errors = failed;

                runOnUiThread(() -> Toast.makeText(this,
                        "اكتمل التحميل المتسلسل: " + completed
                                + " ملف. تعذر: " + errors,
                        Toast.LENGTH_LONG).show());

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "تعذر إكمال التحميل: " + e.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    void downloadArchivePdf(String url, String key, int year, String title) {
        Toast.makeText(this, "جارٍ تجهيز ملف PDF...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                String cookie = fetchEddirasaCookie(url);
                DownloadManager manager = (DownloadManager)
                        getSystemService(DOWNLOAD_SERVICE);
                String fileName = "BAC_" + year + "_" + title + "_"
                        + System.currentTimeMillis() + ".pdf";

                long id = enqueueArchivePdf(manager, url, fileName,
                        title, year, cookie);

                getSharedPreferences("bac_archive_downloads", MODE_PRIVATE)
                        .edit().putLong(key, id).apply();

                runOnUiThread(() -> Toast.makeText(this,
                        "بدأ التحميل. ستجد الملف في مجلد Download",
                        Toast.LENGTH_LONG).show());

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "تعذر تجهيز التحميل: " + e.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }


    void archiveSubject(JSONObject subject, int year, String chosenStream) {
        String name = subject.optString("name", "المادة");
        base(name);
        hero("بكالوريا " + year, chosenStream);
        heading("ملفات المادة", "اختر الملف الذي تريد تحميله أو فتحه");

        card("المادة المختارة", name,
            "📘", () -> {});

        heading("1. موضوع البكالوريا", "ملف الأسئلة والتمارين");
        archivePdfButton(subject, "topic", year, "الموضوع");

        heading("2. التصحيح النموذجي", "الإجابة والتصحيح الرسمي");
        archivePdfButton(subject, "correction", year, "التصحيح");

        button("العودة إلى مواد البكالوريا",
            () -> archiveSubjects(year, chosenStream));
    }


    void archivePdfButton(JSONObject subject, String kind, int year, String title) {
        boolean valid = subject.optBoolean(kind + "_pdf_valid", false);
        String url = subject.optString(kind + "_pdf", "");

        if (!valid || url.isEmpty()) {
            card(title + " غير متاح حالياً",
                "لم يتم التحقق من ملف PDF لهذا الجزء بعد.",
                "⚠️", () -> {});
            return;
        }

        String key = "bac_" + year + "_" +
            subject.optString("name") + "_" + kind;

        card(title + " جاهز",
            "يمكنك تحميل الملف أو فتح النسخة المحمّلة.",
            "📄", () -> {});

        button("تحميل " + title + " PDF",
            () -> downloadArchivePdf(url, key, year, title));
        button("فتح " + title + " المحمّل",
            () -> openArchivePdf(key));
    }

    void openArchivePdf(String key) {
        try {
            long id = getSharedPreferences("bac_archive_downloads", MODE_PRIVATE).getLong(key, -1);
            if (id == -1) {
                Toast.makeText(this, "حمّل الملف أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            Uri uri = manager.getUriForDownloadedFile(id);
            if (uri == null) {
                Toast.makeText(this, "التحميل لم يكتمل بعد", Toast.LENGTH_SHORT).show();
                return;
            }
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "لم نجد تطبيقاً لفتح PDF أو لم يكتمل التحميل", Toast.LENGTH_LONG).show();
        }
    }




    void downloadsHome() {
        base("ملفاتي المحمّلة");
        hero("أرشيفك على الهاتف",
            "كل ملفات البكالوريا التي حمّلتها من التطبيق");
        heading("إدارة التنزيلات", "حدّث القائمة لمتابعة آخر الملفات");

        button("تحديث قائمة الملفات", () -> downloadsHome());

        DownloadManager manager =
            (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        int shown = 0;
        int completed = 0;
        int running = 0;
        int failed = 0;

        try (Cursor cursor = manager.query(new DownloadManager.Query())) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow(
                        DownloadManager.COLUMN_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(
                        DownloadManager.COLUMN_TITLE));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow(
                        DownloadManager.COLUMN_DESCRIPTION));

                    boolean isBacFile =
                        (title != null && title.contains("باك في جيب")) ||
                        (description != null &&
                         (description.contains("أرشيف البكالوريا") ||
                          description.contains("تحميل ملف البكالوريا")));

                    if (!isBacFile) continue;

                    int status = cursor.getInt(cursor.getColumnIndexOrThrow(
                        DownloadManager.COLUMN_STATUS));

                    String state;
                    String emoji;

                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        state = "مكتمل • اضغط لفتح PDF";
                        emoji = "✅";
                        completed++;
                    } else if (status == DownloadManager.STATUS_RUNNING) {
                        state = "جارٍ التحميل";
                        emoji = "📥";
                        running++;
                    } else if (status == DownloadManager.STATUS_PENDING ||
                               status == DownloadManager.STATUS_PAUSED) {
                        state = "في الانتظار أو متوقف مؤقتاً";
                        emoji = "⏳";
                        running++;
                    } else {
                        state = "فشل التحميل";
                        emoji = "⚠️";
                        failed++;
                    }

                    final long downloadId = id;
                    final int downloadStatus = status;
                    final String downloadState = state;
                    String displayTitle = title == null || title.isEmpty()
                        ? "ملف بكالوريا" : title;

                    card(displayTitle, state, emoji, () -> {
                        if (downloadStatus == DownloadManager.STATUS_SUCCESSFUL) {
                            openArchivePdfById(downloadId);
                        } else {
                            Toast.makeText(this, downloadState,
                                Toast.LENGTH_LONG).show();
                        }
                    });
                    shown++;
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Toast.makeText(this, "تعذر قراءة سجل التنزيلات",
                Toast.LENGTH_LONG).show();
        }

        heading("ملخص التنزيلات", "حالة الملفات الموجودة في سجل التطبيق");
        card("إجمالي الملفات", shown + " ملف", "📂", () -> {});
        card("ملفات مكتملة", completed + " ملف", "✅", () -> {});
        card("قيد الانتظار أو التحميل", running + " ملف", "📥", () -> {});
        card("ملفات فاشلة", failed + " ملف", "⚠️", () -> {});

        if (shown == 0) {
            card("لا توجد ملفات ظاهرة",
                "حمّل موضوعاً أو تصحيحاً من أرشيف البكالوريا لتظهر الملفات هنا.",
                "📂", () -> archiveHome());
        }

        button("فتح أرشيف البكالوريا", () -> archiveHome());
        button("الرئيسية", () -> home());
    }

    void openArchivePdfById(long id) {
        try {
            DownloadManager manager =
                (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            Uri uri = manager.getUriForDownloadedFile(id);

            if (uri == null) {
                Toast.makeText(this, "التحميل لم يكتمل بعد",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح الملف PDF",
                Toast.LENGTH_LONG).show();
        }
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
        button("العودة إلى الرئيسية", () -> home());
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
