package org.zamowienia;

import com.github.nylle.javafixture.Fixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;
import java.util.List;

class DeserializerTest {
    private Fixture fixture;
    private Deserializer.Produkt poprawnyProdukt;

    @BeforeEach
    void setUp() {
        fixture = new Fixture();

        poprawnyProdukt = fixture.build(Deserializer.Produkt.class)
                .with("ilosc", 10)
                .with("jednostkaMiary", "kg")
                .create();
    }
    @Test
    @DisplayName("Test 1: Imie zamawiajacego czy jest puste")
    void getImie_shouldThrowException() {
        Deserializer.Dane order = fixture.build(Deserializer.Dane.class)
                .with("imie", " ")
                .with("produkty", List.of(poprawnyProdukt))
                .create();
        assertThrows(IllegalArgumentException.class, order::validate, "Powinien byc blad dla pustego imienia");
    }

    @Test
    @DisplayName("Test 2: Nazwisko zamawiajacego czy jest puste")
    void getNazwisko_shouldThrowException() {
        Deserializer.Dane order = fixture.build(Deserializer.Dane.class)
                .with("nazwisko", " ")
                .with("produkty", List.of(poprawnyProdukt))
                .create();

        assertThrows(IllegalArgumentException.class, order::validate, "Powinien byc blad dla pustego nazwiska");
    }

    @Test
    @DisplayName("Test 3: Zamowienie ma zero produktow (0)")
    void getProductCount_ifZero_shouldThrowException() {
        Deserializer.Dane order = fixture.build(Deserializer.Dane.class)
                .with("produkty", Collections.emptyList())
                .create();

        assertThrows(IllegalArgumentException.class, order::validate, "Powinien byc blad dla pustego zamowienia");
    }

    @Test
    @DisplayName("Test 4: Zamowienie ma za duzo produktow (10)")
    void getProductCount_ifMoreThanTen_shouldThrowException() {
        List<Deserializer.Produkt> produktTest = Collections.nCopies(10, poprawnyProdukt);
        Deserializer.Dane order = fixture.build(Deserializer.Dane.class)
                .with("produkty", produktTest)
                .create();

        assertThrows(IllegalArgumentException.class, order::validate, "Zamowienie z 10 produktami wyrzucac powinno blad");
    }
    @Test
    @DisplayName("Test 5: Bledna jednostka miary produktu")
    void getJednostkaMiary_ifBledna_shouldThrowException() {
        Deserializer.Produkt Bledna_jednostka = fixture.build(Deserializer.Produkt.class)
                .with("ilosc", 5)
                .with("jednostkaMiary", "l")
                .create();
        Deserializer.Dane order = fixture.build(Deserializer.Dane.class)
                .with("produkty", List.of(Bledna_jednostka))
                .create();

        assertThrows(IllegalArgumentException.class, order::validate, "Bledna jednostka miary powinna wyrzucac blad.");
    }

    @Test
    @DisplayName("Test 6: Waga produktow jest wieksza niz 2 tony")
    void getWeight_ifOverTwoTons_shouldThrowException() {
        Deserializer.Produkt produkt_waga_1 = fixture.build(Deserializer.Produkt.class)
                .with("ilosc", 1)
                .with("jednostkaMiary", "t")
                .create();
        Deserializer.Produkt produkt_waga_2 = fixture.build(Deserializer.Produkt.class)
                .with("ilosc", 1500)
                .with("jednostkaMiary", "kg")
                .create();
        Deserializer.Dane order = fixture.build(Deserializer.Dane.class)
                .with("produkty", List.of(produkt_waga_1, produkt_waga_2))
                .create();

        assertThrows(IllegalArgumentException.class, order::validate, "Waga wynoszaca wiecej niz 2 tony powinna wyrzucic blad");
    }

    @Test
    @DisplayName("Test 7: Ilosc produktow jest niedodatnia")
    void getProductCount_ifLessThanOne_shouldThrowException() {
        Deserializer.Produkt Bledny_produkt = fixture.build(Deserializer.Produkt.class)
                .with("ilosc", 0)
                .with("jednostkaMiary", "kg")
                .create();
        Deserializer.Dane order = fixture.build(Deserializer.Dane.class)
                .with("produkty", List.of(Bledny_produkt))
                .create();

        assertThrows(IllegalArgumentException.class, order::validate, "Ilosc mniejsza od 1 powinna wyrzucac blad");
    }

    @Test
    @DisplayName("Test 8: Generowanie numeru zamowienia czy jest zgodne ze wzorem")
    void getId_ifTheSame_shouldReturnExpectedId() {
        Deserializer.Dane order1 = fixture.build(Deserializer.Dane.class)
                .with("imie", "Jan")
                .with("nazwisko", "Kowalski")
                .with("email", "jankowalski@gmail.com")
                .with("numerTelefonu", "123456789")
                .create();
        Deserializer.Dane order2 = fixture.build(Deserializer.Dane.class)
                .with("imie", "Jan")
                .with("nazwisko", "Kowalski")
                .with("email", "jankowalski@gmail.com")
                .with("numerTelefonu", "123456789")
                .with("produkty", Collections.emptyList())
                .create();
        int ExpectedId = Math.abs("Jan".chars().sum()*"Kowalski".chars().sum()*"jankowalski@gmail.com".chars().sum()*
                "123456789".chars().sum());

        assertEquals(ExpectedId, order1.getId(), "Numer zamowienia powinien byc rowny ze wzorem");
        assertEquals(order1.getId(), order2.getId(), "Numer zamowienia powinien byc ten sam dla tych samych danych zamawiajacego");
    }
}

