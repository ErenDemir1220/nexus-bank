package BankaProgrami;

public class Ogrenci extends Musteri {
    private String okulAdi;
    private int okulNumarasi;
    private double okulOrtalamasi;
    private boolean ilDisiOkumaDurumu;
    private int bursHakki = 1;

    public Ogrenci(int ID, String Isim, String Soyisim, int bakiye, String Iban, String Kart_Numarasi,
                   String Kart_Sifresi, String Kullanici_Adi, String Sifre, String Yas, boolean Is_Durumu,
                   int Borc, int Kredi_Skoru, int Kredi_Tarihi, int Gelir, String okulAdi, int okulNumarasi,
                   boolean ilDisiOkumaDurumu, double okulOrtalamasi) {
        super(ID, Isim, Soyisim, bakiye, Iban, Kart_Numarasi, Kart_Sifresi, Kullanici_Adi, Sifre, Yas,
                Is_Durumu, Borc, Kredi_Skoru, Kredi_Tarihi, Gelir);
        this.okulAdi = okulAdi;
        this.okulNumarasi = okulNumarasi;
        this.ilDisiOkumaDurumu = ilDisiOkumaDurumu;
        this.okulOrtalamasi = okulOrtalamasi;
    }

    public String getOkulAdi() {
        return okulAdi;
    }

    public void setOkulAdi(String okulAdi) {
        this.okulAdi = okulAdi;
    }

    public int getOkulNumarasi() {
        return okulNumarasi;
    }

    public void setOkulNumarasi(int okulNumarasi) {
        this.okulNumarasi = okulNumarasi;
    }

    public double getOkulOrtalamasi() {
        return okulOrtalamasi;
    }

    public void setOkulOrtalamasi(double okulOrtalamasi) {
        this.okulOrtalamasi = okulOrtalamasi;
    }

    public boolean isIlDisiOkumaDurumu() {
        return ilDisiOkumaDurumu;
    }

    public void setIlDisiOkumaDurumu(boolean ilDisiOkumaDurumu) {
        this.ilDisiOkumaDurumu = ilDisiOkumaDurumu;
    }

    public int getBursHakki() {
        return bursHakki;
    }

    public void setBursHakki(int bursHakki) {
        this.bursHakki = bursHakki;
    }

    public boolean bursBasvurusu() {
        if (bursHakki > 0) {
            if (okulOrtalamasi >= 3.5 && okulOrtalamasi <= 4.0) {
                System.out.println("Burs kazanmaya hak kazandınız \nHesabınıza burs paranız yatırılıyor");
                setBakiye(getBakiye() + 1000);
                hesapHareketiEkleme("Burs başvurma işlemi uygulandı \nYatırılan burs tutarı = 1000");
                bursHakki--;
                return true;
            } else if (okulOrtalamasi > 4.0) {
                System.out.println("Üzgünüz ama bursiyerlerimiz 4'lük ortalama sistemi ile değerlendiriyoruz ve sizin girdiğiniz ortalama 4'lük ortalama sistemine uygun değil");
                return false;
            } else {
                System.out.println("Üzgünüz ortalamanız yeterli değil");
                return false;
            }
        } else {
            System.out.println("Zaten bir kere burs aldınız bizden ikinci kez alamazsınız");
            return false;
        }
    }

    @Override
    public boolean krediCek(int cekilmekIstenenTutar) {
        if (cekilmekIstenenTutar <= 0) {
            System.out.println("Kredi tutarı sıfırdan büyük olmalıdır");
            return false;
        }
        krediSkoruHesaplama(cekilmekIstenenTutar);
        double indirimliFaiz = (getFaiz() * 80.0) / 100.0;
        int geriOdenecekTutar = (int) Math.ceil(cekilmekIstenenTutar * indirimliFaiz);
        System.out.println("Öğrenci faiz oranı = " + indirimliFaiz);
        System.out.println("Bu faiz oranı ile geri ödenecek tutar = " + geriOdenecekTutar);

        if (getKrediSkoru() > 60) {
            System.out.println("Kredi çekmenizin önünde herhangi bir engel gözükmüyor. Çekmek istediğiniz kredi tutarı hesabınıza yatırılmıştır");
            setBakiye(getBakiye() + cekilmekIstenenTutar);
            setBorc(getBorc() + geriOdenecekTutar);
            hesapHareketiEkleme("Düşük faizli öğrenci kredisi çekilme işlemi uygulandı \nÇekilen kredi tutarı = " + cekilmekIstenenTutar);
            return true;
        } else {
            System.out.println("Kredi skorunuz yeterli değil. Üzgünüz kredi veremiyoruz size");
            return false;
        }
    }
}
