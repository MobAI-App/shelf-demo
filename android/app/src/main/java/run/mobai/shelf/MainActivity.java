package run.mobai.shelf;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Shelf for Android: the same screens and labels as the iOS app. */
public class MainActivity extends Activity {
    private static final int INK = 0xFF141A21, PAPER = 0xFFF5F2ED, GREY = 0xFF6B6F76;

    private record Product(String name, String detail, int price) {}

    private static final Product[] CATALOG = {
        new Product("Ceramic mug", "Stoneware, 350 ml", 18),
        new Product("Canvas tote", "Heavy cotton, natural", 24),
        new Product("Dot notebook", "A5, 160 pages", 12),
        new Product("Cedar candle", "Soy wax, 40 hours", 22),
        new Product("Desk plant", "Pothos in a clay pot", 16),
        new Product("Reading lamp", "Warm LED, dimmable", 39),
    };

    private final Map<Product, Integer> cart = new LinkedHashMap<>();
    private String user = "";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        welcome();
    }

    private void welcome() {
        LinearLayout page = page();
        page.setGravity(Gravity.CENTER);
        page.addView(text("Shelf", 44, INK, true));
        page.addView(text("Small goods for slow mornings.", 16, GREY, false));
        page.addView(button("Sign in", v -> signIn()));
        show(page, false);
    }

    private void signIn() {
        LinearLayout page = page();
        page.addView(text("Sign in", 34, INK, true));
        page.addView(text("Use the email you shop with.", 16, GREY, false));
        EditText email = field("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        page.addView(email);
        page.addView(field("Password", InputType.TYPE_TEXT_VARIATION_PASSWORD));
        page.addView(button("Get started", v -> {
            String name = email.getText().toString().split("@")[0];
            if (name.isEmpty()) return;
            getSystemService(InputMethodManager.class).hideSoftInputFromWindow(v.getWindowToken(), 0);
            user = name.substring(0, 1).toUpperCase(Locale.US) + name.substring(1);
            shop();
        }));
        show(page, false);
    }

    private void shop() {
        LinearLayout page = page();
        page.addView(text("Welcome, " + user, 30, INK, true));
        page.addView(text("New this week", 16, GREY, true));
        for (Product p : CATALOG) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(12), dp(16), dp(12));
            row.setBackground(box(0xFFFFFFFF, INK, 18));
            LinearLayout labels = new LinearLayout(this);
            labels.setOrientation(LinearLayout.VERTICAL);
            labels.addView(text(p.name, 17, INK, true));
            labels.addView(text(p.detail, 14, GREY, false));
            labels.addView(text(price(p.price), 14, INK, true));
            row.addView(labels, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
            if (cart.containsKey(p)) {
                row.addView(text("Added", 15, 0xFF2E9E4F, true));
            } else {
                ImageButton add = new ImageButton(this);
                add.setImageResource(android.R.drawable.ic_input_add);
                add.setBackground(box(INK, INK, 24));
                add.setOnClickListener(v -> { cart.merge(p, 1, Integer::sum); shop(); });
                add.setContentDescription("Add " + p.name + " to cart");
                row.addView(add, new LinearLayout.LayoutParams(dp(48), dp(48)));
            }
            page.addView(row, spaced());
        }
        show(page, true);
    }

    private void cart(boolean placed) {
        LinearLayout page = page();
        page.addView(text("Cart", 34, INK, true));
        if (cart.isEmpty()) {
            page.addView(text(placed ? "Order placed" : "Your cart is empty", 22, INK, true));
            page.addView(text(placed ? "Thanks! We'll email your receipt." : "Add something from the shop.", 16, GREY, false));
        } else {
            int total = 0;
            for (Map.Entry<Product, Integer> line : cart.entrySet()) {
                int sum = line.getKey().price * line.getValue();
                total += sum;
                page.addView(text(line.getKey().name + "  x" + line.getValue() + "   " + price(sum), 17, INK, false));
            }
            page.addView(text("Total", 17, GREY, true));
            page.addView(text(price(total), 24, INK, true));
            page.addView(button("Checkout", v -> { cart.clear(); cart(true); }));
        }
        show(page, true);
    }

    private void show(LinearLayout page, boolean tabs) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(PAPER);
        root.setFitsSystemWindows(true);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(page);
        root.addView(scroll, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        if (tabs) {
            LinearLayout bar = new LinearLayout(this);
            bar.setPadding(dp(12), dp(8), dp(12), dp(8));
            LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, dp(52), 1);
            half.setMargins(dp(6), 0, dp(6), 0);
            bar.addView(button("Shop", v -> shop()), half);
            bar.addView(button("Cart", v -> cart(false)), half);
            root.addView(bar);
        }
        setContentView(root);
    }

    private LinearLayout page() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(24), dp(24), dp(24), dp(24));
        return page;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setPadding(0, dp(4), 0, dp(4));
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    private EditText field(String hint, int variation) {
        EditText v = new EditText(this);
        v.setHint(hint);
        v.setInputType(InputType.TYPE_CLASS_TEXT | variation);
        v.setPadding(dp(14), dp(14), dp(14), dp(14));
        v.setBackground(box(0xFFFFFFFF, 0xFFC4C5C8, 12));
        v.setLayoutParams(spaced());
        return v;
    }

    private Button button(String label, View.OnClickListener tap) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setPadding(0, 0, 0, 0);
        b.setBackground(box(INK, INK, 14));
        b.setOnClickListener(tap);
        LinearLayout.LayoutParams lp = spaced();
        lp.height = dp(54);
        b.setLayoutParams(lp);
        return b;
    }

    private GradientDrawable box(int fill, int line, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setStroke(dp(1), line);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout.LayoutParams spaced() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        return lp;
    }

    private String price(int dollars) {
        return String.format(Locale.US, "$%d.00", dollars);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
