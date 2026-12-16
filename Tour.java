package bowling;

/**
 * Un tour "normal" (1 à 9), constitué d'un ou deux lancers.
 * Il connaît son tour suivant, auquel il demande le bonus en cas de strike
 * ou de spare.
 */
public class Tour {

    /** Nombre de quilles d'un jeu complet. */
    protected static final int NB_QUILLES = 10;

    protected int numero;
    protected int boulesLancees = 0;
    protected int quillesAbattuesLancer1 = 0;
    protected int quillesAbattuesLancer2 = 0;
    protected Tour suivant;

    /** Réservé aux sous-classes qui n'ont pas de tour suivant. */
    protected Tour(int numero) {
        this.numero = numero;
    }

    /**
     * Crée un tour normal.
     *
     * @param numero numéro de ce tour, de 1 à 9
     * @param suivant le tour suivant
     */
    public Tour(int numero, Tour suivant) {
        if (numero < 1 || numero > 9) {
            throw new IllegalArgumentException("Les tours normaux sont numérotés de 1 à 9");
        }
        if (suivant == null) {
            throw new IllegalArgumentException("Les tours normaux doivent avoir un suivant");
        }
        this.numero = numero;
        this.suivant = suivant;
    }

    public int getBoulesLancees() {
        return boulesLancees;
    }

    public int getNumero() {
        return numero;
    }

    Tour getSuivant() {
        return suivant;
    }

    /** @return vrai si aucun autre lancer n'est autorisé dans ce tour */
    public boolean estTermine() {
        return estUnStrike() || boulesLancees == 2;
    }

    /**
     * Enregistre un lancer après l'avoir validé. Un lancer refusé ne modifie
     * pas l'état du tour.
     *
     * @param quillesAbattues nombre de quilles abattues à ce lancer
     * @throws IllegalStateException si le tour est terminé
     * @throws IllegalArgumentException si le nombre est négatif ou dépasse
     *         le nombre de quilles encore debout
     */
    final void enregistreLancer(int quillesAbattues) {
        if (estTermine()) {
            throw new IllegalStateException("Le tour n°" + numero + " est terminé");
        }
        if (quillesAbattues < 0 || quillesAbattues > quillesDebout()) {
            throw new IllegalArgumentException("Nombre de quilles invalide : " + quillesAbattues
                    + " (attendu entre 0 et " + quillesDebout() + ")");
        }
        boulesLancees++;
        memoriseLancer(quillesAbattues);
    }

    /**
     * Stocke un lancer déjà validé, à la position {@code boulesLancees}.
     *
     * @param quillesAbattues nombre de quilles abattues
     */
    protected void memoriseLancer(int quillesAbattues) {
        if (boulesLancees == 1) {
            quillesAbattuesLancer1 = quillesAbattues;
        } else {
            quillesAbattuesLancer2 = quillesAbattues;
        }
    }

    /** @return le nombre de quilles debout avant le prochain lancer */
    protected int quillesDebout() {
        return NB_QUILLES - quillesAbattuesLancer1;
    }

    boolean estUnStrike() {
        return quillesAbattuesLancer1 == NB_QUILLES;
    }

    boolean estUnSpare() {
        return !estUnStrike()
                && quillesAbattuesLancer1 + quillesAbattuesLancer2 == NB_QUILLES;
    }

    /** @return le bonus accordé par ce tour à un spare du tour précédent */
    int bonusPourSpare() {
        return quillesAbattuesLancer1;
    }

    /** @return le bonus accordé par ce tour à un strike du tour précédent */
    int bonusPourStrike() {
        if (estUnStrike()) {
            // Un strike n'a qu'une boule : la seconde est prise au tour suivant
            return NB_QUILLES + suivant.bonusPourSpare();
        }
        return quillesAbattuesLancer1 + quillesAbattuesLancer2;
    }

    /** @return le score réalisé de ce tour jusqu'à la fin de la partie, bonus compris */
    int scoreCumule() {
        int scoreDeCeTour = quillesAbattuesLancer1 + quillesAbattuesLancer2;
        if (estUnStrike()) {
            scoreDeCeTour += suivant.bonusPourStrike();
        } else if (estUnSpare()) {
            scoreDeCeTour += suivant.bonusPourSpare();
        }
        return scoreDeCeTour + suivant.scoreCumule();
    }

    @Override
    public String toString() {
        return "Tour n°" + numero + ", premier lancer : " + quillesAbattuesLancer1
                + ", second lancer : " + quillesAbattuesLancer2;
    }
}
