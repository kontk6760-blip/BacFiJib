package dz.bacfijib.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(12, 48, 65));
        getWindow().setNavigationBarColor(Color.rgb(12, 48, 65));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(24, 30, 24, 30);
        root.setBackgroundColor(Color.rgb(245, 248, 250));

        TextView title = new TextView(this);
        title.setText("📚 باك في جيب");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(12, 48, 65));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("طريقك نحو النجاح في شهادة البكالوريا");
        subtitle.setTextSize(17);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        Button start = new Button(this);
        start.setText("ابدأ المراجعة");
        root.addView(start);

        start.setOnClickListener(v -> {
            Toast.makeText(this, "مرحباً بك في باك في جيب", Toast.LENGTH_LONG).show();
        });

        setContentView(root);
    }
}
