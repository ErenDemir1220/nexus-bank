package BankaProgrami;

public class NexusBank {
    public static void main(String[] args) {
        System.out.println("=== Nexus Bank Domain Prototype ===");
        System.out.println("In-memory banking simulation model");

        Musteri musteri = new Musteri(
                101,
                "Ahmet",
                "Yilmaz",
                10_000,
                "TR330006100511123456789012",
                "4543123456789012",
                "1234",
                "ayilmaz",
                "demoPass123",
                "28",
                true,
                0,
                50,
                2,
                15_000
        );

        System.out.println("Customer initialized: " + musteri.getIsim() + " " + musteri.getSoyisim() +
                " | Balance: " + musteri.getBakiye() + " TL");

        musteri.paraYatir(2_500);
        musteri.paraCek(1_000);
        System.out.println("Current balance: " + musteri.getBakiye() + " TL");
    }
}
