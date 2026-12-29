package com.sarjistasyonu;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Elektrikli Araç Şarj İstasyonu ve Enerji Yönetim Sistemi - Java Swing Arayüzü
 * Mevcut IstasyonYonetimi ve OOP sınıflarını doğrudan kullanarak çalışır.
 */
public class SarjIstasyonuGUI extends JFrame {

    private static final Color BG_LIGHT = new Color(248, 250, 252);
    private static final Color WHITE = Color.WHITE;
    private static final Color NAVY = new Color(15, 23, 42);
    private static final Color TEAL = new Color(13, 148, 136);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_COLOR = new Color(226, 232, 240);

    private final IstasyonYonetimi yonetim;

    // Sekme 1: Üniteler ve Araçlar tabloları
    private DefaultTableModel uniteTableModel;
    private DefaultTableModel aracTableModel;
    private JTable uniteTable;
    private JTable aracTable;

    // Sekme 2: Şarj İşlemleri bileşenleri
    private JComboBox<String> aracCombo;
    private JComboBox<String> uniteCombo;
    private JLabel eksikEnerjiLabel;
    private JTextField kwhField;
    private JCheckBox yogunSaatCheck;
    private JTextField beklemeField;
    private JLabel beklemeLabel;
    private DefaultTableModel aktifTableModel;
    private JTable aktifTable;
    private JTextArea fisArea;

    // Sekme 3: Rapor ve Geçmiş bileşenleri
    private DefaultTableModel gecmisTableModel;
    private JLabel toplamIslemLabel;
    private JLabel toplamEnerjiLabel;
    private JLabel toplamGelirLabel;

    public SarjIstasyonuGUI() {
        this.yonetim = new IstasyonYonetimi();

        setTitle("Elektrikli Araç Şarj İstasyonu ve Enerji Yönetim Sistemi");
        setSize(1120, 700);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_LIGHT);
        setLayout(new BorderLayout());

        add(ustBaslikOlustur(), BorderLayout.NORTH);

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.setFont(new Font("Segoe UI", Font.BOLD, 13));
        sekmeler.setBorder(new EmptyBorder(8, 12, 12, 12));
        sekmeler.addTab("  Üniteler & Araçlar  ", unitelerVeAraclarSekmesi());
        sekmeler.addTab("  Şarj İşlemleri  ", sarjIslemleriSekmesi());
        sekmeler.addTab("  Rapor & Geçmiş  ", raporSekmesi());
        add(sekmeler, BorderLayout.CENTER);

