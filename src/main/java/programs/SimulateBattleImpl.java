package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {

        List<Unit> playerUnits = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computerUnits = new ArrayList<>(computerArmy.getUnits());

        while (hasAliveUnits(playerUnits) && hasAliveUnits(computerUnits)) {

            removeDeadUnits(playerUnits);
            removeDeadUnits(computerUnits);

            if (playerUnits.isEmpty() || computerUnits.isEmpty()) {
                break;
            }

            runRound(playerUnits, computerUnits);
        }
    }

    private boolean hasAliveUnits(List<Unit> units) {
        for (Unit unit : units) {
            if (unit.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private void removeDeadUnits(List<Unit> units) {
        units.removeIf(unit -> !unit.isAlive());
    }

    private void runRound(List<Unit> playerUnits,
                          List<Unit> computerUnits) throws InterruptedException {


        List<Unit> turnOrder = buildTurnOrder(playerUnits, computerUnits);

        for (Unit attacker : turnOrder) {

            if (!attacker.isAlive()) {
                continue;
            }

            if (!hasAliveUnits(playerUnits) || !hasAliveUnits(computerUnits)) {
            }

            Unit target = attacker.getProgram().attack();
            if (target != null) {
                printBattleLog.printBattleLog(attacker, target);
            }
        }
    }

    private List<Unit> buildTurnOrder(List<Unit> playerUnits,
                                      List<Unit> computerUnits) {
        List<Unit> aliveUnits = new ArrayList<>();

        for (Unit unit : playerUnits) {
            if (unit.isAlive()) {
                aliveUnits.add(unit);
            }
        }
        for (Unit unit : computerUnits) {
            if (unit.isAlive()) {
                aliveUnits.add(unit);
            }
        }

        aliveUnits.sort(
                Comparator.comparingInt(Unit::getBaseAttack).reversed()
        );

        return aliveUnits;
    }
}