package bowling;

/**
 * Le 10e tour : il n'a pas de suivant et comporte trois lancers en cas de
 * strike ou de spare.
 */
class DernierTour extends Tour {

    private int quillesAbattuesLancer3 = 0;

    DernierTour() {
        super(10);
    }

    @Override
    public boolean estTermine() {
        boolean bouleSupplementaire = estUnStrike()
                || (boulesLancees >= 2 && estUnSpare());
        return boulesLancees == (bouleSupplementaire ? 3 : 2);
    }

    @Override
    protected void memoriseLancer(int quillesAbattues) {
        if (boulesLancees == 3) {
            quillesAbattuesLancer3 = quillesAbattues;
        } else {
            super.memoriseLancer(quillesAbattues);
        }
    }

    /**
     * Au dernier tour, les quilles sont replacées après un strike ou un spare.
     */
    @Override
    protected int quillesDebout() {
        switch (boulesLancees) {
            case 0:
                return NB_QUILLES;
            case 1:
                return estUnStrike() ? NB_QUILLES : NB_QUILLES - quillesAbattuesLancer1;
            default:
                boolean strikePuisPasStrike = estUnStrike()
                        && quillesAbattuesLancer2 < NB_QUILLES;
                return strikePuisPasStrike ? NB_QUILLES - quillesAbattuesLancer2 : NB_QUILLES;
        }
    }

    @Override
    int bonusPourStrike() {
        return quillesAbattuesLancer1 + quillesAbattuesLancer2;
    }

    @Override
    int scoreCumule() {
        return quillesAbattuesLancer1 + quillesAbattuesLancer2 + quillesAbattuesLancer3;
    }

    @Override
    public String toString() {
        return super.toString() + ", troisième lancer : " + quillesAbattuesLancer3;
    }
}
