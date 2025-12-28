package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int UNIT_TYPE_LIMIT = 11;
    private static final int ARMY_HEIGHT = 21;
    private static final int ARMY_WIDTH = 3;
    private static final int MAX_CELLS = ARMY_HEIGHT * ARMY_WIDTH;

    private final Random random = new Random();

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army result = new Army();

        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            result.setUnits(List.of());
            result.setPoints(0);
            return result;
        }

        List<Unit> sortedUnits = new ArrayList<>(unitList);

        sortedUnits.sort(Comparator.comparingDouble(
                u -> -((double) (u.getBaseAttack() + u.getHealth()) / u.getCost())
        ));

        List<Unit> generatedUnits = new ArrayList<>();
        Set<Coordinate> occupiedCoordinates = new HashSet<>();

        int totalPoints = 0;
        int placedUnits = 0;

        for (int typeIndex = 0; typeIndex < sortedUnits.size(); typeIndex++) {
            Unit template = sortedUnits.get(typeIndex);
            int unitsOfThisType = 0;

            while (unitsOfThisType < UNIT_TYPE_LIMIT
                    && totalPoints + template.getCost() <= maxPoints
                    && placedUnits < MAX_CELLS) {

                boolean added = addUnit(
                        template,
                        typeIndex,
                        generatedUnits,
                        occupiedCoordinates
                );

                if (!added) {
                    break;
                }

                unitsOfThisType++;
                placedUnits++;
                totalPoints += template.getCost();
            }

            if (totalPoints >= maxPoints || placedUnits >= MAX_CELLS) {
                break;
            }
        }

        result.setUnits(generatedUnits);
        result.setPoints(totalPoints);
        return result;
    }

    private boolean addUnit(Unit template,
                            int typeIndex,
                            List<Unit> generatedUnits,
                            Set<Coordinate> occupiedCoordinates) {

        if (occupiedCoordinates.size() >= MAX_CELLS) {
            return false;
        }

        Coordinate coordinate;
        do {
            coordinate = new Coordinate(
                    random.nextInt(ARMY_WIDTH),
                    random.nextInt(ARMY_HEIGHT)
            );
        } while (!occupiedCoordinates.add(coordinate));

        Unit newUnit = new Unit(
                template.getUnitType() + " " + typeIndex,
                template.getUnitType(),
                template.getHealth(),
                template.getBaseAttack(),
                template.getCost(),
                template.getAttackType(),
                template.getAttackBonuses(),
                template.getDefenceBonuses(),
                coordinate.getX(),
                coordinate.getY()
        );

        generatedUnits.add(newUnit);
        return true;
    }

    private static final class Coordinate {
        private final int x;
        private final int y;

        private Coordinate(int x, int y) {
            this.x = x;
            this.y = y;
        }

        private int getX() {
            return x;
        }

        private int getY() {
            return y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Coordinate)) return false;
            Coordinate that = (Coordinate) o;
            return x == that.x && y == that.y;
        }

        @Override
        public int hashCode() {
            int result = x;
            result = 31 * result + y;
            return result;
        }
    }
}