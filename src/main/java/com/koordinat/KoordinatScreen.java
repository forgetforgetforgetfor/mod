package com.koordinat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KoordinatScreen extends Screen {
    private static final int SATIR = 22;
    private static final int UST = 58;

    private final Screen onceki;
    private final List<ButtonWidget> kopyala = new ArrayList<>();
    private TextFieldWidget arama;
    private String aranan = "";
    private int kaydirma = 0;

    public KoordinatScreen(Screen onceki) {
        super(Text.literal("Oyuncu Koordinatlari"));
        this.onceki = onceki;
    }

    private int genislik() { return Math.min(420, width - 20); }
    private int sol() { return (width - genislik()) / 2; }
    private int satirSayisi() { return Math.max(1, (height - UST - 32) / SATIR); }

    @Override
    protected void init() {
        arama = new TextFieldWidget(textRenderer, sol(), 28, genislik(), 20, Text.literal("Ara"));
        arama.setPlaceholder(Text.literal("Oyuncu adi ara..."));
        arama.setText(aranan);
        arama.setChangedListener(s -> { aranan = s; kaydirma = 0; });
        addDrawableChild(arama);
        setInitialFocus(arama);


        kopyala.clear();
        for (int i = 0; i < satirSayisi(); i++) {
            int satir = i;
            ButtonWidget b = ButtonWidget.builder(Text.literal("Kopyala"), x -> kopyalaSatir(satir))
                    .dimensions(sol() + genislik() - 60, UST + i * SATIR, 60, 20).build();
            b.visible = false;
            kopyala.add(addDrawableChild(b));
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), b -> close())
                .dimensions(width / 2 - 50, height - 26, 100, 20).build());
    }

    private List<KoordinatMod.Oyuncu> filtreli() {
        String q = aranan.toLowerCase(Locale.ROOT);
        return KoordinatMod.OYUNCULAR.values().stream()
                .filter(o -> o.ad().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    private void kopyalaSatir(int satir) {
        List<KoordinatMod.Oyuncu> liste = filtreli();
        int i = kaydirma + satir;
        if (i >= liste.size() || client == null || client.world == null) return;
        KoordinatMod.Oyuncu o = liste.get(i);
        String komut = "/tp @s " + o.x() + " " + o.y() + " " + o.z();
        // Baska boyuttaysa dogru dunyaya isinlanacak komutu kopyala
        if (!client.world.getRegistryKey().getValue().toString().equals(o.boyut())) {
            komut = "/execute in " + o.boyut() + " run tp @s " + o.x() + " " + o.y() + " " + o.z();
        }
        client.keyboard.setClipboard(komut);
    }

    private static String boyutAdi(String b) {
        return switch (b) {
            case "minecraft:overworld" -> "Dunya";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "End";
            default -> b;
        };
    }

    private static String yas(long gorulme) {
        long sn = (System.currentTimeMillis() - gorulme) / 1000;
        if (sn < 2) return "";
        return sn < 60 ? " " + sn + "sn once" : " " + sn / 60 + "dk once";
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double yatay, double dikey) {
        int max = Math.max(0, filtreli().size() - satirSayisi());
        kaydirma = Math.max(0, Math.min(max, kaydirma - (int) Math.signum(dikey)));
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        List<KoordinatMod.Oyuncu> liste = filtreli();
        kaydirma = Math.max(0, Math.min(kaydirma, liste.size() - satirSayisi()));
        for (int i = 0; i < kopyala.size(); i++) {
            kopyala.get(i).visible = kaydirma + i < liste.size();
        }

        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);

        for (int i = 0; i < satirSayisi() && kaydirma + i < liste.size(); i++) {
            KoordinatMod.Oyuncu o = liste.get(kaydirma + i);
            int y = UST + i * SATIR + 6;
            String konum = o.x() + " " + o.y() + " " + o.z() + "  (" + boyutAdi(o.boyut()) + ")" + yas(o.gorulme());
            context.drawTextWithShadow(textRenderer, o.ad(), sol(), y, 0xFFFFFFFF);
            context.drawTextWithShadow(textRenderer, konum,
                    sol() + genislik() - 66 - textRenderer.getWidth(konum), y, 0xFFAAAAAA);
        }

        if (liste.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, "Henuz oyuncu gorulmedi", width / 2, UST + 6, 0xFFAAAAAA);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(onceki);
    }
}
