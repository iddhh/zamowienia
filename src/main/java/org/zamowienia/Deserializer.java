package org.zamowienia;

import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.lang.Math.abs;

public class Deserializer {
    public void deserializing(Map<String,String> jsonlist) {
        ObjectMapper mapper = new ObjectMapper();
        for (Map.Entry<String, String> jsonmap : jsonlist.entrySet()) {
            String filename = jsonmap.getKey();
            String json = jsonmap.getValue();
            try {
                Dane dane = mapper.readValue(json, Dane.class);
                dane.validate();

                System.out.println("########################");
                System.out.println("Zamowienie nr: "+dane.getId());
                System.out.println("Filename:"+filename);
                System.out.println("Imię:"+dane.getImie());
                System.out.println("Nazwisko:"+dane.getNazwisko());
                System.out.println("E-mail:"+dane.getEmail());
                System.out.println("Numer telefonu:"+dane.getNumerTelefonu());

                System.out.println("Produkty:");

                for (Produkt produkt : dane.getProdukty()) {
                    System.out.println("Kod produktu:"+produkt.getKodProduktu());
                    System.out.println("Ilość:"+produkt.getIlosc());
                    System.out.println("Jednostka miary:"+produkt.getJednostkaMiary());
                }
                System.out.println("########################");
                System.out.println(" ");

            } catch (IllegalArgumentException e) {
                System.err.println("Blad w walidacji pliku " +filename+ ": "+e.getMessage());
            } catch (Exception e) {
                System.err.println("Blad w deserializacji pliku " +filename+ ": "+e.getMessage());
            }
        }
    }

    public static class Dane {
        private String imie;
        private String nazwisko;
        private String email;
        private String numerTelefonu;
        private List<Produkt> produkty;

        public Dane() {
        }
        public void validate(){
            if (imie == null || imie.isBlank()){
                throw new IllegalArgumentException("Imie nie powinno byc puste");
            }
            if (nazwisko == null || nazwisko.isBlank()){
                throw new IllegalArgumentException("Nazwisko nie powinno byc puste");
            }
            if (produkty == null || produkty.isEmpty() || produkty.size() > 9) {
                throw new IllegalArgumentException("Zadanie zlozenia zamowienia powinnno posiadac od 1 do 9 produktów.");
            }
            long sumWeight=0;
            Set<String> units = Set.of("g","kg","t");
            for (Produkt p : produkty){
                if(p.getJednostkaMiary()==null || !units.contains(p.getJednostkaMiary())){
                    throw new IllegalArgumentException("Zla jednostka miary: "+p.getJednostkaMiary());
                }
                if (p.getIlosc() <= 0) {
                    throw new IllegalArgumentException("Ilosc produktu musi byc dodatnia.");
                }
                switch (p.getJednostkaMiary()) {
                    case "g" -> sumWeight += p.getIlosc();
                    case "kg" -> sumWeight += p.getIlosc() * 1000L;
                    case "t" -> sumWeight += p.getIlosc() * 1000000L;
                }
            }
            if (sumWeight > 2000000L) {
                throw new IllegalArgumentException("Calkowita waga wszystkich zamawianych produktow przekroczyla 2 tony.");
            }
        }
        public Integer getId() {return abs(imie.chars().sum()*nazwisko.chars().sum()*email.chars().sum()*numerTelefonu.chars().sum());}

        public String getImie() {
            return imie;
        }

        public String getNazwisko() {
            return nazwisko;
        }

        public String getEmail() {
            return email;
        }

        public String getNumerTelefonu() {
            return numerTelefonu;
        }

        public List<Produkt> getProdukty() {
            return produkty;
        }
    }

    public static class Produkt {
        private int kodProduktu;
        private int ilosc;
        private String jednostkaMiary;

        public Produkt() {
        }

        public int getKodProduktu() {
            return kodProduktu;
        }

        public int getIlosc() {
            return ilosc;
        }

        public String getJednostkaMiary() {
            return jednostkaMiary;
        }
    }
}


