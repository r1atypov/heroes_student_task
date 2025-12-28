package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        var result = new ArrayList<Unit>();

        for (List<Unit> row : unitsByRow) {
            if (row == null || row.isEmpty()) {
                continue;
            }

            if (isLeftArmyTarget) {
                addFirstAliveFromLeftGroups(row, result);
            } else {
                addLastAliveFromRightGroups(row, result);
            }
        }

        return result;
    }

    private void addFirstAliveFromLeftGroups(List<Unit> row, List<Unit> result) {
        boolean previousAlive = false;

        for (int i = 0; i < row.size(); i++) {
            Unit unit = row.get(i);

            boolean currentAlive = unit != null && unit.isAlive();
            if (currentAlive && !previousAlive) {

                result.add(unit);
            }

            previousAlive = currentAlive;
        }
    }

    private void addLastAliveFromRightGroups(List<Unit> row, List<Unit> result) {
        boolean nextAlive = false;

        for (int i = row.size() - 1; i >= 0; i--) {
            Unit unit = row.get(i);

            boolean currentAlive = unit != null && unit.isAlive();
            if (currentAlive && !nextAlive) {

                result.add(unit);
            }

            nextAlive = currentAlive;
        }
    }
}