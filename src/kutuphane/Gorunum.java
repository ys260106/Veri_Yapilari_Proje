package kutuphane;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollBar;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.basic.BasicTableUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.plaf.metal.MetalButtonUI;
import javax.swing.plaf.metal.MetalLookAndFeel;

// Programın genel görünümü: yazı tipi, renkler, butonlar, tablolar ve sekmeler.
// Panellerin koduna dokunmadan, Swing'in UIManager ayarlarıyla bütün programa uygulanır.
// Main'de pencere oluşturulmadan önce bir kere çağrılır: Gorunum.uygula();
public final class Gorunum {

    // renkler
    static final Color ARKA = new Color(0xF1F5F9);        // pencere arka planı
    static final Color BEYAZ = Color.WHITE;
    static final Color CIZGI = new Color(0xD5DCE6);       // kenar çizgileri
    static final Color YAZI = new Color(0x0F172A);        // normal yazı
    static final Color SOLUK = new Color(0x64748B);       // ikinci derece yazı
    static final Color ANA = new Color(0x4F46E5);         // vurgu rengi
    static final Color ANA_KOYU = new Color(0x4338CA);
    static final Color ANA_ACIK = new Color(0xE0E7FF);    // seçili satır
    static final Color KIRMIZI = new Color(0xDC2626);
    static final Color KIRMIZI_KOYU = new Color(0xB91C1C);

    private Gorunum() {
    }

    public static void uygula() {
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            return; // ayarlanamazsa program varsayılan görünümle çalışmaya devam eder
        }

        // yazı tipi: Windows'ta Segoe UI, yoksa varsayılan
        String fontAdi = fontSec();
        FontUIResource normal = new FontUIResource(fontAdi, Font.PLAIN, 13);
        FontUIResource kalin = new FontUIResource(fontAdi, Font.BOLD, 13);
        Object[] anahtarlar = UIManager.getDefaults().keySet().toArray();
        for (int i = 0; i < anahtarlar.length; i++) {
            if (UIManager.get(anahtarlar[i]) instanceof FontUIResource) {
                UIManager.put(anahtarlar[i], normal);
            }
        }

