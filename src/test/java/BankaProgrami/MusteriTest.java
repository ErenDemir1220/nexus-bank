package BankaProgrami;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Musteri Domain Logic Tests")
class MusteriTest {

    private Musteri sender;
    private Musteri recipient;

    @BeforeEach
    void setUp() {
        sender = new Musteri(
                1,
                "Eren",
                "Demir",
                10_000,
                "TR330006100511123456789012",
                "4543123456789012",
                "1234",
                "edemir",
                "pass123",
                "25",
                true,
                0,
                50,
                2,
                15_000
        );

        recipient = new Musteri(
                2,
                "Ali",
                "Kaya",
                5_000,
                "TR440006100511987654321098",
                "4543987654321098",
                "4321",
                "akaya",
                "pass456",
                "30",
                true,
                0,
                50,
                2,
                12_000
        );
    }

    @Nested
    @DisplayName("Deposit Operations")
    class DepositTests {

        @Test
        @DisplayName("Positive deposit increases balance and records statement entry")
        void deposit_positiveAmount_increasesBalanceAndLogsStatement() {
            boolean success = sender.paraYatir(2_000);

            assertTrue(success);
            assertEquals(12_000, sender.getBakiye());
            List<String> movements = sender.getHesapHareketleri();
            assertFalse(movements.isEmpty());
            assertTrue(movements.get(movements.size() - 1).contains("2000"));
        }

        @Test
        @DisplayName("Zero or negative deposit is rejected without mutating balance")
        void deposit_zeroOrNegativeAmount_isRejected() {
            assertFalse(sender.paraYatir(0));
            assertEquals(10_000, sender.getBakiye());

            assertFalse(sender.paraYatir(-500));
            assertEquals(10_000, sender.getBakiye());
        }
    }

    @Nested
    @DisplayName("Withdrawal Operations")
    class WithdrawalTests {

        @Test
        @DisplayName("Valid withdrawal decreases balance and records statement")
        void withdraw_validAmount_decreasesBalance() {
            boolean success = sender.paraCek(3_000);

            assertTrue(success);
            assertEquals(7_000, sender.getBakiye());
            List<String> movements = sender.getHesapHareketleri();
            assertTrue(movements.get(movements.size() - 1).contains("3000"));
        }

        @Test
        @DisplayName("Zero or negative withdrawal amount is rejected")
        void withdraw_zeroOrNegative_isRejected() {
            assertFalse(sender.paraCek(0));
            assertFalse(sender.paraCek(-100));
            assertEquals(10_000, sender.getBakiye());
        }

        @Test
        @DisplayName("Withdrawal exceeding balance is rejected")
        void withdraw_insufficientBalance_isRejected() {
            assertFalse(sender.paraCek(15_000));
            assertEquals(10_000, sender.getBakiye());
        }

        @Test
        @DisplayName("Withdrawal exceeding per-transaction limit (5000 TL) is rejected")
        void withdraw_exceedingTransactionLimit_isRejected() {
            assertFalse(sender.paraCek(5_001));
            assertEquals(10_000, sender.getBakiye());

            assertTrue(sender.paraCek(5_000));
            assertEquals(5_000, sender.getBakiye());
        }
    }

    @Nested
    @DisplayName("Transfer Operations")
    class TransferTests {

        @Test
        @DisplayName("Valid transfer between accounts mutates both balances and conserves total")
        void transfer_valid_updatesBothAndConservesTotal() {
            int totalBefore = sender.getBakiye() + recipient.getBakiye();

            boolean success = sender.paraYolla(recipient, 4_000);

            assertTrue(success);
            assertEquals(6_000, sender.getBakiye());
            assertEquals(9_000, recipient.getBakiye());
            assertEquals(totalBefore, sender.getBakiye() + recipient.getBakiye());

            assertFalse(sender.getHesapHareketleri().isEmpty());
            assertFalse(recipient.getHesapHareketleri().isEmpty());
        }

        @Test
        @DisplayName("Zero or negative transfer amount is rejected")
        void transfer_zeroOrNegative_isRejected() {
            assertFalse(sender.paraYolla(recipient, 0));
            assertFalse(sender.paraYolla(recipient, -200));
            assertEquals(10_000, sender.getBakiye());
            assertEquals(5_000, recipient.getBakiye());
        }

        @Test
        @DisplayName("Transfer exceeding sender balance is rejected without partial mutation")
        void transfer_insufficientFunds_doesNotMutateBalances() {
            boolean success = sender.paraYolla(recipient, 20_000);

            assertFalse(success);
            assertEquals(10_000, sender.getBakiye());
            assertEquals(5_000, recipient.getBakiye());
        }

