package mg.plantenfc;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.DateFormat;
import java.util.Date;

/** Interface native : accueil botanique, lecture NFC et fiche d’arrosage. */
public final class MainActivity extends Activity implements NfcReader.Listener {
    private static final int INK = 0xff203e32;
    private static final int MUTED = 0xff68776b;
    private static final int CREAM = 0xfff7f6ef;
    private PlantDatabase database;
    private NfcReader reader;
    private TextView status, title, advice, last, plantCaption;
    private Button water, writeTag;
    private AlertDialog writeDialog, scanDialog;
    private String scanDialogKey;
    private LinearLayout scanPanel;
    private TextView scanHeading;
    private ScrollView pageScroll;
    private boolean fromNfc;
    private LinearLayout plantCard;
    private String currentId;
    private boolean demoMode;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        database = new PlantDatabase(this);
        getWindow().setStatusBarColor(CREAM);
        getWindow().setNavigationBarColor(CREAM);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        LinearLayout page = column();
        page.setPadding(dp(24), dp(14), dp(24), dp(28));
        page.setBackgroundColor(CREAM);

        LinearLayout masthead = row();
        TextView brand = text("plante.", 28, INK, true);
        brand.setTypeface(Typeface.create("serif", Typeface.BOLD));
        masthead.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView badge = text("NFC", 12, INK, true);
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(12), dp(7), dp(12), dp(7));
        badge.setBackground(surface(0xffe3ebdf, 16));
        masthead.addView(badge);
        page.addView(masthead);
        space(page, 24);
        page.addView(text("UN PEU D’ATTENTION, CHAQUE JOUR", 10, MUTED, true));
        TextView welcome = text("Votre petit coin\nde nature.", 36, INK, false);
        welcome.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        welcome.setLineSpacing(dp(1), 1);
        page.addView(welcome);
        space(page, 10);
        page.addView(text("Un geste près du pot. Un soin pour votre plante.", 14, MUTED, false));
        space(page, 22);

        ImageView hero = new ImageView(this);
        hero.setImageResource(R.drawable.botanical_hero);
        hero.setContentDescription("Basilic et menthe en pots, baignés de lumière naturelle");
        hero.setScaleType(ImageView.ScaleType.CENTER_CROP);
        hero.setBackground(surface(0xffe5eadf, 24));
        hero.setClipToOutline(true);
        page.addView(hero, new LinearLayout.LayoutParams(-1, dp(210)));
        space(page, 18);

        LinearLayout scan = column();
        scanPanel = scan;
        scan.setPadding(dp(18), dp(16), dp(18), dp(16));
        scan.setBackground(surface(0xffe6edde, 18));
        scan.addView(text("LECTEUR NFC", 10, 0xff4e684a, true));
        space(scan, 6);
        scanHeading = text("Prêt à scanner", 19, INK, true);
        scan.addView(scanHeading);
        space(scan, 7);
        status = text("Approchez le téléphone du tag de votre plante.", 13, 0xff4c624d, false);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        scan.addView(status);
        space(scan, 10);
        Button scanHelp = button("Comment scanner un pot ?", false);
        scan.addView(scanHelp, new LinearLayout.LayoutParams(-1, dp(48)));
        scanHelp.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Scanner votre plante")
                .setMessage("1. Activez le NFC et déverrouillez le téléphone.\n\n2. Gardez Plante NFC ouverte et approchez le dos du téléphone du tag du pot.\n\n3. Pour un tag vierge, créez d’abord une plante puis touchez Associer un tag NFC.\n\nUne carte bancaire ou un badge d’accès n’est pas un tag de pot réinscriptible.")
                .setPositiveButton("Compris", null)
                .setNeutralButton("Réglages NFC", (dialog, which) -> {
                    try { startActivity(new android.content.Intent(android.provider.Settings.ACTION_NFC_SETTINGS)); }
                    catch (android.content.ActivityNotFoundException ignored) {
                        Toast.makeText(this, "Ouvrez les paramètres NFC du téléphone.", Toast.LENGTH_LONG).show();
                    }
                }).show());
        page.addView(scan);
        space(page, 16);
        Button add = button("+ Ajouter une plante", true);
        page.addView(add, new LinearLayout.LayoutParams(-1, dp(52)));
        add.setOnClickListener(v -> addPlant());
        space(page, 10);
        Button collection = button("Mes plantes", false);
        page.addView(collection, new LinearLayout.LayoutParams(-1, dp(50)));
        collection.setOnClickListener(v -> choosePlant());
        space(page, 26);

        LinearLayout section = row();
        section.addView(text("Votre plante", 22, INK, true), new LinearLayout.LayoutParams(0, -2, 1));
        plantCaption = text("EN ATTENTE D’UN SCAN", 9, MUTED, true);
        section.addView(plantCaption);
        page.addView(section);
        space(page, 12);
        plantCard = column();
        plantCard.setPadding(dp(20), dp(20), dp(20), dp(20));
        plantCard.setBackground(surface(Color.WHITE, 22));
        title = text("Chaque plante a son rythme.", 26, INK, false);
        title.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        plantCard.addView(title);
        space(plantCard, 10);
        advice = text("Scannez le tag d’un pot pour retrouver ses conseils et son dernier arrosage.", 15, MUTED, false);
        plantCard.addView(advice);
        space(plantCard, 18);
        View divider = new View(this);
        divider.setBackgroundColor(0xffe9ece5);
        plantCard.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
        space(plantCard, 16);
        plantCard.addView(text("DERNIER ARROSAGE", 10, MUTED, true));
        space(plantCard, 6);
        last = text("Votre historique apparaîtra ici.", 16, INK, true);
        plantCard.addView(last);
        space(plantCard, 18);
        water = button("J’ai arrosé ma plante", true);
        water.setEnabled(false);
        water.setAlpha(0.4f);
        plantCard.addView(water, new LinearLayout.LayoutParams(-1, dp(54)));
        water.setOnClickListener(v -> confirmWatering());
        space(plantCard, 10);
        writeTag = button("Associer un tag NFC", false);
        writeTag.setEnabled(false);
        plantCard.addView(writeTag, new LinearLayout.LayoutParams(-1, dp(52)));
        writeTag.setOnClickListener(v -> prepareTag());
        page.addView(plantCard);
        space(page, 24);
        page.addView(text("ENVIE D’ESSAYER ?", 10, MUTED, true));
        space(page, 6);
        page.addView(text("Explorez une fiche sans tag NFC.", 13, MUTED, false));
        space(page, 12);
        LinearLayout demos = row();
        Button basil = button("Basilic · démo", false);
        Button mint = button("Menthe · démo", false);
        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0, dp(50), 1);
        left.setMarginEnd(dp(10));
        demos.addView(basil, left);
        demos.addView(mint, new LinearLayout.LayoutParams(0, dp(50), 1));
        basil.setOnClickListener(v -> openDemo("basilic"));
        mint.setOnClickListener(v -> openDemo("menthe"));
        page.addView(demos);
        space(page, 26);
        TextView footer = text("Cultivez les petits gestes.", 13, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        page.addView(footer);

        ScrollView scroll = new ScrollView(this);
        pageScroll = scroll;
        scroll.setBackgroundColor(CREAM);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.addView(page);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(scroll);
        reader = new NfcReader(this, this);
        if (state != null) {
            demoMode = state.getBoolean("demo");
            fromNfc = state.getBoolean("fromNfc");
            String id = state.getString("plant");
            if (id != null) showPlant(id);
        }
    }

    private void openDemo(String id) {
        demoMode = true;
        fromNfc = false;
        showPlant(id);
        status.setText("Mode démonstration : aucun tag lu. Les arrosages sont enregistrés sur ce téléphone.");
        plantCard.announceForAccessibility("Fiche " + title.getText() + " ouverte en démonstration");
    }

    private void addPlant() {
        LinearLayout form = column();
        form.setPadding(dp(24), dp(8), dp(24), dp(8));
        EditText name = new EditText(this);
        name.setHint("Nom de la plante (ex. : Mon rosier)");
        name.setSingleLine(true);
        name.setTextColor(INK);
        name.setBackgroundTintList(ColorStateList.valueOf(INK));
        name.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().length() > 0) name.setError(null);
            }
            public void afterTextChanged(android.text.Editable text) { }
        });
        name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(80)});
        EditText care = new EditText(this);
        care.setHint("Conseils d’arrosage (facultatif)");
        care.setMinLines(2);
        care.setTextColor(INK);
        care.setBackgroundTintList(ColorStateList.valueOf(INK));
        care.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        care.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(500)});
        form.addView(name);
        form.addView(care);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Une nouvelle plante")
                .setView(scroll)
                .setPositiveButton("Enregistrer", null)
                .setNegativeButton("Annuler", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (name.getText().toString().trim().isEmpty()) { name.setError("Saisissez un nom"); return; }
            try {
                String id = database.create(name.getText().toString(), care.getText().toString());
                demoMode = false;
                fromNfc = false;
                showPlant(id);
                dialog.dismiss();
                new AlertDialog.Builder(this).setTitle("Plante enregistrée")
                        .setMessage("Préparez maintenant son tag, ou retrouvez cette fiche plus tard dans Mes plantes.")
                        .setPositiveButton("Préparer le tag", (d, w) -> prepareTag())
                        .setNegativeButton("Plus tard", null).show();
            } catch (Exception e) {
                name.setError("Enregistrement impossible. Vérifiez les champs et réessayez.");
            }
        }));
        dialog.show();
    }

    private void choosePlant() {
        java.util.List<String[]> plants = database.list();
        String[] names = new String[plants.size()];
        for (int i = 0; i < names.length; i++) names[i] = plants.get(i)[1] + " · " + plants.get(i)[0].substring(0, Math.min(6, plants.get(i)[0].length()));
        new AlertDialog.Builder(this).setTitle("Mes plantes")
                .setItems(names, (d, index) -> {
                    demoMode = false;
                    fromNfc = false;
                    showPlant(plants.get(index)[0]);
                }).setNegativeButton("Fermer", null).show();
    }

    private void prepareTag() {
        final String id = currentId;
        if (id == null) return;
        if (!reader.canWrite()) {
            new AlertDialog.Builder(this).setTitle("NFC indisponible")
                    .setMessage("Activez le NFC sur un téléphone compatible. Votre plante est enregistrée ; vous pourrez associer son tag plus tard.")
                    .setPositiveButton("Compris", null).show();
            return;
        }
        new AlertDialog.Builder(this).setTitle("Associer le tag à " + title.getText())
                .setMessage("Le contenu du prochain tag présenté sera remplacé par l’identifiant de cette plante. Utilisez un tag réinscriptible destiné à ce pot.")
                .setPositiveButton("Continuer", (d, which) -> {
                    writeDialog = new AlertDialog.Builder(this).setTitle("Approchez le tag NFC")
                            .setMessage("Gardez le tag près du téléphone jusqu’au résultat. Une écriture déjà commencée ne peut pas être annulée.")
                            .setNegativeButton("Annuler l’attente", (dialog, w) -> reader.cancelWrite()).create();
                    writeDialog.setOnCancelListener(dialog -> reader.cancelWrite());
                    writeDialog.show();
                    reader.prepareWrite(id);
                    scanFeedback("Prêt à écrire votre tag", "Approchez uniquement le tag du pot à associer.", false);
                }).setNegativeButton("Annuler", null).show();
    }

    private void closeWriteDialog() {
        if (writeDialog != null) { writeDialog.dismiss(); writeDialog = null; }
    }

    @Override public void onWritten(String id) {
        closeWriteDialog();
        demoMode = false;
        fromNfc = false;
        showPlant(id);
        scanFeedback("Tag prêt", "Tag écrit. Éloignez-le puis scannez-le pour retrouver cette plante.", false);
        new AlertDialog.Builder(this).setTitle("Votre tag est prêt")
                .setMessage("Collez-le sur le pot. Pour le vérifier, éloignez le téléphone puis scannez à nouveau le tag.")
                .setPositiveButton("Terminé", null).show();
    }

    private void confirmWatering() {
        // Capturer l’identifiant : un nouveau scan peut arriver pendant la confirmation.
        final String id = currentId;
        if (id == null) return;
        final String name = title.getText().toString();
        new AlertDialog.Builder(this)
                .setTitle("Un peu d’eau pour " + name.toLowerCase() + " ?")
                .setMessage("Confirmez uniquement si vous venez d’arroser cette plante.")
                .setPositiveButton("Oui, j’ai arrosé", (dialog, which) -> {
                    database.water(id);
                    if (id.equals(currentId)) showPlant(id);
                    Toast.makeText(this, "Arrosage enregistré pour " + name, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }
    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        view.setLineSpacing(dp(3), 1);
        return view;
    }
    private GradientDrawable surface(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }
    private Button button(String label, boolean primary) {
        Button view = new Button(this);
        view.setText(label);
        view.setAllCaps(false);
        view.setTextSize(14);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(primary ? Color.WHITE : INK);
        view.setBackgroundTintList(null);
        android.graphics.drawable.RippleDrawable ripple = new android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(0x245e8462), surface(primary ? INK : 0xffe8ecdf, 16), null);
        view.setBackground(ripple);
        view.setPadding(dp(10), dp(8), dp(10), dp(8));
        view.setElevation(0);
        return view;
    }
    private void space(LinearLayout parent, int height) {
        parent.addView(new View(this), new LinearLayout.LayoutParams(1, dp(height)));
    }
    @Override protected void onResume() {
        super.onResume();
        String message = reader.start();
        scanFeedback(reader.canWrite() ? "Prêt à scanner" : "NFC indisponible",
                demoMode ? "Mode démonstration : aucun tag lu. " + message : message, !reader.canWrite());
    }
    @Override protected void onPause() { reader.stop(); closeWriteDialog(); dismissScanResult(); super.onPause(); }
    @Override protected void onDestroy() { database.close(); super.onDestroy(); }
    @Override protected void onSaveInstanceState(Bundle state) {
        state.putString("plant", currentId);
        state.putBoolean("demo", demoMode);
        state.putBoolean("fromNfc", fromNfc);
        super.onSaveInstanceState(state);
    }
    @Override public void onPlant(String id) {
        if (isFinishing() || isDestroyed()) return;
        demoMode = false;
        fromNfc = true;
        dismissScanResult();
        showPlant(id);
        if (currentId == null) {
            String detail = "Le tag a bien été lu, mais sa plante n’est pas enregistrée sur ce téléphone. Les fiches sont stockées localement. Retrouvez le téléphone utilisé à la création, ou créez ici une plante et associez-lui le tag.";
            scanFeedback("Plante introuvable ici", detail, true);
            showScanResult("unknown", "Plante absente de ce téléphone", detail, false);
            return;
        }
        scanFeedback("Plante reconnue", "Tag lu : " + title.getText() + ". Votre fiche est prête.", false);
        plantCard.announceForAccessibility("Tag lu. Fiche de " + title.getText());
        pageScroll.post(() -> pageScroll.smoothScrollTo(0, plantCard.getTop() - dp(16)));
        Toast.makeText(this, "Tag lu : " + title.getText(), Toast.LENGTH_SHORT).show();
    }

    /** Résultat de scan persistant dans la page et lisible sans dépendre de la couleur. */
    private void scanFeedback(String heading, String detail, boolean warning) {
        scanHeading.setText(heading);
        scanHeading.setTextColor(warning ? 0xff7b4619 : INK);
        status.setTextColor(warning ? 0xff694b30 : 0xff4c624d);
        status.setText(detail);
        scanPanel.setBackground(surface(warning ? 0xffffefdb : 0xffe6edde, 18));
    }

    private void dismissScanResult() {
        if (scanDialog != null) { scanDialog.dismiss(); scanDialog = null; }
        scanDialogKey = null;
    }

    private void showScanResult(String key, String heading, String detail, boolean prepare) {
        // Un tag maintenu près du téléphone ne doit pas empiler les fenêtres.
        if (scanDialog != null && scanDialog.isShowing() && key.equals(scanDialogKey)) return;
        dismissScanResult();
        scanDialogKey = key;
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(heading)
                .setMessage(detail)
                .setIcon(android.R.drawable.ic_dialog_info)
                .setPositiveButton(prepare ? "Choisir une plante" : "Compris", (dialog, which) -> {
                    if (prepare) choosePlant();
                });
        if (prepare) builder.setNegativeButton("Plus tard", null);
        scanDialog = builder.create();
        scanDialog.show();
    }

    @Override public void onError(String message) {
        if (isFinishing() || isDestroyed()) return;
        boolean writing = writeDialog != null;
        closeWriteDialog();
        if (writing) {
            scanFeedback("Écriture non confirmée", message, true);
            dismissScanResult();
            scanDialogKey = "write";
            scanDialog = new AlertDialog.Builder(this).setTitle("Tag non confirmé")
                    .setMessage(message).setPositiveButton("Réessayer", (d, w) -> prepareTag())
                    .setNegativeButton("Plus tard", null).create();
            scanDialog.show();
            return;
        }
        boolean incompatible = message.startsWith("Tag incompatible");
        boolean unprepared = message.startsWith("Ce tag ne contient") || message.startsWith("Tag vierge");
        String heading = incompatible ? "Tag détecté, mais incompatible"
                : unprepared ? "Ce tag doit être préparé" : "Lecture non terminée";
        String detail = incompatible
                ? "Le NFC fonctionne : votre téléphone a détecté ce tag. Son contenu ou son format ne convient pas à Plante NFC.\n\nPour votre pot, utilisez un autocollant NFC réinscriptible compatible NDEF, puis associez-le depuis la fiche d’une plante."
                : unprepared
                ? "Le téléphone détecte bien ce tag, mais il ne contient pas encore d’identifiant Plante NFC.\n\nChoisissez une plante, puis touchez Associer un tag NFC pour le préparer."
                : message + "\n\nÉloignez le tag puis approchez-le de nouveau, en gardant le téléphone immobile quelques secondes.";
        scanFeedback(heading, detail, true);
        showScanResult(incompatible ? "incompatible" : unprepared ? "unprepared" : "read", heading, detail, unprepared);
    }
    private void showPlant(String id) {
        String[] plant = database.find(id);
        if (plant == null) {
            currentId = null;
            title.setText("Plante inconnue");
            advice.setText("Ce tag ne correspond pas à une plante enregistrée sur ce téléphone.");
            last.setText("—");
            plantCaption.setText("TAG NON RECONNU");
            writeTag.setEnabled(false);
            water.setEnabled(false);
            water.setAlpha(0.4f);
            status.setText("Plante inconnue : " + id);
            return;
        }
        currentId = id;
        title.setText(plant[0]);
        advice.setText(plant[1]);
        plantCaption.setText(demoMode ? "DÉMONSTRATION" : fromNfc ? "TAG NFC RECONNU" : "FICHE LOCALE");
        writeTag.setEnabled(true);
        water.setEnabled(true);
        water.setAlpha(1);
        long date = database.lastWatering(id);
        last.setText(date == 0 ? "Pas encore d’arrosage" : DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM, DateFormat.SHORT).format(new Date(date)));
        scanFeedback(demoMode ? "Mode démonstration" : "Fiche ouverte",
                demoMode ? "Mode démonstration : aucun tag lu." : "Votre " + plant[0].toLowerCase() + " vous attend.", false);
    }
}
