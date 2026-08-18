package BankaProgrami;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Ogrenci (Student Customer) Domain Tests")
class OgrenciTest {

    private Ogrenci ogrenci;

    @BeforeEach
    void setUp() {
        ogrenci = new Ogrenci(
                10,
                "Zeynep",
                "Aydin",
                500,
                "TR550006100511555555555555",
                "4543555555555555",
                "5555",
                "zaydin",
                "ogrenci123",
                "20",
                false,
                0,
                50,
                1,
                3_000,
                "Istanbul Teknik Universitesi",
                150120001,
                true,
                3.75
        );
    }

    @Nested
    @DisplayName("Scholarship (Burs) Logic")
    class ScholarshipTests {

        @Test
        @DisplayName("Eligible GPA (between 3.5 and 4.0) grants 1000 TL scholarship once")
        void scholarship_eligibleGpa_grantsScholarship() {
            assertEquals(1, ogrenci.getBursHakki());
            assertEquals(500, ogrenci.getBakiye());

            boolean granted = ogrenci.bursBasvurusu();

            assertTrue(granted);
            assertEquals(1500, ogrenci.getBakiye());
            assertEquals(0, ogrenci.getBursHakki());

            // Second application is rejected
            boolean secondAttempt = ogrenci.bursBasvurusu();
            assertFalse(secondAttempt);
            assertEquals(1500, ogrenci.getBakiye());
        }

        @Test
        @DisplayName("GPA below 3.5 is rejected for scholarship")
        void scholarship_gpaBelowThreshold_isRejected() {
            ogrenci.setOkulOrtalamasi(3.20);

            boolean granted = ogrenci.bursBasvurusu();

            assertFalse(granted);
            assertEquals(500, ogrenci.getBakiye());
            assertEquals(1, ogrenci.getBursHakki());
        }

        @Test
        @DisplayName("GPA exceeding 4.0 scale is rejected")
        void scholarship_gpaAboveScale_isRejected() {
            ogrenci.setOkulOrtalamasi(4.50);

            boolean granted = ogrenci.bursBasvurusu();

            assertFalse(granted);
            assertEquals(500, ogrenci.getBakiye());
        }
    }

    @Nested
    @DisplayName("Student Discounted Loan")
    class StudentLoanTests {

        @Test
        @DisplayName("Eligible student receives loan with 20% discounted interest rate")
        void studentLoan_eligibleScore_appliesDiscountedRate() {
            ogrenci.setKrediSkoru(50);
            ogrenci.setKredi_Tarihi(2);
            ogrenci.setGelir(5_000);

            boolean success = ogrenci.krediCek(2_000);

            assertTrue(success);
            assertEquals(2500, ogrenci.getBakiye());
            assertTrue(ogrenci.getBorc() > 2_000);
        }

        @Test
        @DisplayName("Zero or negative loan application is rejected")
        void studentLoan_zeroOrNegative_isRejected() {
            assertFalse(ogrenci.krediCek(0));
            assertFalse(ogrenci.krediCek(-500));
            assertEquals(500, ogrenci.getBakiye());
        }
    }
}