        @Test
        @DisplayName("Self-transfer to own account is rejected")
        void transfer_selfTransfer_isRejected() {
            assertFalse(sender.paraYolla(sender, 1_000));
            assertFalse(sender.paraYolla(sender.getIban(), 1_000));
            assertEquals(10_000, sender.getBakiye());
        }

        @Test
        @DisplayName("Transfer with invalid recipient IBAN is rejected")
        void transfer_invalidRecipientIban_isRejected() {
            recipient.setIban("INVALID_IBAN");
            assertFalse(sender.paraYolla(recipient, 1_000));

            assertFalse(sender.paraYolla("TR1234", 1_000));
            assertFalse(sender.paraYolla((String) null, 1_000));
            assertFalse(sender.paraYolla((Musteri) null, 1_000));
            assertEquals(10_000, sender.getBakiye());
        }
    }

    @Nested
    @DisplayName("Turkish IBAN Format Validation")
    class IbanValidationTests {

        @Test
        @DisplayName("Valid Turkish IBAN with spacing or continuous is accepted")
        void iban_valid_isAccepted() {
            assertTrue(Musteri.ibanKontrol("TR33 0006 1005 1112 3456 7890 12"));
            assertTrue(Musteri.ibanKontrol("TR330006100511123456789012"));
            assertTrue(sender.ibanKontrol(sender.getIban()));
        }

        @Test
        @DisplayName("Invalid country prefix is rejected")
        void iban_invalidPrefix_isRejected() {
            assertFalse(Musteri.ibanKontrol("DE330006100511123456789012"));
            assertFalse(Musteri.ibanKontrol("US330006100511123456789012"));
        }

        @Test
        @DisplayName("Incorrect length is rejected")
        void iban_invalidLength_isRejected() {
            assertFalse(Musteri.ibanKontrol("TR123"));
            assertFalse(Musteri.ibanKontrol("TR330006100511123456789012345"));
        }

        @Test
        @DisplayName("Non-digit body characters are rejected")
        void iban_nonDigitBody_isRejected() {
            assertFalse(Musteri.ibanKontrol("TR33000610051112345678901A"));
            assertFalse(Musteri.ibanKontrol("TR33000610051112345678901#"));
        }

        @Test
        @DisplayName("Null or empty IBAN is rejected")
        void iban_nullOrEmpty_isRejected() {
            assertFalse(Musteri.ibanKontrol(null));
            assertFalse(Musteri.ibanKontrol(""));
            assertFalse(Musteri.ibanKontrol("   "));
        }
    }

    @Nested
    @DisplayName("Debt Payment & Loans")
    class DebtAndLoanTests {

        @Test
        @DisplayName("Valid debt payment reduces debt and balance")
        void debtPayment_valid_reducesDebtAndBalance() {
            sender.setBorc(3_000);
            boolean success = sender.borcOde(1_500);

            assertTrue(success);
            assertEquals(1_500, sender.getBorc());
            assertEquals(8_500, sender.getBakiye());
        }

        @Test
        @DisplayName("Debt payment without existing debt is rejected")
        void debtPayment_noDebt_isRejected() {
            sender.setBorc(0);
            assertFalse(sender.borcOde(500));
            assertEquals(10_000, sender.getBakiye());
        }

        @Test
        @DisplayName("Debt payment exceeding balance is rejected")
        void debtPayment_exceedingBalance_isRejected() {
            sender.setBorc(20_000);
            assertFalse(sender.borcOde(15_000));
            assertEquals(10_000, sender.getBakiye());
            assertEquals(20_000, sender.getBorc());
        }

        @Test
        @DisplayName("Loan application with high credit score grants funds and accumulates debt")
        void loan_qualifyingScore_isApproved() {
            sender.setKrediSkoru(50);
            sender.setKredi_Tarihi(2);
            sender.setGelir(10_000);

            boolean success = sender.krediCek(5_000);

            assertTrue(success);
            assertEquals(15_000, sender.getBakiye());
            assertTrue(sender.getBorc() > 5_000);
        }

        @Test
        @DisplayName("Zero or negative loan application is rejected")
        void loan_zeroOrNegative_isRejected() {
            assertFalse(sender.krediCek(0));
            assertFalse(sender.krediCek(-1_000));
            assertEquals(10_000, sender.getBakiye());
        }
    }
}
