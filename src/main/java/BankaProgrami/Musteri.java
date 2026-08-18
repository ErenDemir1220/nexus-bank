package BankaProgrami;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Musteri {
    public static final int MAX_TRANSACTION_WITHDRAWAL_LIMIT = 5000;

    protected Scanner scanner = new Scanner(System.in);
    protected final List<String> hesapHareketleri = new ArrayList<>();

    private int ID;
    private String Isim;
    private String Soyisim;
    private int bakiye;
    private String Iban;
    private String Kart_Numarasi;
    private String Kart_Sifresi;
    private String Kullanici_Adi;
    private String Sifre;
    private String Yas;
    private boolean Is_Durumu;
    private int Borc;
    private int Kredi_Skoru;
    private int Kredi_Tarihi;
    private int Gelir;
    private double Faiz = 4.55;
    private boolean Dongu = true;

    public Musteri(int ID, String Isim, String Soyisim, int bakiye, String Iban, String Kart_Numarasi,
                   String Kart_Sifresi, String Kullanici_Adi, String Sifre, String Yas, boolean Is_Durumu,
                   int Borc, int Kredi_Skoru, int Kredi_Tarihi, int Gelir) {
        this.ID = ID;
        this.Isim = Isim;
        this.Soyisim = Soyisim;
        this.bakiye = bakiye;
        this.Iban = Iban;
        this.Kart_Numarasi = Kart_Numarasi;
        this.Kart_Sifresi = Kart_Sifresi;
        this.Kullanici_Adi = Kullanici_Adi;
        this.Sifre = Sifre;
        this.Yas = Yas;
        this.Is_Durumu = Is_Durumu;
        this.Borc = Borc;
        this.Kredi_Skoru = Kredi_Skoru;
        this.Kredi_Tarihi = Kredi_Tarihi;
        this.Gelir = Gelir;
    }

    public void hesapHareketiEkleme(String hareket) {
        hesapHareketleri.add(hareket);
    }

    public List<String> getHesapHareketleri() {
        return Collections.unmodifiableList(hesapHareketleri);
    }

    public boolean paraYatir(int yatirilanTutar) {
        if (yatirilanTutar <= 0) {
            System.out.println("Yatırılacak tutar sıfırdan büyük olmalıdır");
            return false;
        }
        bakiye += yatirilanTutar;
        hesapHareketiEkleme("Para yatırma işlemi uygulandı \nYatırılan tutar = " + yatirilanTutar);
        System.out.println("Yeni bakiyeniz = " + bakiye);
        return true;
    }

    public void paraYatir() {
        Dongu = true;
        while (Dongu) {
            System.out.println("Ne kadar para yatırmak istiyorsunuz = ");
            int yatirilanTutar = scanner.nextInt();
            paraYatir(yatirilanTutar);
            System.out.println("Bu menüden çıkmak istiyorsanız lütfen q'ya basınız");
            if (scanner.next().equalsIgnoreCase("q")) {
                Dongu = false;
            }
        }
    }

    public boolean paraCek(int tutar) {
        if (tutar <= 0) {
            System.out.println("Çekilecek tutar sıfırdan büyük olmalıdır");
            return false;
        }
        if (tutar > MAX_TRANSACTION_WITHDRAWAL_LIMIT) {
            System.out.println("Bir işlemde en fazla " + MAX_TRANSACTION_WITHDRAWAL_LIMIT + " TL para çekebilirsiniz");
            return false;
        }
        if (bakiye < tutar) {
            System.out.println("Çekmek istediğiniz tutar kadar paranız bulunmamaktadır.");
            return false;
        }
        bakiye -= tutar;
        hesapHareketiEkleme("Para çekme işlemi uygulandı \nÇekilen tutar = " + tutar);
        System.out.println(tutar + " TL para çekildi \nYeni bakiyeniz = " + bakiye);
        return true;
    }

    public void paraCek() {
        Dongu = true;
        while (Dongu) {
            System.out.println("Hesabınızda bulunan bakiyeniz = " + bakiye);
            System.out.println("Ne kadar para çekmek istiyorsunuz = ");
            int tutar = scanner.nextInt();
            paraCek(tutar);
            System.out.println("Bu menüden çıkmak istiyorsanız lütfen q'ya basınız");
            if (scanner.next().equalsIgnoreCase("q")) {
                Dongu = false;
                System.out.println("Bir üst menüye yönlendiriliyorsunuz");
            }
        }
    }

    public boolean paraYolla(Musteri alici, int gonderilecekTutar) {
        if (alici == null) {
            System.out.println("Alıcı müşteri bulunamadı");
            return false;
        }
        if (this == alici || (this.Iban != null && normalizeIban(this.Iban).equals(normalizeIban(alici.getIban())))) {
            System.out.println("Kendi hesabınıza transfer yapamazsınız");
            return false;
        }
        if (alici.getIban() == null || !ibanKontrol(alici.getIban())) {
            System.out.println("Alıcının geçerli bir IBAN bilgisi yok");
            return false;
        }
        if (gonderilecekTutar <= 0) {
            System.out.println("Gönderilecek tutar sıfırdan büyük olmalıdır");
            return false;
        }
        if (bakiye < gonderilecekTutar) {
            System.out.println("Yetersiz bakiye");
            return false;
        }

        bakiye -= gonderilecekTutar;
        alici.bakiye += gonderilecekTutar;

        this.hesapHareketiEkleme("Para yollama işlemi uygulandı \nYollanan tutar = " + gonderilecekTutar +
                "\nHedef IBAN = " + normalizeIban(alici.getIban()));
        alici.hesapHareketiEkleme("Gelen transfer işlemi uygulandı \nGelen tutar = " + gonderilecekTutar +
                "\nGönderen IBAN = " + normalizeIban(this.Iban));

        System.out.println("Girdiğiniz ibana " + gonderilecekTutar + " tl yollandı");
        System.out.println("Yeni bakiyeniz = " + bakiye);
        return true;
    }

    public boolean paraYolla(String hedefIban, int gonderilecekTutar) {
        if (hedefIban == null || !ibanKontrol(hedefIban)) {
            System.out.println("Geçersiz iban girişi");
            return false;
        }
        if (this.Iban != null && normalizeIban(this.Iban).equals(normalizeIban(hedefIban))) {
            System.out.println("Kendi hesabınıza transfer yapamazsınız");
            return false;
        }
        if (gonderilecekTutar <= 0) {
            System.out.println("Gönderilecek tutar sıfırdan büyük olmalıdır");
            return false;
        }
        if (bakiye < gonderilecekTutar) {
            System.out.println("Yetersiz bakiye");
            return false;
        }

        bakiye -= gonderilecekTutar;
        hesapHareketiEkleme("Para yollama işlemi uygulandı \nYollanan tutar = " + gonderilecekTutar +
                "\nHedef IBAN = " + normalizeIban(hedefIban));
        System.out.println("Girdiğiniz ibana " + gonderilecekTutar + " tl yollandı");
        System.out.println("Yeni bakiyeniz = " + bakiye);
        return true;
    }

    public void paraYolla() {
        Dongu = true;
        while (Dongu) {
            System.out.println("Lütfen para yollamak istediğiniz kullanıcının ibanını giriniz");
            String iban = scanner.nextLine();
            while (!ibanKontrol(iban)) {
                System.out.println("Lütfen geçerli bir iban giriniz");
                iban = scanner.nextLine();
            }
            System.out.println("Lütfen göndermek istediğiniz tutarı giriniz");
            int gonderilecekTutar = scanner.nextInt();
            scanner.nextLine();
            paraYolla(iban, gonderilecekTutar);
            System.out.println("Bu menüden çıkmak istiyorsanız lütfen q'ya basınız");
            if (scanner.next().equalsIgnoreCase("q")) {
                Dongu = false;
                System.out.println("Bir üst menüye yönlendiriliyorsunuz");
            }
        }
    }

    public static String normalizeIban(String iban) {
        if (iban == null) {
            return "";
        }
        return iban.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    public static boolean ibanKontrol(String iban) {
        if (iban == null) {
            System.out.println("Geçersiz iban girişi");
            return false;
        }
        String normalizedIban = normalizeIban(iban);
        boolean valid = normalizedIban.matches("TR\\d{24}");
        if (!valid) {
            System.out.println("Geçersiz iban girişi");
        }
        return valid;
    }

    public void krediSkoruHesaplama(int cekilmekIstenenKredi) {
        if (Kredi_Tarihi > 1) {
            Kredi_Skoru += 25;
        }
        if (cekilmekIstenenKredi > 0 && Gelir > (cekilmekIstenenKredi / 12)) {
            Kredi_Skoru += 20;
        }
        if (Borc > 0) {
            Kredi_Skoru -= 15;
        }
        if (Is_Durumu) {
            Kredi_Skoru += 10;
        }
        if (Kredi_Tarihi > 0) {
            Kredi_Skoru += 15;
        }
    }

    public boolean krediCek(int cekilmekIstenenTutar) {
        if (cekilmekIstenenTutar <= 0) {
            System.out.println("Kredi tutarı sıfırdan büyük olmalıdır");
            return false;
        }
        krediSkoruHesaplama(cekilmekIstenenTutar);
        System.out.println("Bankamızın uyguladığı faiz oranı = " + Faiz);
        int geriOdenecekTutar = (int) Math.ceil(cekilmekIstenenTutar * Faiz);
        System.out.println("Bu faiz oranı ile " + cekilmekIstenenTutar + " tutarı çekerseniz geri ödeyeceğiniz tutar = " + geriOdenecekTutar);

        if (Kredi_Skoru > 60) {
            System.out.println("Kredi çekmenizin önünde herhangi bir engel gözükmüyor. Çekmek istediğiniz kredi tutarı hesabınıza yatırılmıştır");
            bakiye += cekilmekIstenenTutar;
            Borc += geriOdenecekTutar;
            hesapHareketiEkleme("Kredi çekilme işlemi uygulandı \nÇekilen kredi tutarı = " + cekilmekIstenenTutar);
            return true;
        } else {
            System.out.println("Kredi skorunuz yeterli değil. Üzgünüz kredi veremiyoruz size");
            return false;
        }
    }

    public boolean borcOde(int borcOdeme) {
        if (Borc <= 0) {
            System.out.println("Borcunuz bulunmamaktadır");
            return false;
        }
        if (borcOdeme <= 0) {
            System.out.println("Ödenecek borç miktarı sıfırdan büyük olmalıdır");
            return false;
        }
        if (borcOdeme > bakiye) {
            System.out.println("Hesabınızda ödemek istediğiniz miktar kadar nakit bulunmamaktadır.\nLütfen ilk başta para yatırınız");
            return false;
        }
        if (borcOdeme > Borc) {
            borcOdeme = Borc;
        }
        Borc -= borcOdeme;
        bakiye -= borcOdeme;
        System.out.println("Kalan borcunuz = " + Borc);
        System.out.println("Ödediğiniz miktardan sonra kalan hesap bakiyeniz = " + bakiye);
        hesapHareketiEkleme("Borc odeme işlemi uygulandı \nOdenen borc miktarı = " + borcOdeme);
        return true;
    }

    public void borcOdeme() {
        if (Borc > 0) {
            Dongu = true;
            while (Dongu) {
                System.out.println("Güncel borç miktarınız = " + Borc);
                System.out.println("Borcunuzun ne kadarını ödemek isterseniz");
                int borcOdeme = scanner.nextInt();
                borcOde(borcOdeme);
                System.out.println("Bu menüden çıkmak istiyorsanız lütfen q'ya basınız");
                if (scanner.next().equalsIgnoreCase("q")) {
                    Dongu = false;
                    System.out.println("Bir üst menüye yönlendiriliyorsunuz");
                }
            }
        } else {
            System.out.println("Borcunuz bulunmamaktadır");
        }
    }

    public void hesapHareketleriniBastirma() {
        for (String hesapHareketi : hesapHareketleri) {
            System.out.println(hesapHareketi);
        }
    }

    // Getters and Setters
    public double getFaiz() { return Faiz; }
    public void setFaiz(double faiz) { Faiz = faiz; }
    public int getGelir() { return Gelir; }
    public void setGelir(int gelir) { Gelir = gelir; }
    public int getID() { return ID; }
    public void setID(int ID) { this.ID = ID; }
    public int getKredi_Tarihi() { return Kredi_Tarihi; }
    public void setKredi_Tarihi(int kredi_Tarihi) { Kredi_Tarihi = kredi_Tarihi; }
    public int getBorc() { return Borc; }
    public void setBorc(int borc) { Borc = borc; }
    public int getKrediSkoru() { return Kredi_Skoru; }
    public void setKrediSkoru(int krediSkoru) { Kredi_Skoru = krediSkoru; }
    public String getIsim() { return Isim; }
    public void setIsim(String isim) { Isim = isim; }
    public String getSoyisim() { return Soyisim; }
    public void setSoyisim(String soyisim) { Soyisim = soyisim; }
    public int getBakiye() { return bakiye; }
    public void setBakiye(int bakiye) { this.bakiye = bakiye; }
    public String getIban() { return Iban; }
    public void setIban(String iban) { Iban = iban; }
    public String getKart_Numarasi() { return Kart_Numarasi; }
    public void setKart_Numarasi(String kart_Numarasi) { Kart_Numarasi = kart_Numarasi; }
    public String getKart_Sifresi() { return Kart_Sifresi; }
    public void setKart_Sifresi(String kart_Sifresi) { Kart_Sifresi = kart_Sifresi; }
    public String getKullanici_Adi() { return Kullanici_Adi; }
    public void setKullanici_Adi(String kullanici_Adi) { Kullanici_Adi = kullanici_Adi; }
    public String getSifre() { return Sifre; }
    public void setSifre(String sifre) { Sifre = sifre; }
    public String getYas() { return Yas; }
    public void setYas(String yas) { Yas = yas; }
    public boolean isIs_Durumu() { return Is_Durumu; }
    public void setIs_Durumu(boolean is_Durumu) { Is_Durumu = is_Durumu; }
}