        tumVerileriYenile();
    }

    // ---------- ÜST BAŞLIK ----------
    private JPanel ustBaslikOlustur() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Elektrikli Araç Şarj İstasyonu Yönetim Sistemi");
        title.setForeground(WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel subtitle = new JLabel("NYP I  •  Java Swing GUI  •  OOP & Dosya Kalıcılığı (.txt)");
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);
        return header;
    }

    // ---------- SEKME 1: ÜNİTELER & ARAÇLAR ----------
    private JPanel unitelerVeAraclarSekmesi() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 12));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 6, 6, 6));

        // Üniteler Kartı
        uniteTableModel = saltOkunurModel(new String[]{
                "Ünite Kodu", "Tür", "Güç (kW)", "Durum", "Toplam Aktarılan (kWh)"
        });
        uniteTable = tabloOlustur(uniteTableModel);

        JButton uniteEkleBtn = butonOlustur("Yeni Ünite Ekle", TEAL, WHITE);
        JButton uniteSilBtn = butonOlustur("Seçili Üniteyi Sil", DANGER, WHITE);
        uniteEkleBtn.addActionListener(e -> yeniUniteDiyalogu());
        uniteSilBtn.addActionListener(e -> seciliUniteyiSil());

        panel.add(tabloKartiOlustur("Şarj Üniteleri", uniteTable, uniteEkleBtn, uniteSilBtn));

        // Araçlar Kartı
        aracTableModel = saltOkunurModel(new String[]{
                "Plaka", "Model", "Batarya (kWh)", "Mevcut Şarj (%)", "Gereken Enerji (kWh)"
        });
        aracTable = tabloOlustur(aracTableModel);

        JButton aracEkleBtn = butonOlustur("Yeni Araç Ekle", TEAL, WHITE);
        JButton aracSilBtn = butonOlustur("Seçili Aracı Sil", DANGER, WHITE);
        aracEkleBtn.addActionListener(e -> yeniAracDiyalogu());
        aracSilBtn.addActionListener(e -> seciliAraciSil());

        panel.add(tabloKartiOlustur("Kayıtlı Elektrikli Araçlar", aracTable, aracEkleBtn, aracSilBtn));
        return panel;
    }

    // ---------- SEKME 2: ŞARJ İŞLEMLERİ ----------
    private JPanel sarjIslemleriSekmesi() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 14, 0));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 6, 6, 6));

        // Sol Kart: Şarj Başlat Formu
        JPanel formCard = new JPanel(new BorderLayout(0, 12));
        formCard.setBackground(WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel formTitle = new JLabel("Şarj İşlemi Başlat");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(NAVY);
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 4, 7, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        aracCombo = new JComboBox<>();
        uniteCombo = new JComboBox<>();
        eksikEnerjiLabel = new JLabel("Gereken enerji: -");
        eksikEnerjiLabel.setForeground(TEAL);
        eksikEnerjiLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        kwhField = new JTextField();
        yogunSaatCheck = new JCheckBox("Yoğun (Pik) Saat Tarifesi Uygula");
        yogunSaatCheck.setOpaque(false);

        beklemeLabel = new JLabel("Bekleme Süresi (saat):");
        beklemeField = new JTextField("0");

        aracCombo.addActionListener(e -> eksikEnerjiGuncelle());
        uniteCombo.addActionListener(e -> uniteSecimAyarlariGuncelle());

        satirEkle(formGrid, gbc, 0, "Araç Seç:", aracCombo);
        satirEkle(formGrid, gbc, 1, "Ünite Seç:", uniteCombo);
        satirEkle(formGrid, gbc, 2, "Batarya İhtiyacı:", eksikEnerjiLabel);
        satirEkle(formGrid, gbc, 3, "Yüklenecek Enerji (kWh):", kwhField);
        satirEkle(formGrid, gbc, 4, "Ultra Hızlı Tarife:", yogunSaatCheck);
        satirEkle(formGrid, gbc, 5, beklemeLabel, beklemeField);

        JButton baslatBtn = butonOlustur("Şarjı Başlat (Üniteyi DOLU Yap)", TEAL, WHITE);
        baslatBtn.setPreferredSize(new Dimension(220, 38));
        baslatBtn.addActionListener(e -> sarjBaslatIslem());

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(baslatBtn);

        formCard.add(formGrid, BorderLayout.CENTER);
        formCard.add(btnWrap, BorderLayout.SOUTH);

        // Sağ Panel: Aktif Şarjlar + Fiş Alanı
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 0, 12));
        rightPanel.setOpaque(false);

        aktifTableModel = saltOkunurModel(new String[]{
                "Ünite", "Tür", "Araç Plakası", "Enerji (kWh)", "Yoğun Saat"
        });
        aktifTable = tabloOlustur(aktifTableModel);

        JButton bitirBtn = butonOlustur("Şarjı Bitir / Fiş Kes", NAVY, WHITE);
        bitirBtn.addActionListener(e -> sarjBitirIslem());
        rightPanel.add(tabloKartiOlustur("Devam Eden (DOLU) Şarj İşlemleri", aktifTable, bitirBtn));

        JPanel fisCard = new JPanel(new BorderLayout(0, 8));
        fisCard.setBackground(WHITE);
        fisCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel fisTitle = new JLabel("Son Kesilen İşlem Fişi");
        fisTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        fisTitle.setForeground(NAVY);

        fisArea = new JTextArea();
        fisArea.setEditable(false);
        fisArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        fisArea.setBackground(BG_LIGHT);
        fisArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        fisArea.setText("Henüz bu oturumda fiş kesilmedi.\nAktif bir şarjı bitirdiğinizde fiş detayı burada görünür.");

        fisCard.add(fisTitle, BorderLayout.NORTH);
        fisCard.add(new JScrollPane(fisArea), BorderLayout.CENTER);
        rightPanel.add(fisCard);

        panel.add(formCard);
        panel.add(rightPanel);
        return panel;
    }

    // ---------- SEKME 3: RAPOR & GEÇMİŞ ----------
    private JPanel raporSekmesi() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 6, 6, 6));

        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiPanel.setOpaque(false);

        toplamIslemLabel = new JLabel("0", SwingConstants.CENTER);
        toplamEnerjiLabel = new JLabel("0,00 kWh", SwingConstants.CENTER);
        toplamGelirLabel = new JLabel("0,00 TL", SwingConstants.CENTER);

        kpiPanel.add(kpiKartiOlustur("TOPLAM İŞLEM", toplamIslemLabel, NAVY));
        kpiPanel.add(kpiKartiOlustur("TOPLAM ENERJİ", toplamEnerjiLabel, TEAL));
        kpiPanel.add(kpiKartiOlustur("TOPLAM GELİR", toplamGelirLabel, new Color(2, 132, 199)));

        gecmisTableModel = saltOkunurModel(new String[]{
                "ID", "Plaka", "Model", "Ünite", "Tür", "Enerji (kWh)", "Yoğun Saat", "Tutar (TL)"
        });
        JTable gecmisTable = tabloOlustur(gecmisTableModel);

        JButton yenileBtn = butonOlustur("Tabloyu Yenile", NAVY, WHITE);
        yenileBtn.addActionListener(e -> tumVerileriYenile());

        panel.add(kpiPanel, BorderLayout.NORTH);
        panel.add(tabloKartiOlustur("Geçmiş İşlemler Tablosu (islemler.txt)", gecmisTable, yenileBtn), BorderLayout.CENTER);
        return panel;
    }

    // ---------- OLAY YÖNETİMİ (EVENT HANDLING) ----------
    private void yeniUniteDiyalogu() {
        JComboBox<String> turBox = new JComboBox<>(new String[]{
                "AC Standart (22 kW)", "DC Hızlı (120 kW)", "Ultra Hızlı (300 kW)"
        });
        JTextField kodField = new JTextField();
        JTextField gucField = new JTextField("22");
        JLabel ekstraLabel = new JLabel("Ek Parametre (AC'de gerekmez):");
        JTextField ekstraField = new JTextField("0");
        ekstraField.setEnabled(false);

        turBox.addActionListener(e -> {
            int secim = turBox.getSelectedIndex();
            if (secim == 0) {
                gucField.setText("22");
                ekstraLabel.setText("Ek Parametre (AC'de gerekmez):");
                ekstraField.setText("0");
                ekstraField.setEnabled(false);
            } else if (secim == 1) {
                gucField.setText("120");
                ekstraLabel.setText("Hizmet Çarpanı (en az 1.0):");
                ekstraField.setText("1.25");
                ekstraField.setEnabled(true);
            } else {
                gucField.setText("300");
                ekstraLabel.setText("Yoğun Saat Farkı (TL/kWh):");
                ekstraField.setText("2.50");
                ekstraField.setEnabled(true);
            }
        });

        JPanel dialogPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        dialogPanel.add(new JLabel("Ünite Türü:"));
        dialogPanel.add(turBox);
        dialogPanel.add(new JLabel("Ünite Kodu (örn: AC-02):"));
        dialogPanel.add(kodField);
        dialogPanel.add(new JLabel("Maksimum Güç (kW):"));
        dialogPanel.add(gucField);
        dialogPanel.add(ekstraLabel);
        dialogPanel.add(ekstraField);

        int sonuc = JOptionPane.showConfirmDialog(this, dialogPanel, "Yeni Şarj Ünitesi Ekle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (sonuc != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String kod = kodField.getText().trim().toUpperCase();
            if (kod.isEmpty()) {
                throw new IllegalArgumentException("Ünite kodu boş olamaz.");
            }
            if (yonetim.uniteKoduVarMi(kod)) {
                throw new IllegalArgumentException("Bu ünite kodu zaten kayıtlı.");
            }
            int guc = Integer.parseInt(gucField.getText().trim());
            int tur = turBox.getSelectedIndex();

            if (tur == 0) {
                yonetim.uniteEkle(new ACStandartUnite(kod, guc));
            } else if (tur == 1) {
                double carpan = ondalikCevir(ekstraField.getText());
                yonetim.uniteEkle(new DCHizliUnite(kod, guc, carpan));
            } else {
                double pikFark = ondalikCevir(ekstraField.getText());
                yonetim.uniteEkle(new UltraHizliUnite(kod, guc, pikFark));
            }
            tumVerileriYenile();
            JOptionPane.showMessageDialog(this, kod + " ünitesi eklendi ve kaydedildi.", "Başarılı",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            uyariGoster("Lütfen sayısal alanlara geçerli değerler giriniz.");
        } catch (IllegalArgumentException ex) {
            uyariGoster(ex.getMessage());
        }
    }

    private void yeniAracDiyalogu() {
        JTextField plakaField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField bataryaField = new JTextField("60");
        JTextField yuzdeField = new JTextField("50");

        JPanel dialogPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        dialogPanel.add(new JLabel("Plaka (örn: 34 ABC 123):"));
        dialogPanel.add(plakaField);
        dialogPanel.add(new JLabel("Model (örn: Togg T10X):"));
        dialogPanel.add(modelField);
        dialogPanel.add(new JLabel("Batarya Kapasitesi (kWh):"));
        dialogPanel.add(bataryaField);
        dialogPanel.add(new JLabel("Mevcut Şarj Yüzdesi (0-100):"));
        dialogPanel.add(yuzdeField);

        int sonuc = JOptionPane.showConfirmDialog(this, dialogPanel, "Yeni Elektrikli Araç Ekle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (sonuc != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String plaka = plakaField.getText().trim().toUpperCase();
            if (yonetim.plakaVarMi(plaka)) {
                throw new IllegalArgumentException("Bu plaka zaten sistemde kayıtlı.");
            }
            String model = modelField.getText().trim();
            double kapasite = ondalikCevir(bataryaField.getText());
            int yuzde = Integer.parseInt(yuzdeField.getText().trim());

            yonetim.aracEkle(new ElektrikliArac(plaka, model, kapasite, yuzde));
            tumVerileriYenile();
            JOptionPane.showMessageDialog(this, plaka + " plakalı araç kaydedildi.", "Başarılı",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            uyariGoster("Lütfen kapasite ve şarj yüzdesi alanlarına geçerli sayı giriniz.");
        } catch (IllegalArgumentException ex) {
            uyariGoster(ex.getMessage());
        }
    }

    private void seciliUniteyiSil() {
        int row = uniteTable.getSelectedRow();
        if (row < 0) {
            uyariGoster("Lütfen silmek istediğiniz üniteyi tablodan seçiniz.");
            return;
        }
        SarjUnitesi u = yonetim.getUnite(row);
        if (u.isKullanimdaMi()) {
            uyariGoster("Bu ünite şu an DOLU, önce şarjı bitirmelisiniz!");
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this, u.getUniteKodu() + " ünitesini silmek istiyor musunuz?",
                "Silme Onayı", JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION) {
            yonetim.uniteSil(row);
            tumVerileriYenile();
        }
    }

    private void seciliAraciSil() {
        int row = aracTable.getSelectedRow();
        if (row < 0) {
            uyariGoster("Lütfen silmek istediğiniz aracı tablodan seçiniz.");
            return;
        }
        ElektrikliArac a = yonetim.getArac(row);
        if (yonetim.aracSarjdaMi(a)) {
            uyariGoster("Bu araç şu an şarjda, önce şarjı bitirmelisiniz!");
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this, a.getPlaka() + " plakalı aracı silmek istiyor musunuz?",
                "Silme Onayı", JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION) {
            yonetim.aracSil(row);
            tumVerileriYenile();
        }
    }

    private void sarjBaslatIslem() {
        int aracIdx = aracCombo.getSelectedIndex();
        int uniteIdx = uniteCombo.getSelectedIndex();
        if (aracIdx < 0 || uniteIdx < 0) {
            uyariGoster("Şarj başlatmak için en az bir araç ve bir ünite kayıtlı olmalıdır.");
            return;
        }

        ElektrikliArac arac = yonetim.getArac(aracIdx);
        SarjUnitesi unite = yonetim.getUnite(uniteIdx);

        if (unite.isKullanimdaMi()) {
            uyariGoster("Seçilen ünite şu an DOLU!");
            return;
        }
        if (yonetim.aracSarjdaMi(arac)) {
            uyariGoster("Bu araç zaten başka bir ünitede şarj oluyor!");
            return;
        }
        if (arac.getMevcutSarjYuzdesi() >= 100) {
            uyariGoster("Bu aracın bataryası zaten %100 dolu!");
            return;
        }

        try {
            double kwh = ondalikCevir(kwhField.getText());
            double eksik = arac.eksikEnerjiHesapla();
            if (kwh <= 0) {
                uyariGoster("Yüklenecek enerji 0'dan büyük olmalıdır.");
                return;
            }
            if (kwh > eksik + 0.01) {
                uyariGoster(String.format("Batarya kapasitesini aşamazsınız! En fazla %.2f kWh yükleyebilirsiniz.", eksik));
                return;
            }

            boolean yogun = (unite instanceof UltraHizliUnite) && yogunSaatCheck.isSelected();
            double bekleme = 0.0;
            if (unite instanceof ACStandartUnite) {
                bekleme = ondalikCevir(beklemeField.getText());
                if (bekleme < 0) {
                    uyariGoster("Bekleme süresi negatif olamaz.");
                    return;
                }
            }

            yonetim.sarjBaslat(aracIdx, uniteIdx, kwh, yogun, bekleme);
            tumVerileriYenile();
            JOptionPane.showMessageDialog(this,
                    arac.getPlaka() + " aracı " + unite.getUniteKodu() + " ünitesinde şarja bağlandı (DOLU).",
                    "Şarj Başlatıldı", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            uyariGoster("Lütfen geçerli bir sayı giriniz (örn: 18.5).");
        }
    }

    private void sarjBitirIslem() {
        int row = aktifTable.getSelectedRow();
        if (row < 0) {
            uyariGoster("Lütfen bitirmek istediğiniz aktif şarj işlemini tablodan seçiniz.");
            return;
        }
        SarjIslemi islem = yonetim.sarjBitirVeFisKes(row);
        if (islem != null) {
            fisArea.setText(String.format(
                    "====================================\n"
                    + "          İŞLEM FİŞİ #%d\n"
                    + "====================================\n"
                    + "Araç       : %s (%s)\n"
                    + "Ünite      : %s - %s\n"
                    + "Enerji     : %.2f kWh\n"
                    + "Yoğun Saat : %s\n"
                    + "------------------------------------\n"
                    + "TOPLAM     : %.2f TL\n"
                    + "====================================\n"
                    + "Ünite durumu: BOŞ | Kayıtlar güncellendi.",
                    islem.getIslemId(),
                    islem.getPlaka(), islem.getModel(),
                    islem.getUniteKodu(), islem.getUniteTuru(),
                    islem.getYuklenenKwh(),
                    islem.isYogunSaat() ? "Evet" : "Hayır",
                    islem.getToplamTutar()
            ));
            tumVerileriYenile();
        }
    }

    // ---------- VERİ YENİLEME ----------
    private void tumVerileriYenile() {
        // Üniteler tablosu
        uniteTableModel.setRowCount(0);
        for (SarjUnitesi u : yonetim.getUniteler()) {
            uniteTableModel.addRow(new Object[]{
                    u.getUniteKodu(),
                    u.getUniteTuru(),
                    u.getMaksimumGucKw(),
                    u.isKullanimdaMi() ? "DOLU" : "BOŞ",
                    String.format("%.2f", u.getToplamAktarilanKwh())
            });
        }

        // Araçlar tablosu
        aracTableModel.setRowCount(0);
        for (ElektrikliArac a : yonetim.getAraclar()) {
            aracTableModel.addRow(new Object[]{
                    a.getPlaka(),
                    a.getModel(),
                    String.format("%.1f", a.getBataryaKapasitesiKwh()),
                    "%" + a.getMevcutSarjYuzdesi(),
                    String.format("%.2f", a.eksikEnerjiHesapla())
            });
        }

        // Combobox'lar
        int oncekiArac = aracCombo.getSelectedIndex();
        int oncekiUnite = uniteCombo.getSelectedIndex();
        aracCombo.removeAllItems();
        for (ElektrikliArac a : yonetim.getAraclar()) {
            aracCombo.addItem(a.getPlaka() + " - " + a.getModel() + " (%" + a.getMevcutSarjYuzdesi() + ")");
        }
        uniteCombo.removeAllItems();
        for (SarjUnitesi u : yonetim.getUniteler()) {
            uniteCombo.addItem(u.getUniteKodu() + " - " + u.getUniteTuru() + " [" + (u.isKullanimdaMi() ? "DOLU" : "BOŞ") + "]");
        }
        if (oncekiArac >= 0 && oncekiArac < aracCombo.getItemCount()) aracCombo.setSelectedIndex(oncekiArac);
        if (oncekiUnite >= 0 && oncekiUnite < uniteCombo.getItemCount()) uniteCombo.setSelectedIndex(oncekiUnite);

        eksikEnerjiGuncelle();
        uniteSecimAyarlariGuncelle();

        // Aktif şarjlar tablosu
        aktifTableModel.setRowCount(0);
        ArrayList<SarjUnitesi> aktifUniteler = yonetim.getAktifUniteler();
        for (int i = 0; i < aktifUniteler.size(); i++) {
            SarjUnitesi u = aktifUniteler.get(i);
            ElektrikliArac a = yonetim.getAktifAraclar().get(i);
            double e = yonetim.getAktifEnerjiler().get(i);
            boolean y = yonetim.getAktifYogunSaatler().get(i);
            aktifTableModel.addRow(new Object[]{
                    u.getUniteKodu(), u.getUniteTuru(), a.getPlaka(),
                    String.format("%.2f", e), y ? "Evet" : "Hayır"
            });
        }

        // Geçmiş işlemler ve KPI'lar
        gecmisTableModel.setRowCount(0);
        double toplamEnerji = 0.0;
        double toplamGelir = 0.0;
        for (SarjIslemi islem : yonetim.getIslemler()) {
            gecmisTableModel.addRow(new Object[]{
                    islem.getIslemId(),
                    islem.getPlaka(),
                    islem.getModel(),
                    islem.getUniteKodu(),
                    islem.getUniteTuru(),
                    String.format("%.2f", islem.getYuklenenKwh()),
                    islem.isYogunSaat() ? "Evet" : "Hayır",
                    String.format("%.2f", islem.getToplamTutar())
            });
            toplamEnerji += islem.getYuklenenKwh();
            toplamGelir += islem.getToplamTutar();
        }
        toplamIslemLabel.setText(String.valueOf(yonetim.getIslemler().size()));
        toplamEnerjiLabel.setText(String.format("%.2f kWh", toplamEnerji));
        toplamGelirLabel.setText(String.format("%.2f TL", toplamGelir));
    }

    private void eksikEnerjiGuncelle() {
        int idx = aracCombo.getSelectedIndex();
        if (idx >= 0 && idx < yonetim.getAracSayisi()) {
            double eksik = yonetim.getArac(idx).eksikEnerjiHesapla();
            eksikEnerjiLabel.setText(String.format("%.2f kWh (%%100 dolum için)", eksik));
            kwhField.setText(String.format("%.2f", eksik).replace(",", "."));
        } else {
            eksikEnerjiLabel.setText("-");
        }
    }

    private void uniteSecimAyarlariGuncelle() {
        int idx = uniteCombo.getSelectedIndex();
        boolean ultraMu = false;
        boolean acMi = false;
        if (idx >= 0 && idx < yonetim.getUniteSayisi()) {
            SarjUnitesi u = yonetim.getUnite(idx);
            ultraMu = (u instanceof UltraHizliUnite);
            acMi = (u instanceof ACStandartUnite);
        }
        yogunSaatCheck.setEnabled(ultraMu);
        if (!ultraMu) yogunSaatCheck.setSelected(false);

        beklemeField.setEnabled(acMi);
        beklemeLabel.setEnabled(acMi);
        if (!acMi) beklemeField.setText("0");
    }

    // ---------- YARDIMCI UI METOTLARI ----------
    private DefaultTableModel saltOkunurModel(String[] sutunlar) {
        return new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable tabloOlustur(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(NAVY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(BORDER_COLOR);
        return table;
    }

    private JPanel tabloKartiOlustur(String baslik, JTable table, JButton... butonlar) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel(baslik);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(NAVY);
        top.add(title, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        for (JButton b : butonlar) btnPanel.add(b);
        top.add(btnPanel, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel kpiKartiOlustur(String baslik, JLabel degerLabel, Color renk) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(14, 16, 14, 16)
        ));
        JLabel lbl = new JLabel(baslik, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(TEXT_MUTED);

        degerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        degerLabel.setForeground(renk);

        card.add(lbl, BorderLayout.NORTH);
        card.add(degerLabel, BorderLayout.CENTER);
        return card;
    }

    private JButton butonOlustur(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        return btn;
    }

    private void satirEkle(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component comp) {
        satirEkle(panel, gbc, row, new JLabel(labelText), comp);
    }

    private void satirEkle(JPanel panel, GridBagConstraints gbc, int row, JLabel label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(NAVY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private double ondalikCevir(String metin) {
        return Double.parseDouble(metin.trim().replace(",", "."));
    }

    private void uyariGoster(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SarjIstasyonuGUI().setVisible(true));
    }
}