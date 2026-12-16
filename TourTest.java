package bowling;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests unitaires des classes Tour et DernierTour, indépendamment de la partie. */
class TourTest {
    private final DernierTour dernier = new DernierTour();
    private final Tour tour = new Tour(9, dernier);

    @ParameterizedTest
    @ValueSource(ints = {0, 10})
    void numeroDeTourNormalHorsBornes(int numero) {
        assertThrows(IllegalArgumentException.class, () -> new Tour(numero, dernier));
    }

    @Test
    void unTourNormalExigeUnSuivant() {
        assertThrows(IllegalArgumentException.class, () -> new Tour(1, null));
    }

    @Test
    void pasDeLancerApresUnStrike() {
        tour.enregistreLancer(10);
        assertThrows(IllegalStateException.class, () -> tour.enregistreLancer(0));
    }

    @Test
    void unStrikeNEstPasUnSpare() {
        tour.enregistreLancer(10);
        assertTrue(tour.estUnStrike());
        assertFalse(tour.estUnSpare());
    }

    /** Cas acceptés à tort avant l'ajout de la validation dans le dernier tour. */
    @ParameterizedTest(name = "après {0} puis {1}, {2} quilles est impossible")
    @CsvSource({"10, 3, 9", "10, 3, 8", "10, 0, 11", "10, 10, 11", "6, 4, 11"})
    void troisiemeLancerImpossible(int premier, int deuxieme, int troisieme) {
        dernier.enregistreLancer(premier);
        dernier.enregistreLancer(deuxieme);
        assertThrows(IllegalArgumentException.class, () -> dernier.enregistreLancer(troisieme));
        assertEquals(2, dernier.getBoulesLancees());
    }

    @ParameterizedTest(name = "après {0}, {1} quilles est impossible")
    @CsvSource({"5, 8", "9, 2", "10, 11"})
    void deuxiemeLancerImpossible(int premier, int deuxieme) {
        dernier.enregistreLancer(premier);
        assertThrows(IllegalArgumentException.class, () -> dernier.enregistreLancer(deuxieme));
        assertEquals(1, dernier.getBoulesLancees());
    }

    @Test
    void descriptionDUnTourNormal() {
        tour.enregistreLancer(3);
        tour.enregistreLancer(4);
        assertEquals("Tour n°9, premier lancer : 3, second lancer : 4", tour.toString());
    }

    @Test
    void descriptionDuDernierTour() {
        dernier.enregistreLancer(6);
        dernier.enregistreLancer(4);
        dernier.enregistreLancer(7);
        assertEquals("Tour n°10, premier lancer : 6, second lancer : 4, troisième lancer : 7",
                dernier.toString());
    }
}