        // genel renkler
        renk("Panel.background", ARKA);
        renk("OptionPane.background", ARKA);
        renk("Label.foreground", YAZI);
        renk("Viewport.background", BEYAZ);
        renk("ScrollPane.background", BEYAZ);
        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createLineBorder(CIZGI)));

        // çerçeveli form başlıkları ("Üye İşlemleri" gibi)
        UIManager.put("TitledBorder.border", new BorderUIResource(new YuvarlakKenar(CIZGI, 12, new Insets(6, 8, 6, 8))));
        UIManager.put("TitledBorder.font", new FontUIResource(fontAdi, Font.BOLD, 13));
        renk("TitledBorder.titleColor", ANA_KOYU);

        // yazı kutuları
        UIManager.put("TextField.border", new BorderUIResource(BorderFactory.createCompoundBorder(
                new YuvarlakKenar(CIZGI, 8, new Insets(1, 1, 1, 1)), BorderFactory.createEmptyBorder(4, 8, 4, 8))));
        renk("TextField.background", BEYAZ);
        renk("TextField.selectionBackground", ANA_ACIK);
        renk("TextField.selectionForeground", YAZI);
        renk("TextField.caretForeground", ANA);

        // açılır liste (Sorgulama sekmesi)
        UIManager.put("ComboBoxUI", DuzListe.class.getName());
        UIManager.put("ComboBox.border", new BorderUIResource(new YuvarlakKenar(CIZGI, 8, new Insets(2, 6, 2, 2))));
        UIManager.put("PopupMenu.border", new BorderUIResource(BorderFactory.createLineBorder(CIZGI)));
        renk("ComboBox.background", BEYAZ);
        renk("ComboBox.selectionBackground", ANA_ACIK);
        renk("ComboBox.selectionForeground", YAZI);
        renk("List.selectionBackground", ANA_ACIK);
        renk("List.selectionForeground", YAZI);

        // tablolar: geniş satır, hafif çizgi, açık mor seçim, hücre içi boşluk, renkli durum yazıları
        UIManager.put("TableUI", DuzTablo.class.getName());
        UIManager.put("Table.scrollPaneBorder", new BorderUIResource(BorderFactory.createLineBorder(CIZGI)));
        renk("Table.background", BEYAZ);
        renk("Table.gridColor", new Color(0xEEF2F6));
        renk("Table.selectionBackground", ANA_ACIK);
        renk("Table.selectionForeground", YAZI);
        UIManager.put("Table.cellNoFocusBorder", new BorderUIResource(BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        UIManager.put("Table.focusCellHighlightBorder", new BorderUIResource(BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        UIManager.put("Table.focusSelectedCellHighlightBorder", new BorderUIResource(BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        renk("TableHeader.background", new Color(0xF8FAFC));
        renk("TableHeader.foreground", SOLUK);
        UIManager.put("TableHeader.font", kalin);
        UIManager.put("TableHeader.cellBorder", new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 1, CIZGI), BorderFactory.createEmptyBorder(6, 8, 6, 8))));

        // butonlar, kaydırma çubukları ve sekmeler bu sınıftaki çizimlerle değiştirilir
        UIManager.put("ButtonUI", DuzButon.class.getName());
        UIManager.put("Button.border", new BorderUIResource(BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        UIManager.put("Button.font", kalin);
        UIManager.put("ScrollBarUI", InceCubuk.class.getName());
        UIManager.put("TabbedPaneUI", DuzSekme.class.getName());
        UIManager.put("TabbedPane.font", kalin);
        renk("TabbedPane.background", BEYAZ);
        renk("TabbedPane.contentAreaColor", ARKA);
        UIManager.put("TabbedPane.contentOpaque", Boolean.TRUE);
        UIManager.put("TabbedPane.tabsOverlapBorder", Boolean.FALSE);

        // ödünç sekmesindeki bölmeler: noktalı çizgi yerine düz boşluk
        UIManager.put("SplitPaneUI", "javax.swing.plaf.basic.BasicSplitPaneUI");
        UIManager.put("SplitPane.border", new BorderUIResource(BorderFactory.createEmptyBorder()));
        UIManager.put("SplitPaneDivider.border", new BorderUIResource(BorderFactory.createEmptyBorder()));
        UIManager.put("SplitPane.dividerSize", 8);
        renk("SplitPane.background", ARKA);

        // mesaj ve onay pencereleri: kenar boşluğu ve yuvarlak renkli simgeler
        UIManager.put("OptionPane.border", new BorderUIResource(BorderFactory.createEmptyBorder(16, 18, 12, 18)));
        UIManager.put("OptionPane.buttonAreaBorder", new BorderUIResource(BorderFactory.createEmptyBorder(14, 0, 0, 0)));
        UIManager.put("OptionPane.errorIcon", new MesajSimgesi(KIRMIZI, "!"));
        UIManager.put("OptionPane.warningIcon", new MesajSimgesi(new Color(0xD97706), "!"));
        UIManager.put("OptionPane.informationIcon", new MesajSimgesi(ANA, "i"));
        UIManager.put("OptionPane.questionIcon", new MesajSimgesi(ANA, "?"));
    }

    private static void renk(String anahtar, Color c) {
        UIManager.put(anahtar, new ColorUIResource(c));
    }

    private static String fontSec() {
        String[] istenen = {"Segoe UI", "Inter", "DejaVu Sans"};
        String[] mevcut = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (int i = 0; i < istenen.length; i++) {
            for (int j = 0; j < mevcut.length; j++) {
                if (mevcut[j].equals(istenen[i])) {
                    return istenen[i];
                }
            }
        }
        return "Dialog";
    }

    private static void yumusat(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    // yuvarlak köşeli ince kenar
    static class YuvarlakKenar extends AbstractBorder implements UIResource {
        private final Color renk;
        private final int yaricap;
        private final Insets bosluk;

        YuvarlakKenar(Color renk, int yaricap, Insets bosluk) {
            this.renk = renk;
            this.yaricap = yaricap;
            this.bosluk = bosluk;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            yumusat(g2);
            g2.setColor(renk);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, w - 1, h - 1, yaricap, yaricap);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(bosluk.top, bosluk.left, bosluk.bottom, bosluk.right);
        }
    }

    // Düz, yuvarlak köşeli buton. Rengi yazısına göre seçilir:
    // "Sil" ve "İptal Et" içerenler kırmızı, "Temizle", "Göster", "Hayır" gibileri beyaz, diğerleri mor.
    public static class DuzButon extends BasicButtonUI {

        private static final int ANA_TUR = 0;
        private static final int IKINCIL = 1;
        private static final int TEHLIKE = 2;

        // sadece programdaki normal butonlar boyanır, açılır listenin ok butonu gibi
        // Swing'in kendi iç butonları eski görünümünde kalır
        public static ComponentUI createUI(JComponent c) {
            String sinif = c.getClass().getName();
            if (c.getClass() == JButton.class || sinif.endsWith("ConstrainedButton")) {
                return new DuzButon();
            }
            return MetalButtonUI.createUI(c);
        }

        @Override
        protected void installDefaults(AbstractButton b) {
            super.installDefaults(b);
            b.setOpaque(false);
            b.setRolloverEnabled(true);
            b.setFocusPainted(false);
        }

        private static int tur(AbstractButton b) {
            String yazi = b.getText() == null ? "" : b.getText();
            if (yazi.contains("Sil") || yazi.contains("İptal Et")) {
                return TEHLIKE;
            }
            if (yazi.contains("Temizle") || yazi.contains("Göster") || yazi.equals("Hayır") || yazi.equals("No")
                    || yazi.equals("İptal") || yazi.equals("Cancel") || yazi.equals("Vazgeç")) {
                return IKINCIL;
            }
            return ANA_TUR;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            Graphics2D g2 = (Graphics2D) g.create();
            yumusat(g2);
            int t = tur(b);
            Color zemin;
            Color kenar = null;
            if (!b.isEnabled()) {
                zemin = new Color(0xEEF2F6);
                kenar = CIZGI;
            } else if (t == IKINCIL) {
                zemin = m.isPressed() ? new Color(0xE2E8F0) : (m.isRollover() ? new Color(0xF8FAFC) : BEYAZ);
                kenar = m.isRollover() ? new Color(0xB8C2D0) : CIZGI;
            } else if (t == TEHLIKE) {
                zemin = m.isPressed() ? new Color(0x991B1B) : (m.isRollover() ? KIRMIZI_KOYU : KIRMIZI);
            } else {
                zemin = m.isPressed() ? new Color(0x3730A3) : (m.isRollover() ? ANA_KOYU : ANA);
            }
            g2.setColor(zemin);
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
            if (kenar != null) {
                g2.setColor(kenar);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
            }
            g2.dispose();
            super.paint(g, c);
        }

        @Override
        protected void paintText(Graphics g, AbstractButton b, Rectangle yer, String yazi) {
            Graphics2D g2 = (Graphics2D) g;
            yumusat(g2);
            FontMetrics fm = g.getFontMetrics(b.getFont());
            if (!b.isEnabled()) {
                g.setColor(new Color(0x94A3B8));
            } else if (tur(b) == IKINCIL) {
                g.setColor(YAZI);
            } else {
                g.setColor(BEYAZ);
            }
            BasicGraphicsUtils.drawStringUnderlineCharAt(g, yazi, b.getDisplayedMnemonicIndex(),
                    yer.x, yer.y + fm.getAscent());
        }

        @Override
        protected void paintButtonPressed(Graphics g, AbstractButton b) {
            // basılı hal paint içinde renkle gösteriliyor
        }

        @Override
        protected void paintFocus(Graphics g, AbstractButton b, Rectangle v, Rectangle t, Rectangle i) {
            // odak çerçevesi çizilmez
        }
    }

    // ince ve oksuz kaydırma çubuğu
    public static class InceCubuk extends BasicScrollBarUI {

        public static ComponentUI createUI(JComponent c) {
            return new InceCubuk();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            int kalinlik = 10;
            if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
                scrollbar.setPreferredSize(new java.awt.Dimension(kalinlik, 10));
            } else {
                scrollbar.setPreferredSize(new java.awt.Dimension(10, kalinlik));
            }
        }

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xCBD5E1);
            trackColor = BEYAZ;
        }

        @Override
        protected JButton createDecreaseButton(int yon) {
            return bosButon();
        }

        @Override
        protected JButton createIncreaseButton(int yon) {
            return bosButon();
        }

        private static JButton bosButon() {
            JButton b = new JButton() {
                @Override
                public void paint(Graphics g) {
                    // görünmez
                }
            };
            java.awt.Dimension sifir = new java.awt.Dimension(0, 0);
            b.setPreferredSize(sifir);
            b.setMinimumSize(sifir);
            b.setMaximumSize(sifir);
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(BEYAZ);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            yumusat(g2);
            g2.setColor(isThumbRollover() ? new Color(0x94A3B8) : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    // tablo: satırlar 28 piksel, çift satırlar hafif gri, durum yazıları renkli etiket
    public static class DuzTablo extends BasicTableUI {

        public static ComponentUI createUI(JComponent c) {
            return new DuzTablo();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            table.setRowHeight(28);
            table.setShowVerticalLines(false);
            table.setIntercellSpacing(new java.awt.Dimension(0, 1));
            table.setDefaultRenderer(Object.class, new DurumHucresi());
            table.setDefaultRenderer(Integer.class, new DurumHucresi());
            table.setDefaultRenderer(Number.class, new DurumHucresi());
        }
    }

    // normal hücre gibi yazar; RAFTA, ODUNCTE, AYRILDI, GECİKMİŞ gibi durumlarda arkasına renkli etiket çizer
    static class DurumHucresi extends DefaultTableCellRenderer {
        private Color etiket = null;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object deger, boolean secili,
                boolean odak, int satir, int sutun) {
            super.getTableCellRendererComponent(t, deger, secili, false, satir, sutun);
            setHorizontalAlignment(LEFT);
            if (!secili) {
                setBackground(satir % 2 == 0 ? BEYAZ : new Color(0xFAFBFD));
            }
            String yazi = deger == null ? "" : deger.toString().trim();
            etiket = null;
            setForeground(YAZI);
            if (yazi.equals("RAFTA")) {
                etiket = new Color(0xDCFCE7);
                setForeground(new Color(0x166534));
            } else if (yazi.equals("ODUNCTE") || yazi.equals("Üyede") || yazi.equals("Ödünçte")) {
                etiket = new Color(0xDBEAFE);
                setForeground(new Color(0x1E40AF));
            } else if (yazi.startsWith("AYRILDI")) {
                etiket = new Color(0xFEF3C7);
                setForeground(new Color(0x92400E));
            } else if (yazi.equals("GECİKMİŞ") || yazi.equals("Gecikmiş")) {
                etiket = new Color(0xFEE2E2);
                setForeground(new Color(0x991B1B));
            } else if (yazi.equalsIgnoreCase("İade edildi")) {
                etiket = new Color(0xF1F5F9);
                setForeground(new Color(0x475569));
            }
            if (etiket != null) {
                setFont(getFont().deriveFont(Font.BOLD, 12f));
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (etiket != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                yumusat(g2);
                FontMetrics fm = g2.getFontMetrics(getFont());
                int w = fm.stringWidth(getText()) + 16;
                int h = fm.getHeight() + 2;
                int x = getInsets().left - 8;
                if (x < 2) {
                    x = 2;
                }
                g2.setColor(etiket);
                g2.fillRoundRect(x, (getHeight() - h) / 2, w, h, h, h);
                g2.dispose();
                setOpaque(false);
                super.paintComponent(g);
                setOpaque(true);
                return;
            }
            super.paintComponent(g);
        }
    }

    // açılır liste: beyaz, yuvarlak kenarlı, sade ok
    public static class DuzListe extends BasicComboBoxUI {

        public static ComponentUI createUI(JComponent c) {
            return new DuzListe();
        }

        @Override
        protected JButton createArrowButton() {
            JButton ok = new JButton() {
                @Override
                public void paint(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    yumusat(g2);
                    g2.setColor(SOLUK);
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int x = getWidth() / 2;
                    int y = getHeight() / 2;
                    g2.drawLine(x - 4, y - 2, x, y + 2);
                    g2.drawLine(x, y + 2, x + 4, y - 2);
                    g2.dispose();
                }
            };
            ok.setBorder(BorderFactory.createEmptyBorder());
            ok.setOpaque(false);
            return ok;
        }

        @Override
        protected javax.swing.plaf.basic.ComboPopup createPopup() {
            javax.swing.plaf.basic.BasicComboPopup p = new javax.swing.plaf.basic.BasicComboPopup(comboBox);
            p.setBorder(BorderFactory.createLineBorder(CIZGI));
            return p;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle sinir, boolean odak) {
            g.setColor(BEYAZ);
            g.fillRect(sinir.x, sinir.y, sinir.width, sinir.height);
        }

        @Override
        protected javax.swing.ListCellRenderer<Object> createRenderer() {
            return new BasicComboBoxRenderer.UIResource() {
                @Override
                public Component getListCellRendererComponent(JList<?> liste, Object deger, int sira,
                        boolean secili, boolean odak) {
                    JLabel l = (JLabel) super.getListCellRendererComponent(liste, deger, sira, secili, odak);
                    l.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                    l.setBackground(secili ? ANA_ACIK : BEYAZ);
                    l.setForeground(YAZI);
                    return l;
                }
            };
        }
    }

    // mesaj pencerelerindeki simge: renkli daire içinde işaret
    static class MesajSimgesi implements Icon, UIResource {
        private final Color renk;
        private final String isaret;

        MesajSimgesi(Color renk, String isaret) {
            this.renk = renk;
            this.isaret = isaret;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            yumusat(g2);
            g2.setColor(renk);
            g2.fillOval(x, y, 32, 32);
            g2.setColor(BEYAZ);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(isaret, x + (32 - fm.stringWidth(isaret)) / 2, y + (32 - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 32;
        }

        @Override
        public int getIconHeight() {
            return 32;
        }
    }

    // düz sekmeler: seçili sekmenin altında mor çizgi, kenarlık yok
    public static class DuzSekme extends BasicTabbedPaneUI {

        public static ComponentUI createUI(JComponent c) {
            return new DuzSekme();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(10, 18, 10, 18);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(6, 10, 0, 10);
            contentBorderInsets = new Insets(10, 10, 10, 10);
        }

        @Override
        protected void paintTabBackground(Graphics g, int yer, int sira, int x, int y, int w, int h, boolean secili) {
            if (sira == getRolloverTab() && !secili) {
                g.setColor(new Color(0xF8FAFC));
                g.fillRect(x, y, w, h);
            }
        }

        @Override
        protected void paintTabBorder(Graphics g, int yer, int sira, int x, int y, int w, int h, boolean secili) {
            if (secili) {
                Graphics2D g2 = (Graphics2D) g.create();
                yumusat(g2);
                g2.setColor(ANA);
                g2.fillRoundRect(x + 8, y + h - 3, w - 16, 3, 3, 3);
                g2.dispose();
            }
        }

        @Override
        protected void paintText(Graphics g, int yer, Font font, FontMetrics fm, int sira, String baslik,
                Rectangle yazi, boolean secili) {
            Graphics2D g2 = (Graphics2D) g;
            yumusat(g2);
            g.setFont(font);
            g.setColor(secili ? ANA_KOYU : SOLUK);
            g.drawString(baslik, yazi.x, yazi.y + fm.getAscent());
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int yer, Rectangle[] sekmeler, int sira,
                Rectangle ikon, Rectangle yazi, boolean secili) {
            // odak çerçevesi çizilmez
        }

        @Override
        protected void paintContentBorder(Graphics g, int yer, int secili) {
            int ust = calculateTabAreaHeight(yer, runCount, maxTabHeight);
            g.setColor(CIZGI);
            g.drawLine(0, ust, tabPane.getWidth(), ust);
        }
    }
}
