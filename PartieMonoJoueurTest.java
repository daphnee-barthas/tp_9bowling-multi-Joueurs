package bowling;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PartieMonoJoueurTest {
    private PartieMonoJoueur partie;

    @BeforeEach
    void setUp() {
        partie = new PartieMonoJoueur();
    }

    private void jouer(int... lancers) {
        for (int quilles : lancers) {
            partie.enregistreLancer(quilles);
        }
    }

    private void jouerPlusieursFois(int fois, int quilles) {
        for (int i = 0; i < fois; i++) {
            partie.enregistreLancer(quilles);
        }
    }

    @Nested
    @DisplayName("Calcul du score")
    class Score {
        @Test
        void partieVierge() {
            assertEquals(0, partie.score());
        }

        @Test
        void queDesRigoles() {
            jouerPlusieursFois(20, 0);
            assertEquals(0, partie.score());
        }

        @Test
        void queDesUn() {
            jouerPlusieursFois(20, 1);
            assertEquals(20, partie.score());
        }

        @Test
        void exempleSpareDeLEnonce() {
            jouer(6, 4, 5);
            jouerPlusieursFois(17, 0);
            assertEquals(20, partie.score());
        }

        @Test
        void exempleStrikeDeLEnonce() {
            jouer(10, 7, 2);
            jouerPlusieursFois(16, 0);
            assertEquals(28, partie.score());
        }

        @Test
        void exempleTroisStrikesDeLEnonce() {
            jouer(10, 10, 10);
            jouerPlusieursFois(14, 0);
            assertEquals(60, partie.score());
        }

        @Test
        void partieParfaite() {
            jouerPlusieursFois(12, 10);
            assertEquals(300, partie.score());
        }

        @Test
        void queDesSparesACinq() {
            jouerPlusieursFois(21, 5);
            assertEquals(150, partie.score());
        }

        @Test
        void zeroPuisDixEstUnSpare() {
            jouer(0, 10, 3);
            assertEquals(16, partie.score());
        }

        @Test
        void strikePuisSpare() {
            jouer(10, 4, 6, 2);
            assertEquals(20 + 12 + 2, partie.score());
        }

        @Test
        void scorePartielAvantQueLeBonusSoitConnu() {
            jouer(10);
            assertEquals(10, partie.score());
            jouer(3);
            assertEquals(16, partie.score());
            jouer(4);
            assertEquals(24, partie.score());
        }

        @Test
        void strikeAuNeuviemeTourUtiliseDeuxBoulesDuDernier() {
            jouerPlusieursFois(16, 0);
            jouer(10, 10, 5, 3);
            assertEquals(25 + 18, partie.score());
        }
    }

    @Nested
    @DisplayName("Dernier tour")
    class Dixieme {
        @BeforeEach
        void allerAuDernierTour() {
            jouerPlusieursFois(18, 0);
        }

        @ParameterizedTest(name = "{0}, {1}, {2} donne {3} points")
        @CsvSource({
            "10, 10, 10, 30",
            "10, 10,  4, 24",
            "10,  3,  7, 20",
            "10,  3,  2, 15",
            "10,  0, 10, 20",
            " 6,  4, 10, 20",
            " 6,  4,  3, 13",
            " 0, 10,  0, 10",
        })
        void troisLancers(int premier, int deuxieme, int troisieme, int attendu) {
            jouer(premier, deuxieme);
            assertFalse(partie.estTerminee());
            assertEquals(3, partie.numeroProchainLancer());
            jouer(troisieme);
            assertTrue(partie.estTerminee());
            assertEquals(attendu, partie.score());
        }

        @Test
        void sansStrikeNiSpareDeuxLancersSeulement() {
            jouer(4, 5);
            assertTrue(partie.estTerminee());
            assertEquals(9, partie.score());
        }

        @Test
        void apresStrikeEtTroisLaTroisiemeBouleEstLimiteeASept() {
            jouer(10, 3);
            assertThrows(IllegalArgumentException.class, () -> jouer(8));
        }
    }

    @Nested
    @DisplayName("Déroulement de la partie")
    class Deroulement {
        @Test
        void etatInitial() {
            assertFalse(partie.estTerminee());
            assertEquals(1, partie.numeroTourCourant());
            assertEquals(1, partie.numeroProchainLancer());
        }

        @Test
        void premierLancerSansStrikeAppelleUnSecond() {
            assertTrue(partie.enregistreLancer(4));
            assertEquals(1, partie.numeroTourCourant());
            assertEquals(2, partie.numeroProchainLancer());
            assertFalse(partie.enregistreLancer(3));
            assertEquals(2, partie.numeroTourCourant());
        }

        @Test
        void strikeTermineLeTour() {
            assertFalse(partie.enregistreLancer(10));
            assertEquals(2, partie.numeroTourCourant());
            assertEquals(1, partie.numeroProchainLancer());
        }

        @Test
        void strikeAuDernierTourAppelleUnAutreLancer() {
            jouerPlusieursFois(9, 10);
            assertEquals(10, partie.numeroTourCourant());
            assertTrue(partie.enregistreLancer(10));
            assertTrue(partie.enregistreLancer(10));
            assertFalse(partie.enregistreLancer(10));
        }

        @Test
        void etatFinal() {
            jouerPlusieursFois(20, 2);
            assertTrue(partie.estTerminee());
            assertEquals(0, partie.numeroTourCourant());
            assertEquals(0, partie.numeroProchainLancer());
        }
    }

    @Nested
    @DisplayName("Saisies invalides")
    class Erreurs {
        @ParameterizedTest
        @ValueSource(ints = {Integer.MIN_VALUE, -1, 11, Integer.MAX_VALUE})
        void nombreDeQuillesHorsBornes(int quilles) {
            assertThrows(IllegalArgumentException.class, () -> jouer(quilles));
        }

        @Test
        void plusDeDixQuillesDansUnTour() {
            jouer(7);
            assertThrows(IllegalArgumentException.class, () -> jouer(4));
        }

        @Test
        void unLancerRefuseNeChangeRien() {
            jouer(7);
            assertThrows(IllegalArgumentException.class, () -> jouer(4));
            assertEquals(7, partie.score());
            assertEquals(2, partie.numeroProchainLancer());
        }

        @Test
        void lancerApresLaFinDeLaPartie() {
            jouerPlusieursFois(20, 0);
            assertThrows(IllegalStateException.class, () -> jouer(0));
        }
    }

    /** Compare 10 000 parties aléatoires à un calcul de référence indépendant. */
    @Test
    void partiesAleatoiresConformesALaFormuleDeReference() {
        Random alea = new Random(42);
        for (int essai = 0; essai < 10_000; essai++) {
            partie = new PartieMonoJoueur();
            List<Integer> lancers = new ArrayList<>();
            int debout = 10;
            while (!partie.estTerminee()) {
                int quilles = alea.nextInt(3) == 0 ? debout : alea.nextInt(debout + 1);
                boolean memeTour = partie.enregistreLancer(quilles);
                lancers.add(quilles);
                debout -= quilles;
                if (!memeTour || debout == 0) {
                    debout = 10;
                }
            }
            assertEquals(scoreDeReference(lancers), partie.score(), lancers.toString());
        }
    }

    /** Algorithme classique sur la liste à plat des lancers, sans objets Tour. */
    private static int scoreDeReference(List<Integer> l) {
        int score = 0;
        int i = 0;
        for (int tour = 0; tour < 10; tour++) {
            if (l.get(i) == 10) {
                score += 10 + l.get(i + 1) + l.get(i + 2);
                i += 1;
            } else if (l.get(i) + l.get(i + 1) == 10) {
                score += 10 + l.get(i + 2);
                i += 2;
            } else {
                score += l.get(i) + l.get(i + 1);
                i += 2;
            }
        }
        return score;
    }
}
