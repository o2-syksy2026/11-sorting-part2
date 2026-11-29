package sorting;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Järjestää sukunimiä valintalajittelulla ja lisäyslajittelulla.
 *
 * <p>
 * Järjestys on suomen kielen aakkosjärjestys: A…Z, sen jälkeen Å, Ä ja Ö.
 * Käytä vertailuun metodia {@link #compare}. Se vastaa järjestystä, jonka
 * {@link Arrays#sort(Object[], Comparator) Arrays.sort(kopio, ORDER)} tuottaa.
 * Älä käytä {@link String#compareTo(String)}, sillä Javan oletusjärjestys
 * sijoittaa Ä-kirjaimen ennen Å-kirjainta.
 *
 * <p>
 * Animaatiossa paikat numeroidaan ykkösestä. Taulukossa indeksit alkavat
 * nollasta, joten animaation paikka 1 on indeksi 0.
 */
public class NameSorter {

    private static final String[] EXAMPLE = {
        "Järvinen", "Virtanen", "Juslin", "Aaltonen", "Pekkarinen", "Tenkanen"
    };

    /**
     * Suomen aakkosjärjestys. Testit vertaavat tulosta kutsuun
     * {@code Arrays.sort(kopio, NameSorter.ORDER)}.
     */
    public static final Comparator<String> ORDER = NameSorter::compare;

    /**
     * Palauttaa esimerkkinimet uutena taulukkona, jotta harjoitus voi järjestää
     * ne paikallaan muuttamatta seuraavaa kutsua.
     *
     * <p>
     * Nimet ovat alussa Järvinen, Virtanen, Juslin, Aaltonen, Pekkarinen,
     * Tenkanen. Suomen aakkosjärjestyksessä ne ovat Aaltonen, Juslin, Järvinen,
     * Pekkarinen, Tenkanen, Virtanen.
     *
     * @return kuuden nimen kopio
     */
    public static String[] exampleNames() {
        return EXAMPLE.clone();
    }

    /**
     * Vertaa kahta nimeä suomen aakkosjärjestyksessä.
     *
     * <p>
     * Tulos on negatiivinen, jos {@code left} tulee ennen nimeä {@code right},
     * nolla jos nimet ovat samat, ja positiivinen jos {@code left} tulee
     * myöhemmin. Å tulee ennen Ä:tä ja Ä ennen Ö:tä.
     *
     * @param left  vasen nimi
     * @param right oikea nimi
     * @return vertailun tulos, sama merkki kuin {@link Comparator#compare}
     */
    public static int compare(String left, String right) {
        Collator collator = Collator.getInstance(Locale.forLanguageTag("fi-FI"));
        collator.setStrength(Collator.TERTIARY);
        return collator.compare(left, right);
    }

    /**
     * Lukee nimet tekstitiedostosta. Tyhjät rivit ohitetaan. Rivin alussa ja
     * lopussa olevat välilyönnit poistetaan.
     *
     * @param file UTF-8-tiedosto, yksi nimi rivillään
     * @return nimet taulukkona, tiedoston järjestyksessä
     * @throws IOException jos tiedostoa ei voi lukea
     */
    public static String[] readNames(Path file) throws IOException {
        List<String> names = new ArrayList<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                names.add(trimmed);
            }
        }
        return names.toArray(String[]::new);
    }

    /**
     * Kirjoittaa nimet tekstitiedostoon, yksi nimi rivilleen. Tiedosto
     * korvataan kokonaisena, jotta sitä seuraava komento ei näe puolikasta
     * riviä.
     *
     * @param file  kohdetiedosto, esimerkiksi {@code names-1000.txt}
     * @param names kirjoitettavat nimet
     * @throws IOException jos tiedostoa ei voi kirjoittaa
     */
    public static void writeNames(Path file, String[] names) throws IOException {
        Path directory = file.getParent() == null ? Path.of(".") : file.getParent();
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, ".names-", ".tmp");
        try {
            Files.write(temporary, Arrays.asList(names), StandardCharsets.UTF_8);
            try {
                Files.move(
                        temporary,
                        file,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    /**
     * Vaihtaa kahden paikan nimet keskenään.
     *
     * <p>
     * Valintalajittelu tekee kierroksen lopussa enintään yhden vaihdon: jakson
     * pienin nimi ja jakson ensimmäinen nimi vaihtavat paikkaa. Jos pienin on
     * jo jakson ensimmäisenä, vaihda paikka itsensä kanssa.
     *
     * @param names käsiteltävä taulukko
     * @param i     ensimmäinen indeksi
     * @param j     toinen indeksi
     */
    public static void swap(String[] names, int i, int j) {
        String held = names[i];
        names[i] = names[j];
        names[j] = held;
    }

    /**
     * Etsii pienimmän nimen indeksin väliltä {@code from} … taulukon loppuun.
     *
     * <p>
     * Välillä oleva nimi on pienin, kun {@link #compare} sanoo sen tulevan
     * ennen tähän asti pienintä. Jos pienimpiä on useita, palauta niistä
     * ensimmäisen indeksi. Indeksejä ennen {@code from} ei katsota: ne on jo
     * asetettu lopullisille paikoilleen.
     *
     * @param names käsiteltävä taulukko
     * @param from  ensimmäinen mukaan tuleva indeksi
     * @return pienimmän nimen indeksi, vähintään {@code from}
     */
    public static int findMinIndex(String[] names, int from) {
        int min = from;
        for (int index = from + 1; index < names.length; index++) {
            if (compare(names[index], names[min]) < 0) {
                min = index;
            }
        }
        return min;
    }

    /**
     * Järjestää taulukon valintalajittelulla.
     *
     * <p>
     * Käsiteltävä jakso alkaa heti niiden nimien jälkeen, jotka on jo asetettu
     * lopullisille paikoilleen, ja jatkuu taulukon loppuun. Jokaisella
     * kierroksella jakso lyhenee yhdellä nimellä. Etsi jakson pienin nimi
     * metodilla {@link #findMinIndex} ja vaihda se jakson ensimmäiselle
     * paikalle metodilla {@link #swap}. Kierroksen aikana riittää yksi vaihto.
     *
     * @param names järjestettävä taulukko; tulos kirjoitetaan samaan taulukkoon
     */
    public static void selectionSort(String[] names) {
        for (int start = 0; start < names.length - 1; start++) {
            int min = findMinIndex(names, start);
            swap(names, start, min);
        }
    }

    /**
     * Liittää kohdassa {@code index} olevan nimen sitä edeltävään järjestettyyn
     * alkuosaan.
     *
     * <p>
     * Kierroksen alussa {@code names[0 .. index - 1]} on aakkosjärjestyksessä.
     * Poimi {@code names[index]} talteen. Vertaa sitä vapaata paikkaa edeltävään
     * nimeen. Jos edeltävä nimi tulee aakkosissa myöhemmin, siirrä se yhden
     * paikan oikealle. Vapaa paikka siirtyy samalla vasemmalle. Lopeta, kun
     * saavut taulukon alkuun tai kun edeltävä nimi on poimittua ennen tai sama.
     * Aseta poimittu nimi vapaaseen paikkaan. Taulukkoon ei jää tyhjää paikkaa.
     *
     * <p>
     * Kohdan {@code index} jälkeisiä nimiä ei siirretä.
     *
     * @param names käsiteltävä taulukko
     * @param index kohta, josta seuraava nimi poimitaan; vähintään 1
     */
    public static void insertionStep(String[] names, int index) {
        String key = names[index];
        int gap = index;
        while (gap > 0 && compare(names[gap - 1], key) > 0) {
            names[gap] = names[gap - 1];
            gap--;
        }
        names[gap] = key;
    }

    /**
     * Järjestää taulukon lisäyslajittelulla.
     *
     * <p>
     * Ensimmäinen nimi on valmiiksi yhden nimen mittainen järjestetty alkuosa.
     * Käy indeksit {@code 1} … loppuun ja liitä kukin nimi alkuosaan metodilla
     * {@link #insertionStep}. Alkuosa kasvaa kierros kierrokselta, ja lopussa
     * koko taulukko on järjestyksessä.
     *
     * @param names järjestettävä taulukko; tulos kirjoitetaan samaan taulukkoon
     */
    public static void insertionSort(String[] names) {
        for (int index = 1; index < names.length; index++) {
            insertionStep(names, index);
        }
    }
}
